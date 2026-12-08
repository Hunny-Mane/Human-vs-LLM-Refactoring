import os
import sys
import warnings
from itertools import takewhile

from django.apps import apps
from django.conf import settings
from django.core.management.base import BaseCommand, CommandError, no_translations
from django.core.management.utils import run_formatters
from django.db import DEFAULT_DB_ALIAS, OperationalError, connections, router
from django.db.migrations import Migration
from django.db.migrations.autodetector import MigrationAutodetector
from django.db.migrations.loader import MigrationLoader
from django.db.migrations.migration import SwappableTuple
from django.db.migrations.optimizer import MigrationOptimizer
from django.db.migrations.questioner import (
    InteractiveMigrationQuestioner,
    MigrationQuestioner,
    NonInteractiveMigrationQuestioner,
)
from django.db.migrations.state import ProjectState
from django.db.migrations.utils import get_migration_name_timestamp
from django.db.migrations.writer import MigrationWriter


class Command(BaseCommand):
    help = "Creates new migration(s) for apps."

    def add_arguments(self, parser):
        parser.add_argument(
            "args",
            metavar="app_label",
            nargs="*",
            help="Specify the app label(s) to create migrations for.",
        )
        parser.add_argument(
            "--dry-run",
            action="store_true",
            help="Just show what migrations would be made; don't actually write them.",
        )
        parser.add_argument(
            "--merge",
            action="store_true",
            help="Enable fixing of migration conflicts.",
        )
        parser.add_argument(
            "--empty",
            action="store_true",
            help="Create an empty migration.",
        )
        parser.add_argument(
            "--noinput",
            "--no-input",
            action="store_false",
            dest="interactive",
            help="Tells Django to NOT prompt the user for input of any kind.",
        )
        parser.add_argument(
            "-n",
            "--name",
            help="Use this name for migration file(s).",
        )
        parser.add_argument(
            "--no-header",
            action="store_false",
            dest="include_header",
            help="Do not add header comments to new migration file(s).",
        )
        parser.add_argument(
            "--check",
            action="store_true",
            dest="check_changes",
            help=(
                "Exit with a non-zero status if model changes are missing migrations "
                "and don't actually write them."
            ),
        )
        parser.add_argument(
            "--scriptable",
            action="store_true",
            dest="scriptable",
            help=(
                "Divert log output and input prompts to stderr, writing only "
                "paths of generated migration files to stdout."
            ),
        )
        parser.add_argument(
            "--update",
            action="store_true",
            dest="update",
            help=(
                "Merge model changes into the latest migration and optimize the "
                "resulting operations."
            ),
        )

    @property
    def log_output(self):
        return self.stderr if self.scriptable else self.stdout

    def log(self, msg):
        self.log_output.write(msg)

    @no_translations
    def handle(self, *app_labels, **options):
        self.written_files = []
        self.verbosity = options["verbosity"]
        self.interactive = options["interactive"]
        self.dry_run = options["dry_run"]
        self.merge = options["merge"]
        self.empty = options["empty"]
        self.migration_name = options["name"]
        if self.migration_name and not self.migration_name.isidentifier():
            raise CommandError("The migration name must be a valid Python identifier.")
        self.include_header = options["include_header"]
        check_changes = options["check_changes"]
        self.scriptable = options["scriptable"]
        self.update = options["update"]
        if self.scriptable:
            self.stderr.style_func = None

        app_labels = set(app_labels)
        self._check_app_labels(app_labels)

        loader = MigrationLoader(None, ignore_no_migrations=True)
        self._check_consistency(loader)

        conflicts = loader.detect_conflicts()
        if app_labels:
            conflicts = {app: c for app, c in conflicts.items() if app in app_labels}

        if conflicts and not self.merge:
            name_str = "; ".join(
                "%s in %s" % (", ".join(names), app) for app, names in conflicts.items()
            )
            raise CommandError(
                "Conflicting migrations detected; multiple leaf nodes in the "
                "migration graph: (%s).\nTo fix them run "
                "'python manage.py makemigrations --merge'" % name_str
            )

        if self.merge and not conflicts:
            self.log("No conflicts detected to merge.")
            return
        if self.merge and conflicts:
            return self.handle_merge(loader, conflicts)

        questioner = (
            InteractiveMigrationQuestioner(
                specified_apps=app_labels,
                dry_run=self.dry_run,
                prompt_output=self.log_output,
            )
            if self.interactive
            else NonInteractiveMigrationQuestioner(
                specified_apps=app_labels,
                dry_run=self.dry_run,
                verbosity=self.verbosity,
                log=self.log,
            )
        )

        autodetector = MigrationAutodetector(
            loader.project_state(),
            ProjectState.from_apps(apps),
            questioner,
        )

        if self.empty:
            if not app_labels:
                raise CommandError("You must supply at least one app label when using --empty.")
            changes = autodetector.arrange_for_graph(
                changes={app: [Migration("custom", app)] for app in app_labels},
                graph=loader.graph,
                migration_name=self.migration_name,
            )
            self.write_migration_files(changes)
            return

        changes = autodetector.changes(
            graph=loader.graph,
            trim_to_apps=app_labels or None,
            convert_apps=app_labels or None,
            migration_name=self.migration_name,
        )

        if not changes:
            if self.verbosity >= 1:
                msg = (
                    f"No changes detected in app '{app_labels.pop()}'"
                    if len(app_labels) == 1
                    else f"No changes detected in apps '{', '.join(app_labels)}'"
                    if app_labels
                    else "No changes detected"
                )
                self.log(msg)
        elif check_changes:
            sys.exit(1)
        elif self.update:
            self.write_to_last_migration_files(changes)
        else:
            self.write_migration_files(changes)

    def _check_app_labels(self, app_labels):
        has_bad_labels = False
        for app_label in app_labels:
            try:
                apps.get_app_config(app_label)
            except LookupError as err:
                self.stderr.write(str(err))
                has_bad_labels = True
        if has_bad_labels:
            sys.exit(2)

    def _check_consistency(self, loader):
        consistency_check_labels = {config.label for config in apps.get_app_configs()}
        aliases_to_check = connections if settings.DATABASE_ROUTERS else [DEFAULT_DB_ALIAS]
        for alias in sorted(aliases_to_check):
            connection = connections[alias]
            if connection.settings_dict["ENGINE"] != "django.db.backends.dummy" and any(
                router.allow_migrate(connection.alias, app_label, model_name=model._meta.object_name)
                for app_label in consistency_check_labels
                for model in apps.get_app_config(app_label).get_models()
            ):
                try:
                    loader.check_consistent_history(connection)
                except OperationalError as error:
                    warnings.warn(
                        f"Got an error checking a consistent migration history for database connection '{alias}': {error}",
                        RuntimeWarning,
                    )

    def write_to_last_migration_files(self, changes):
        loader = MigrationLoader(connections[DEFAULT_DB_ALIAS])
        new_changes = {}
        update_previous_migration_paths = {}
        for app_label, app_migrations in changes.items():
            leaf_nodes = loader.graph.leaf_nodes(app=app_label)
            if not leaf_nodes:
                raise CommandError(f"App {app_label} has no migration, cannot update last migration.")
            leaf_node = leaf_nodes[0]
            leaf_migration = loader.graph.nodes[leaf_node]
            if leaf_migration.replaces:
                raise CommandError(f"Cannot update squash migration '{leaf_migration}'.")
            if leaf_node in loader.applied_migrations:
                raise CommandError(f"Cannot update applied migration '{leaf_migration}'.")
            
            depending = [m for m in loader.disk_migrations.values() if leaf_node in m.dependencies]
            if depending:
                raise CommandError(f"Cannot update migration '{leaf_migration}' that migrations {', '.join(map(str, depending))} depend on.")
            
            for migration in app_migrations:
                leaf_migration.operations.extend(migration.operations)
                for dep in migration.dependencies:
                    if isinstance(dep, SwappableTuple):
                        leaf_migration.dependencies.append(("__setting__", "AUTH_USER_MODEL") if settings.AUTH_USER_MODEL == dep.setting else dep)
                    elif dep[0] != migration.app_label:
                        leaf_migration.dependencies.append(dep)
            
            leaf_migration.operations = MigrationOptimizer().optimize(leaf_migration.operations, app_label)
            prev_path = MigrationWriter(leaf_migration).path
            suggested = f"{leaf_migration.name[:4]}_{leaf_migration.suggest_name()}"
            leaf_migration.name = f"{leaf_migration.name}_updated" if leaf_migration.name == suggested else suggested
            new_changes[app_label] = [leaf_migration]
            update_previous_migration_paths[app_label] = prev_path

        self.write_migration_files(new_changes, update_previous_migration_paths)

    def write_migration_files(self, changes, update_previous_migration_paths=None):
        directory_created = {}
        for app_label, app_migrations in changes.items():
            if self.verbosity >= 1:
                self.log(self.style.MIGRATE_HEADING(f"Migrations for '{app_label}':"))
            for migration in app_migrations:
                writer = MigrationWriter(migration, self.include_header)
                migration_string = self.get_relative_path(writer.path)
                if self.verbosity >= 1:
                    self.log(f"  {self.style.MIGRATE_LABEL(migration_string)}")
                    for op in migration.operations:
                        self.log(f"    - {op.describe()}")
                    if self.scriptable:
                        self.stdout.write(migration_string)
                if not self.dry_run:
                    migrations_dir = os.path.dirname(writer.path)
                    if not directory_created.get(app_label):
                        os.makedirs(migrations_dir, exist_ok=True)
                        init_path = os.path.join(migrations_dir, "__init__.py")
                        if not os.path.isfile(init_path):
                            open(init_path, "w").close()
                        directory_created[app_label] = True
                    with open(writer.path, "w", encoding="utf-8") as fh:
                        fh.write(writer.as_string())
                        self.written_files.append(writer.path)
                    if update_previous_migration_paths:
                        prev_path = update_previous_migration_paths[app_label]
                        if writer.needs_manual_porting:
                            self.log(self.style.WARNING(f"Updated migration {migration_string} requires manual porting.\nPrevious migration {self.get_relative_path(prev_path)} was kept."))
                        else:
                            os.remove(prev_path)
                            self.log(f"Deleted {self.get_relative_path(prev_path)}")
                elif self.verbosity == 3:
                    self.log(self.style.MIGRATE_HEADING(f"Full migrations file '{writer.filename}':"))
                    self.log(writer.as_string())
        run_formatters(self.written_files)

    @staticmethod
    def get_relative_path(path):
        try:
            rel = os.path.relpath(path)
            return path if rel.startswith("..") else rel
        except ValueError:
            return path

    def handle_merge(self, loader, conflicts):
        questioner = InteractiveMigrationQuestioner(prompt_output=self.log_output) if self.interactive else MigrationQuestioner(defaults={"ask_merge": True})
        for app_label, migration_names in conflicts.items():
            merge_migrations = []
            for name in migration_names:
                m = loader.get_migration(app_label, name)
                m.ancestry = [mig for mig in loader.graph.forwards_plan((app_label, name)) if mig[0] == m.app_label]
                merge_migrations.append(m)
            
            generations = zip(*(m.ancestry for m in merge_migrations))
            common_count = sum(1 for _ in takewhile(lambda s: all(i == s[0] for i in s[1:]), generations))
            if not common_count:
                raise ValueError(f"Could not find common ancestor of {migration_names}")
            
            for m in merge_migrations:
                m.branch = m.ancestry[common_count:]
                m.merged_operations = sum((loader.get_migration(n, nm).operations for n, nm in m.branch), [])
            
            if self.verbosity > 0:
                self.log(self.style.MIGRATE_HEADING(f"Merging {app_label}"))
                for m in merge_migrations:
                    self.log(self.style.MIGRATE_LABEL(f"  Branch {m.name}"))
                    for op in m.merged_operations:
                        self.log(f"    - {op.describe()}")
            
            if questioner.ask_merge(app_label):
                numbers = [MigrationAutodetector.parse_number(m.name) for m in merge_migrations]
                biggest = max((x for x in numbers if x is not None), default=1)
                subclass = type("Migration", (Migration,), {"dependencies": [(app_label, m.name) for m in merge_migrations]})
                parts = ["%04i" % (biggest + 1), self.migration_name or "merge"]
                if not self.migration_name:
                    leaf_names = "_".join(sorted(m.name for m in merge_migrations))
                    parts.append(get_migration_name_timestamp() if len(leaf_names) > 47 else leaf_names)
                
                new_migration = subclass("_".join(parts), app_label)
                writer = MigrationWriter(new_migration, self.include_header)
                if not self.dry_run:
                    with open(writer.path, "w", encoding="utf-8") as fh:
                        fh.write(writer.as_string())
                    run_formatters([writer.path])
                    if self.verbosity > 0:
                        self.log(f"\nCreated new merge migration {writer.path}")
                        if self.scriptable:
                            self.stdout.write(writer.path)
                elif self.verbosity == 3:
                    self.log(self.style.MIGRATE_HEADING(f"Full merge migrations file '{writer.filename}':"))
                    self.log(writer.as_string())