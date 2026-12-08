from django.conf import Settings, global_settings, settings
from django.core.management.base import BaseCommand


def module_to_dict(module, omittable=lambda k: k.startswith("_") or not k.isupper()):
    """Convert a module namespace to a Python dictionary."""
    return {k: repr(getattr(module, k)) for k in dir(module) if not omittable(k)}


class Command(BaseCommand):
    help = """Displays differences between the current settings.py and Django's
    default settings."""

    requires_system_checks = []

    def add_arguments(self, parser):
        parser.add_argument(
            "--all",
            action="store_true",
            help=(
                'Display all settings, regardless of their value. In "hash" '
                'mode, default values are prefixed by "###".'
            ),
        )
        parser.add_argument(
            "--default",
            metavar="MODULE",
            help=(
                "The settings module to compare the current settings against. Leave "
                "empty to compare against Django's default settings."
            ),
        )
        parser.add_argument(
            "--output",
            default="hash",
            choices=("hash", "unified"),
            help=(
                "Selects the output format. 'hash' mode displays each changed "
                "setting, with the settings that don't appear in the defaults "
                "followed by ###. 'unified' mode prefixes the default setting "
                "with a minus sign, followed by the changed setting prefixed "
                "with a plus sign."
            ),
        )

    def handle(self, **options):
        # Because settings are imported lazily, we need to explicitly load them.
        if not settings.configured:
            settings._setup()

        user_settings = module_to_dict(settings._wrapped)
        default_module = options["default"]
        default_settings = module_to_dict(
            Settings(default_module) if default_module else global_settings
        )

        output_format = options["output"]
        if output_format == "hash":
            lines = self.output_hash(user_settings, default_settings, options["all"])
        else:
            lines = self.output_unified(user_settings, default_settings, options["all"])

        return "\n".join(lines)

    def output_hash(self, user_settings, default_settings, show_all):
        # Inspired by Postfix's "postconf -n".
        output = []
        for key in sorted(user_settings):
            val = user_settings[key]
            if key not in default_settings:
                output.append(f"{key} = {val}  ###")
            elif val != default_settings[key]:
                output.append(f"{key} = {val}")
            elif show_all:
                output.append(f"### {key} = {val}")
        return output

    def output_unified(self, user_settings, default_settings, show_all):
        output = []
        for key in sorted(user_settings):
            val = user_settings[key]
            if key not in default_settings:
                output.append(self.style.SUCCESS(f"+ {key} = {val}"))
            elif val != default_settings[key]:
                output.append(self.style.ERROR(f"- {key} = {default_settings[key]}"))
                output.append(self.style.SUCCESS(f"+ {key} = {val}"))
            elif show_all:
                output.append(f"  {key} = {val}")
        return output