import glob
import os
import re
import sys
from functools import total_ordering
from itertools import dropwhile
from pathlib import Path

import django
from django.conf import settings
from django.core.exceptions import ImproperlyConfigured
from django.core.files.temp import NamedTemporaryFile
from django.core.management.base import BaseCommand, CommandError
from django.core.management.utils import (
    find_command,
    handle_extensions,
    is_ignored_path,
    popen_wrapper,
)
from django.utils.encoding import DEFAULT_LOCALE_ENCODING
from django.utils.functional import cached_property
from django.utils.jslex import prepare_js_for_gettext
from django.utils.regex_helper import _lazy_re_compile
from django.utils.text import get_text_list
from django.utils.translation import templatize

plural_forms_re = _lazy_re_compile(
    r'^(?P<value>"Plural-Forms.+?\\n")\s*$', re.MULTILINE | re.DOTALL
)
STATUS_OK = 0
NO_LOCALE_DIR = object()


def check_programs(*programs):
    for program in programs:
        if find_command(program) is None:
            raise CommandError(
                "Can't find %s. Make sure you have GNU gettext tools 0.15 or "
                "newer installed." % program
            )


def is_valid_locale(locale):
    return re.match(r"^[a-z]+$", locale) or re.match(r"^[a-z]+_[A-Z].*$", locale)


@total_ordering
class TranslatableFile:
    def __init__(self, dirpath, file_name, locale_dir):
        self.file = file_name
        self.dirpath = dirpath
        self.locale_dir = locale_dir

    def __repr__(self):
        return "<%s: %s>" % (
            self.__class__.__name__,
            os.sep.join([self.dirpath, self.file]),
        )

    def __eq__(self, other):
        return self.path == other.path

    def __lt__(self, other):
        return self.path < other.path

    @property
    def path(self):
        return os.path.join(self.dirpath, self.file)


class BuildFile:
    """
    Represent the state of a translatable file during the build process.
    """

    def __init__(self, command, domain, translatable):
        self.command = command
        self.domain = domain
        self.translatable = translatable

    @cached_property
    def is_templatized(self):
        if self.domain == "djangojs":
            return self.command.gettext_version < (0, 18, 3)
        if self.domain == "django":
            return os.path.splitext(self.translatable.file)[1] != ".py"
        return False

    @cached_property
    def path(self):
        return self.translatable.path

    @cached_property
    def work_path(self):
        if not self.is_templatized:
            return self.path
        extension = {"djangojs": "c", "django": "py"}.get(self.domain)
        return os.path.join(self.translatable.dirpath, f"{self.translatable.file}.{extension}")

    def preprocess(self):
        if not self.is_templatized:
            return

        with open(self.path, encoding="utf-8") as fp:
            src_data = fp.read()

        if self.domain == "djangojs":
            content = prepare_js_for_gettext(src_data)
        else:
            content = templatize(src_data, origin=self.path[2:])

        with open(self.work_path, "w", encoding="utf-8") as fp:
            fp.write(content)

    def postprocess_messages(self, msgs):
        if not self.is_templatized:
            return msgs

        if os.name == "nt":
            old_path, new_path = self.work_path, self.path
        else:
            old_path, new_path = self.work_path[2:], self.path[2:]

        return re.sub(
            r"^(#: .*)(" + re.escape(old_path) + r")",
            lambda match: match[0].replace(old_path, new_path),
            msgs,
            flags=re.MULTILINE,
        )

    def cleanup(self):
        if self.is_templatized and os.path.exists(self.work_path):
            os.unlink(self.work_path)


def normalize_eols(raw_contents):
    lines_list = raw_contents.splitlines()
    if lines_list and lines_list[-1]:
        lines_list.append("")
    return "\n".join(lines_list)


