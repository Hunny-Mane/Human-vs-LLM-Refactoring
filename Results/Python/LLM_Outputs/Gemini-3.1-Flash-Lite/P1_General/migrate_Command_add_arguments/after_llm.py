import sys
import time
from importlib import import_module

from django.apps import apps
from django.core.management.base import BaseCommand, CommandError, no_translations
from django.core.management.sql import emit_post_migrate_signal, emit_pre_migrate_signal
from django.db import DEFAULT_DB_ALIAS, connections, router
from django.db.migrations.autodetector import MigrationAutodetector
from django.db.migrations.executor import MigrationExecutor
from django.db.migrations.loader import AmbiguityError
from django.db.migrations.state import ModelState, ProjectState
from django.utils.module_loading import module_has_submodule
from django.utils.text import Truncator


class Command(BaseCommand):
    help = "Updates database schema. Manages both apps with migrations and those without."
    requires_system_checks = []

    def add_arguments(self, parser):
        parser.add_argument("--skip-checks", action="store_true", help="Skip system checks.")
        parser.add_argument("app_label", nargs="?", help="App label of an application to synchronize the state.")
        parser.add_argument("migration_name", nargs="?", help='Database state will be brought to the state after that migration. Use the name "zero" to unapply all migrations.')
        parser.add_argument("--noinput", "--no-input", action="store_false", dest="interactive", help="Tells Django to NOT prompt the user for input of any kind.")
        parser.add_argument("--database", default=DEFAULT_DB_ALIAS, help='Nominates a database to synchronize. Defaults to the "default" database.')
        parser.add_argument("--fake", action="store_true", help="Mark migrations as run without actually running them.")
        parser.add_argument("--fake-initial", action="store_true", help="Detect if tables already exist and fake-apply initial migrations if so.")
        parser.add_argument("--plan", action="store_true", help="Shows a list of the migration actions that will be performed.")
        parser.add_argument("--run-syncdb", action="store_true", help="Creates tables for apps without migrations.")
        parser.add_argument("--check", action="store_true", dest="check_unapplied", help="Exits with a non-zero status if unapplied migrations exist.")
        parser.add_argument("--prune", action="store_true", dest="prune", help="Delete nonexistent migrations from the django_migrations table.")

    @no_translations
    def handle(self, *args, **options):
        database = options["database"]
        if not options["skip_checks"]:
            self.check(databases=[database])

        self.verbosity = options["verbosity"]
        self.interactive = options["interactive"]

        for app_config in apps.get_app_configs():
            if module_has_submodule(app_config.module, "management"):
                import_module(".management", app_config.name)

        connection = connections[database]
        connection.prepare_database()
        executor = MigrationExecutor(connection, self.migration_progress_callback)
        executor.loader.check_consistent_history(connection)

        conflicts = executor.loader.detect_conflicts()
        if conflicts:
            name_str = "; ".join("%s in %s" % (", ".join(names), app) for app, names in conflicts.items())
            raise CommandError(f"Conflicting migrations detected; multiple leaf nodes in the migration graph: ({name_str}).\nTo fix them run 'python manage.py makemigrations --merge'")

        run_syncdb = options["run_syncdb"]
        app_label = options["app_label"]
        target_app_labels_only = True

        if app_label:
            try:
                apps.get_app_config(app_label)
            except LookupError as err:
                raise CommandError(str(err))
            if run_syncdb and app_label in executor.loader.migrated_apps:
                raise CommandError(f"Can't use run_syncdb with app '{app_label}' as it has migrations.")
            elif not run_syncdb and app_label not in executor.loader.migrated_apps:
                raise CommandError(f"App '{app_label}' does not have migrations.")

        if app_label and options["migration_name"]:
            migration_name = options["migration_name"]
            if migration_name == "zero":
                targets = [(app_label, None)]
            else:
                try:
                    migration = executor.loader.get_migration_by_prefix(app_label, migration_name)
                except AmbiguityError:
                    raise CommandError(f"More than one migration matches '{migration_name}' in app '{app_label}'.")
                except KeyError:
                    raise CommandError(f"Cannot find a migration matching '{migration_name}' from app '{app_label}'.")
                target = (app_label, migration.name)
                if target not in executor.loader.graph.nodes and target in executor.loader.replacements:
                    target = executor.loader.replacements[target].replaces[-1]
                targets = [target]
            target_app_labels_only = False
        elif app_label:
            targets = [key for key in executor.loader.graph.leaf_nodes() if key[0] == app_label]
        else:
            targets = executor.loader.graph.leaf_nodes()

        if options["prune"]:
            self._handle_prune(executor, app_label)
            return

        plan = executor.migration_plan(targets)
        if options["plan"]:
            self._print_plan(plan, options["check_unapplied"])
            return
        if options["check_unapplied"] and plan:
            sys.exit(1)

        run_syncdb = run_syncdb and executor.loader.unmigrated_apps
        if self.verbosity >= 1:
            self._print_operations_info(run_syncdb, target_app_labels_only, targets, app_label, executor)

        pre_migrate_state = executor._create_project_state(with_applied_migrations=True)
        emit_pre_migrate_signal(self.verbosity, self.interactive, connection.alias, stdout=self.stdout, apps=pre_migrate_state.apps, plan=plan)

        if run_syncdb:
            if self.verbosity >= 1:
                self.stdout.write(self.style.MIGRATE_HEADING("Synchronizing apps without migrations:"))
            self.sync_apps(connection, [app_label] if app_label else executor.loader.unmigrated_apps)

        if self.verbosity >= 1:
            self.stdout.write(self.style.MIGRATE_HEADING("Running migrations:"))
        
        if not plan:
            if self.verbosity >= 1:
                self.stdout.write("  No migrations to apply.")
                self._check_for_unmigrated_changes(executor)
            fake = fake_initial = False
        else:
            fake, fake_initial = options["fake"], options["fake_initial"]

        post_migrate_state = executor.migrate(targets, plan=plan, state=pre_migrate_state.clone(), fake=fake, fake_initial=fake_initial)
        post_migrate_state.clear_delayed_apps_cache()
        post_migrate_apps = post_migrate_state.apps

        with post_migrate_apps.bulk_update():
            model_keys = [(m.app_label, m.name_lower) for m in post_migrate_apps.real_models]
            for key in model_keys:
                post_migrate_apps.unregister_model(*key)
        post_migrate_apps.render_multiple([ModelState.from_model(apps.get_model(*k)) for k in model_keys])

        emit_post_migrate_signal(self.verbosity, self.interactive, connection.alias, stdout=self.stdout, apps=post_migrate_apps, plan=plan)

    def _handle_prune(self, executor, app_label):
        if not app_label:
            raise CommandError("Migrations can be pruned only when an app is specified.")
        to_prune = sorted(m for m in (set(executor.loader.applied_migrations) - set(executor.loader.disk_migrations)) if m[0] == app_label)
        if self.verbosity > 0:
            self.stdout.write("Pruning migrations:", self.style.MIGRATE_HEADING)
        for app, name in to_prune:
            if self.verbosity > 0:
                self.stdout.write(self.style.MIGRATE_LABEL(f"  Pruning {app}.{name}"), ending="")
            executor.recorder.record_unapplied(app, name)
            if self.verbosity > 0:
                self.stdout.write(self.style.SUCCESS(" OK"))
        if not to_prune and self.verbosity > 0:
            self.stdout.write("  No migrations to prune.")

    def _print_plan(self, plan, check_unapplied):
        self.stdout.write("Planned operations:", self.style.MIGRATE_LABEL)
        if not plan:
            self.stdout.write("  No planned migration operations.")
        else:
            for migration, backwards in plan:
                self.stdout.write(str(migration), self.style.MIGRATE_HEADING)
                for operation in migration.operations:
                    msg, err = self.describe_operation(operation, backwards)
                    self.stdout.write("    " + msg, self.style.WARNING if err else None)
            if check_unapplied:
                sys.exit(1)

    def _print_operations_info(self, run_syncdb, target_app_labels_only, targets, app_label, executor):
        self.stdout.write(self.style.MIGRATE_HEADING("Operations to perform:"))
        if run_syncdb:
            label = app_label or (", ".join(sorted(executor.loader.unmigrated_apps)))
            self.stdout.write(self.style.MIGRATE_LABEL(f"  Synchronize unmigrated app{'s' if not app_label else ''}: ") + label)
        if target_app_labels_only:
            self.stdout.write(self.style.MIGRATE_LABEL("  Apply all migrations: ") + (", ".join(sorted({a for a, n in targets})) or "(none)"))
        elif targets[0][1] is None:
            self.stdout.write(self.style.MIGRATE_LABEL("  Unapply all migrations: ") + str(targets[0][0]))
        else:
            self.stdout.write(self.style.MIGRATE_LABEL("  Target specific migration: ") + f"{targets[0][1]}, from {targets[0][0]}")

    def _check_for_unmigrated_changes(self, executor):
        autodetector = MigrationAutodetector(executor.loader.project_state(), ProjectState.from_apps(apps))
        changes = autodetector.changes(graph=executor.loader.graph)
        if changes:
            self.stdout.write(self.style.NOTICE("  Your models in app(s): %s have changes that are not yet reflected in a migration." % ", ".join(repr(a) for a in sorted(changes))))
            self.stdout.write(self.style.NOTICE("  Run 'manage.py makemigrations' to make new migrations."))

    def migration_progress_callback(self, action, migration=None, fake=False):
        if self.verbosity < 1: return
        if action.endswith("_start"):
            self.start = time.monotonic() if self.verbosity > 1 else None
            self.stdout.write(f"  {'Applying' if 'apply' in action else 'Unapplying' if 'unapply' in action else 'Rendering model states'} {migration if migration else ''}...", ending="")
            self.stdout.flush()
        else:
            elapsed = f" ({time.monotonic() - self.start:.3f}s)" if self.start else ""
            status = " FAKED" if fake else " OK" if "apply" in action else " DONE"
            self.stdout.write(self.style.SUCCESS(status + elapsed))

    def sync_apps(self, connection, app_labels):
        with connection.cursor() as cursor:
            tables = connection.introspection.table_names(cursor)
        def model_installed(m):
            conv = connection.introspection.identifier_converter
            return not (conv(m._meta.db_table) in tables or (m._meta.auto_created and conv(m._meta.auto_created._meta.db_table) in tables))
        
        if self.verbosity >= 1: self.stdout.write("  Creating tables...")
        with connection.schema_editor() as editor:
            for app_config in apps.get_app_configs():
                if app_config.models_module and app_config.label in app_labels:
                    for model in filter(model_installed, router.get_migratable_models(app_config, connection.alias, include_auto_created=False)):
                        if model._meta.can_migrate(connection):
                            if self.verbosity >= 1: self.stdout.write(f"    Creating table {model._meta.db_table}")
                            editor.create_model(model)
        if self.verbosity >= 1: self.stdout.write("    Running deferred SQL...")

    @staticmethod
    def describe_operation(operation, backwards):
        code = getattr(operation, "reverse_code" if backwards else "code", None)
        action = (code.__doc__ or "") if code else getattr(operation, "reverse_sql" if backwards else "sql", "")
        prefix, is_error = ("Undo ", False) if not action and backwards else ("", False)
        if not action and backwards and not hasattr(operation, "sql"):
            action, is_error = "IRREVERSIBLE", True
        return prefix + operation.describe() + (f" -> {str(action).replace(chr(10), '')}"[:40] if action else ""), is_error