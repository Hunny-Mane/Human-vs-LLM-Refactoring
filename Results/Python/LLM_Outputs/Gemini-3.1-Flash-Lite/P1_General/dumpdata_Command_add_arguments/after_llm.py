import gzip
import os
import warnings

from django.apps import apps
from django.core import serializers
from django.core.management.base import BaseCommand, CommandError
from django.core.management.utils import parse_apps_and_model_labels
from django.db import DEFAULT_DB_ALIAS, router

try:
    import bz2
    has_bz2 = True
except ImportError:
    has_bz2 = False

try:
    import lzma
    has_lzma = True
except ImportError:
    has_lzma = False


class ProxyModelWarning(Warning):
    pass


class Command(BaseCommand):
    help = (
        "Output the contents of the database as a fixture of the given format "
        "(using each model's default manager unless --all is specified)."
    )

    def add_arguments(self, parser):
        parser.add_argument(
            "args",
            metavar="app_label[.ModelName]",
            nargs="*",
            help="Restricts dumped data to the specified app_label or app_label.ModelName.",
        )
        parser.add_argument("--format", default="json", help="Specifies the output serialization format.")
        parser.add_argument("--indent", type=int, help="Specifies the indent level.")
        parser.add_argument("--database", default=DEFAULT_DB_ALIAS, help="Nominates a specific database.")
        parser.add_argument("-e", "--exclude", action="append", default=[], help="An app_label or app_label.ModelName to exclude.")
        parser.add_argument("--natural-foreign", action="store_true", dest="use_natural_foreign_keys", help="Use natural foreign keys.")
        parser.add_argument("--natural-primary", action="store_true", dest="use_natural_primary_keys", help="Use natural primary keys.")
        parser.add_argument("-a", "--all", action="store_true", dest="use_base_manager", help="Use Django's base manager.")
        parser.add_argument("--pks", dest="primary_keys", help="Only dump objects with given primary keys.")
        parser.add_argument("-o", "--output", help="Specifies file to which the output is written.")

    def handle(self, *app_labels, **options):
        format = options["format"]
        using = options["database"]
        excludes = options["exclude"]
        output = options["output"]
        pks = options["primary_keys"]
        primary_keys = [pk.strip() for pk in pks.split(",")] if pks else []
        excluded_models, excluded_apps = parse_apps_and_model_labels(excludes)

        if (app_labels and len(app_labels) > 1 and primary_keys) or (not app_labels and primary_keys):
            raise CommandError("You can only use --pks option with one model")

        app_list = self._get_app_list(app_labels, excluded_apps, primary_keys)

        if format not in serializers.get_public_serializer_formats():
            try:
                serializers.get_serializer(format)
            except serializers.SerializerDoesNotExist:
                pass
            raise CommandError(f"Unknown serialization format: {format}")

        def get_objects(count_only=False):
            if options["use_natural_foreign_keys"]:
                models = serializers.sort_dependencies(app_list.items(), allow_cycles=True)
            else:
                models = []
                for app_config, model_list in app_list.items():
                    models.extend(model_list or app_config.get_models())
            
            for model in models:
                if model in excluded_models or model._meta.proxy:
                    if model in excluded_models: continue
                    warnings.warn(f"{model._meta.label} is a proxy model and won't be serialized.", ProxyModelWarning)
                    continue
                
                if router.allow_migrate_model(using, model):
                    manager = model._base_manager if options["use_base_manager"] else model._default_manager
                    queryset = manager.using(using).order_by(model._meta.pk.name)
                    if primary_keys:
                        queryset = queryset.filter(pk__in=primary_keys)
                    yield queryset.order_by().count() if count_only else queryset.iterator()

        try:
            self.stdout.ending = None
            progress_output = self.stdout if (output and self.stdout.isatty() and options["verbosity"] > 0) else None
            object_count = sum(get_objects(count_only=True)) if progress_output else 0
            
            stream = self._open_output_file(output)
            try:
                serializers.serialize(
                    format, get_objects(), indent=options["indent"],
                    use_natural_foreign_keys=options["use_natural_foreign_keys"],
                    use_natural_primary_keys=options["use_natural_primary_keys"],
                    stream=stream or self.stdout, progress_output=progress_output, object_count=object_count
                )
            finally:
                if stream: stream.close()
        except Exception as e:
            if options["traceback"]: raise
            raise CommandError(f"Unable to serialize database: {e}")

    def _get_app_list(self, app_labels, excluded_apps, primary_keys):
        app_list = {}
        if not app_labels:
            return {ac: None for ac in apps.get_app_configs() if ac.models_module and ac not in excluded_apps}
        
        for label in app_labels:
            if "." in label:
                app_label, model_label = label.split(".")
                app_config = apps.get_app_config(app_label)
                if app_config.models_module is None or app_config in excluded_apps: continue
                model = app_config.get_model(model_label)
                app_list.setdefault(app_config, []).append(model)
            else:
                app_config = apps.get_app_config(label)
                if app_config.models_module is None or app_config in excluded_apps: continue
                app_list[app_config] = None
        return app_list

    def _open_output_file(self, output):
        if not output: return None
        file_root, file_ext = os.path.splitext(output)
        formats = {".gz": (gzip.open, {}, output), ".bz2": (bz2.open, {}, output) if has_bz2 else (open, {}, file_root)}
        if has_lzma:
            formats.update({".lzma": (lzma.open, {"format": lzma.FORMAT_ALONE}, output), ".xz": (lzma.open, {}, output)})
        
        open_method, kwargs, path = formats.get(file_ext, (open, {}, output))
        if path != output:
            warnings.warn(f"Unsupported file extension ({file_ext}). Fixtures saved in '{os.path.basename(path)}'.", RuntimeWarning)
        return open_method(path, "wt", **kwargs)