def write_pot_file(potfile, msgs):
    pot_lines = msgs.splitlines()
    if os.path.exists(potfile):
        lines = dropwhile(len, pot_lines)
    else:
        lines = []
        found, header_read = False, False
        for line in pot_lines:
            if not found and not header_read:
                if "charset=CHARSET" in line:
                    found = True
                    line = line.replace("charset=CHARSET", "charset=UTF-8")
            if not line and not found:
                header_read = True
            lines.append(line)
    
    with open(potfile, "a", encoding="utf-8", newline="\n") as fp:
        fp.write("\n".join(lines))


class Command(BaseCommand):
    help = (
        "Runs over the entire source tree of the current directory and pulls out all "
        "strings marked for translation. It creates (or updates) a message file in the "
        "conf/locale (in the django tree) or locale (for projects and applications) "
        "directory.\n\nYou must run this command with one of either the --locale, "
        "--exclude, or --all options."
    )

    translatable_file_class = TranslatableFile
    build_file_class = BuildFile
    requires_system_checks = []
    msgmerge_options = ["-q", "--backup=none", "--previous", "--update"]
    msguniq_options = ["--to-code=utf-8"]
    msgattrib_options = ["--no-obsolete"]
    xgettext_options = ["--from-code=UTF-8", "--add-comments=Translators"]

    def add_arguments(self, parser):
        parser.add_argument("--locale", "-l", default=[], action="append")
        parser.add_argument("--exclude", "-x", default=[], action="append")
        parser.add_argument("--domain", "-d", default="django")
        parser.add_argument("--all", "-a", action="store_true")
        parser.add_argument("--extension", "-e", dest="extensions", action="append")
        parser.add_argument("--symlinks", "-s", action="store_true")
        parser.add_argument("--ignore", "-i", action="append", dest="ignore_patterns", default=[])
        parser.add_argument("--no-default-ignore", action="store_false", dest="use_default_ignore_patterns")
        parser.add_argument("--no-wrap", action="store_true")
        parser.add_argument("--no-location", action="store_true")
        parser.add_argument("--add-location", choices=("full", "file", "never"), const="full", nargs="?")
        parser.add_argument("--no-obsolete", action="store_true")
        parser.add_argument("--keep-pot", action="store_true")

    def handle(self, *args, **options):
        self.domain = options["domain"]
        self.verbosity = options["verbosity"]
        self.symlinks = options["symlinks"]
        self.no_obsolete = options["no_obsolete"]
        self.keep_pot = options["keep_pot"]

        ignore_patterns = options["ignore_patterns"]
        if options["use_default_ignore_patterns"]:
            ignore_patterns += ["CVS", ".*", "*~", "*.pyc"]
        self.ignore_patterns = list(set(ignore_patterns))

        for opt in ["no_wrap", "no_location"]:
            if options[opt]:
                flag = f"--{opt.replace('_', '-')}"
                self.msgmerge_options.append(flag)
                self.msguniq_options.append(flag)
                self.msgattrib_options.append(flag)
                self.xgettext_options.append(flag)

        if options["add_location"]:
            if self.gettext_version < (0, 19):
                raise CommandError("The --add-location option requires gettext 0.19 or later.")
            arg = f"--add-location={options['add_location']}"
            self.msgmerge_options.append(arg)
            self.msguniq_options.append(arg)
            self.msgattrib_options.append(arg)
            self.xgettext_options.append(arg)

        if self.domain not in ("django", "djangojs"):
            raise CommandError("currently makemessages only supports domains 'django' and 'djangojs'")
        
        exts = options["extensions"] or (["js"] if self.domain == "djangojs" else ["html", "txt", "py"])
        self.extensions = handle_extensions(exts)

        if (not options["locale"] and not options["exclude"] and not options["all"]) or self.domain is None:
            raise CommandError("Type '%s help %s' for usage information." % (os.path.basename(sys.argv[0]), sys.argv[1]))

        self.locale_paths = []
        self.default_locale_path = None
        if os.path.isdir(os.path.join("conf", "locale")):
            self.locale_paths = [os.path.abspath(os.path.join("conf", "locale"))]
            self.default_locale_path = self.locale_paths[0]
            self.invoked_for_django = True
        else:
            self.invoked_for_django = False
            if self.settings_available:
                self.locale_paths.extend(settings.LOCALE_PATHS)
            if os.path.isdir("locale"):
                self.locale_paths.append(os.path.abspath("locale"))
            if self.locale_paths:
                self.default_locale_path = self.locale_paths[0]
                os.makedirs(self.default_locale_path, exist_ok=True)

        all_locales = [lang for lang in map(os.path.basename, filter(os.path.isdir, glob.glob("%s/*" % self.default_locale_path))) if re.match(r"[a-z]{2}", lang)]
        locales = all_locales if options["all"] else set(options["locale"] or all_locales).difference(options["exclude"])

        if locales:
            check_programs("msguniq", "msgmerge", "msgattrib")
        check_programs("xgettext")

        try:
            potfiles = self.build_potfiles()
            for locale in locales:
                if not is_valid_locale(locale):
                    match = re.match(r"^(?P<language>[a-zA-Z]+)(?P<separator>[^a-zA-Z])(?P<territory>.+)$", locale)
                    proposed = f"{match['language'].lower()}_{match['territory'][:2].upper()}{match['territory'][2:]}" if match else locale.lower()
                    self.stdout.write(f"invalid locale {locale}, did you mean {proposed}?" if is_valid_locale(proposed) else f"invalid locale {locale}")
                    continue
                if self.verbosity > 0:
                    self.stdout.write("processing locale %s" % locale)
                for potfile in potfiles:
                    self.write_po_file(potfile, locale)
        finally:
            if not self.keep_pot:
                self.remove_potfiles()

    @cached_property
    def gettext_version(self):
        out, _, _ = popen_wrapper(["xgettext", "--version"], stdout_encoding=DEFAULT_LOCALE_ENCODING)
        m = re.search(r"(\d+)\.(\d+)\.?(\d+)?", out)
        if not m:
            raise CommandError("Unable to get gettext version. Is it installed?")
        return tuple(int(d) for d in m.groups() if d is not None)

    @cached_property
    def settings_available(self):
        try:
            return bool(settings.LOCALE_PATHS)
        except ImproperlyConfigured:
            return False

    def build_potfiles(self):
        self.remove_potfiles()
        self.process_files(self.find_files("."))
        potfiles = []
        for path in self.locale_paths:
            potfile = os.path.join(path, "%s.pot" % self.domain)
            if not os.path.exists(potfile):
                continue
            msgs, errors, status = popen_wrapper(["msguniq"] + self.msguniq_options + [potfile])
            if errors and status != STATUS_OK:
                raise CommandError("errors happened while running msguniq\n%s" % errors)
            with open(potfile, "w", encoding="utf-8") as fp:
                fp.write(normalize_eols(msgs))
            potfiles.append(potfile)
        return potfiles

    def remove_potfiles(self):
        for path in self.locale_paths:
            pot_path = os.path.join(path, "%s.pot" % self.domain)
            if os.path.exists(pot_path):
                os.unlink(pot_path)

    def find_files(self, root):
        all_files = []
        ignored_roots = [os.path.normpath(p) for p in (settings.MEDIA_ROOT, settings.STATIC_ROOT) if p and self.settings_available]
        for dirpath, dirnames, filenames in os.walk(root, topdown=True, followlinks=self.symlinks):
            for dirname in dirnames[:]:
                if is_ignored_path(os.path.normpath(os.path.join(dirpath, dirname)), self.ignore_patterns) or os.path.join(os.path.abspath(dirpath), dirname) in ignored_roots:
                    dirnames.remove(dirname)
                elif dirname == "locale":
                    dirnames.remove(dirname)
                    self.locale_paths.insert(0, os.path.join(os.path.abspath(dirpath), dirname))
            for filename in filenames:
                if os.path.splitext(filename)[1] in self.extensions and not is_ignored_path(os.path.normpath(os.path.join(dirpath, filename)), self.ignore_patterns):
                    locale_dir = next((p for p in self.locale_paths if os.path.abspath(dirpath).startswith(os.path.dirname(p))), self.default_locale_path or NO_LOCALE_DIR)
                    all_files.append(self.translatable_file_class(dirpath, filename, locale_dir))
        return sorted(all_files)

    def process_files(self, file_list):
        file_groups = {}
        for translatable in file_list:
            file_groups.setdefault(translatable.locale_dir, []).append(translatable)
        for locale_dir, files in file_groups.items():
            self.process_locale_dir(locale_dir, files)

    def process_locale_dir(self, locale_dir, files):
        build_files = []
        for translatable in files:
            build_file = self.build_file_class(self, self.domain, translatable)
            try:
                build_file.preprocess()
            except Exception:
                for bf in build_files: bf.cleanup()
                raise
            build_files.append(build_file)

        is_templatized = build_files[0].is_templatized
        args = ["xgettext", "-d", self.domain, "--output=-"]
        args.append("--language=%s" % ("C" if is_templatized else "JavaScript" if self.domain == "djangojs" else "Python"))
        args.extend(["--keyword=gettext_noop", "--keyword=gettext_lazy", "--keyword=ngettext_lazy:1,2", "--keyword=pgettext:1c,2", "--keyword=npgettext:1c,2,3"])
        if self.domain == "django":
            args.extend(["--keyword=pgettext_lazy:1c,2", "--keyword=npgettext_lazy:1c,2,3"])

        with NamedTemporaryFile(mode="w+") as input_files_list:
            input_files_list.write("\n".join(bf.work_path for bf in build_files))
            input_files_list.flush()
            args.extend(["--files-from", input_files_list.name] + self.xgettext_options)
            msgs, errors, status = popen_wrapper(args)

        if errors and status != STATUS_OK:
            for bf in build_files: bf.cleanup()
            raise CommandError("errors happened while running xgettext\n%s" % errors)

        if msgs:
            if locale_dir is NO_LOCALE_DIR:
                for bf in build_files: bf.cleanup()
                raise CommandError("Unable to find a locale path.")
            for bf in build_files: msgs = bf.postprocess_messages(msgs)
            write_pot_file(os.path.join(locale_dir, "%s.pot" % self.domain), msgs)
        for bf in build_files: bf.cleanup()

    def write_po_file(self, potfile, locale):
        basedir = os.path.join(os.path.dirname(potfile), locale, "LC_MESSAGES")
        os.makedirs(basedir, exist_ok=True)
        pofile = os.path.join(basedir, "%s.po" % self.domain)
        if os.path.exists(pofile):
            popen_wrapper(["msgmerge"] + self.msgmerge_options + [pofile, potfile])
            msgs = Path(pofile).read_text(encoding="utf-8")
        else:
            with open(potfile, encoding="utf-8") as fp: msgs = fp.read()
            if not self.invoked_for_django: msgs = self.copy_plural_forms(msgs, locale)
        
        msgs = normalize_eols(msgs).replace("#. #-#-#-#-#  %s.pot (PACKAGE VERSION)  #-#-#-#-#\n" % self.domain, "")
        with open(pofile, "w", encoding="utf-8") as fp: fp.write(msgs)
        if self.no_obsolete:
            popen_wrapper(["msgattrib"] + self.msgattrib_options + ["-o", pofile, pofile])

    def copy_plural_forms(self, msgs, locale):
        django_dir = os.path.normpath(os.path.dirname(django.__file__))
        domains = ("djangojs", "django") if self.domain == "djangojs" else ("django",)
        for domain in domains:
            django_po = os.path.join(django_dir, "conf", "locale", locale, "LC_MESSAGES", "%s.po" % domain)
            if os.path.exists(django_po):
                with open(django_po, encoding="utf-8") as fp:
                    m = plural_forms_re.search(fp.read())
                    if m:
                        lines = []
                        found = False
                        for line in msgs.splitlines():
                            if not found and (not line or plural_forms_re.search(line)):
                                line, found = m["value"], True
                            lines.append(line)
                        return "\n".join(lines)
        return msgs