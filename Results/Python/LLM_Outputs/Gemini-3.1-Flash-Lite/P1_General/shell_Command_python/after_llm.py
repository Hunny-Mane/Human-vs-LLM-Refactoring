import os
import select
import sys
import traceback

from django.core.management import BaseCommand, CommandError
from django.utils.datastructures import OrderedSet


class Command(BaseCommand):
    help = (
        "Runs a Python interactive interpreter. Tries to use IPython or "
        "bpython, if one of them is available. Any standard input is executed "
        "as code."
    )

    requires_system_checks = []
    shells = ["ipython", "bpython", "python"]

    def add_arguments(self, parser):
        parser.add_argument(
            "--no-startup",
            action="store_true",
            help=(
                "When using plain Python, ignore the PYTHONSTARTUP environment "
                "variable and ~/.pythonrc.py script."
            ),
        )
        parser.add_argument(
            "-i",
            "--interface",
            choices=self.shells,
            help=(
                'Specify an interactive interpreter interface. Available options: '
                '"ipython", "bpython", and "python"'
            ),
        )
        parser.add_argument(
            "-c",
            "--command",
            help=(
                "Instead of opening an interactive shell, run a command as Django and "
                "exit."
            ),
        )

    def ipython(self, options):
        from IPython import start_ipython

        start_ipython(argv=[])

    def bpython(self, options):
        import bpython

        bpython.embed()

    def python(self, options):
        import code

        imported_objects = {}

        if not options["no_startup"]:
            startup_files = [
                os.environ.get("PYTHONSTARTUP"),
                os.path.expanduser("~/.pythonrc.py"),
            ]
            for pythonrc in OrderedSet(filter(None, startup_files)):
                if os.path.isfile(pythonrc):
                    try:
                        with open(pythonrc) as handle:
                            exec(compile(handle.read(), pythonrc, "exec"), imported_objects)
                    except Exception:
                        traceback.print_exc()

        try:
            hook = sys.__interactivehook__
        except AttributeError:
            pass
        else:
            try:
                hook()
            except Exception:
                print("Failed calling sys.__interactivehook__")
                traceback.print_exc()

        try:
            import readline
            import rlcompleter

            readline.set_completer(rlcompleter.Completer(imported_objects).complete)
        except ImportError:
            pass

        code.interact(local=imported_objects)

    def handle(self, **options):
        if options["command"]:
            exec(options["command"], globals())
            return

        if (
            sys.platform != "win32"
            and not sys.stdin.isatty()
            and select.select([sys.stdin], [], [], 0)[0]
        ):
            exec(sys.stdin.read(), globals())
            return

        shell_list = [options["interface"]] if options["interface"] else self.shells

        for shell in shell_list:
            try:
                return getattr(self, shell)(options)
            except ImportError:
                continue
        raise CommandError(f"Couldn't import {shell} interface.")