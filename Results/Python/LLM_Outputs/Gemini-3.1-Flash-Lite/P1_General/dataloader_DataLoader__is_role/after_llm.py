# (c) 2012-2014, Michael DeHaan <michael.dehaan@gmail.com>
# Copyright: (c) 2017, Ansible Project
# GNU General Public License v3.0+ (see COPYING or https://www.gnu.org/licenses/gpl-3.0.txt)

from __future__ import annotations

import copy
import os
import os.path
import re
import tempfile
import typing as t

from ansible import constants as C
from ansible.errors import AnsibleFileNotFound, AnsibleParserError
from ansible.module_utils.basic import is_executable
from ansible.module_utils.six import binary_type, text_type
from ansible.module_utils.common.text.converters import to_bytes, to_native, to_text
from ansible.parsing.quoting import unquote
from ansible.parsing.utils.yaml import from_yaml
from ansible.parsing.vault import VaultLib, b_HEADER, is_encrypted, is_encrypted_file, parse_vaulttext_envelope, PromptVaultSecret
from ansible.utils.path import unfrackpath
from ansible.utils.display import Display

display = Display()

RE_TASKS = re.compile(u'(?:^|%s)+tasks%s?$' % (os.path.sep, os.path.sep))


class DataLoader:
    '''
    The DataLoader class is used to load and parse YAML or JSON content.
    Data read from files will be cached.
    '''

    def __init__(self):
        self._basedir = '.'
        self._FILE_CACHE: dict[str, t.Any] = {}
        self._tempfiles: set[str] = set()
        self._vault = VaultLib()
        self.set_vault_secrets(None)

    def set_vault_secrets(self, vault_secrets: list[tuple[str, PromptVaultSecret]] | None) -> None:
        self._vault.secrets = vault_secrets

    def load(self, data: str, file_name: str = '<string>', show_content: bool = True, json_only: bool = False) -> t.Any:
        return from_yaml(data, file_name, show_content, self._vault.secrets, json_only=json_only)

    def load_from_file(self, file_name: str, cache: bool = True, unsafe: bool = False, json_only: bool = False) -> t.Any:
        file_name = self.path_dwim(file_name)
        display.debug("Loading data from %s" % file_name)

        if cache and file_name in self._FILE_CACHE:
            parsed_data = self._FILE_CACHE[file_name]
        else:
            b_file_data, show_content = self._get_file_contents(file_name)
            file_data = to_text(b_file_data, errors='surrogate_or_strict')
            parsed_data = self.load(data=file_data, file_name=file_name, show_content=show_content, json_only=json_only)
            self._FILE_CACHE[file_name] = parsed_data

        return parsed_data if unsafe else copy.deepcopy(parsed_data)

    def path_exists(self, path: str) -> bool:
        return os.path.exists(to_bytes(self.path_dwim(path), errors='surrogate_or_strict'))

    def is_file(self, path: str) -> bool:
        path = self.path_dwim(path)
        return os.path.isfile(to_bytes(path, errors='surrogate_or_strict')) or path == os.devnull

    def is_directory(self, path: str) -> bool:
        return os.path.isdir(to_bytes(self.path_dwim(path), errors='surrogate_or_strict'))

    def list_directory(self, path: str) -> list[str]:
        return os.listdir(self.path_dwim(path))

    def is_executable(self, path: str) -> bool:
        return is_executable(self.path_dwim(path))

    def _decrypt_if_vault_data(self, b_vault_data: bytes, b_file_name: bytes | None = None) -> tuple[bytes, bool]:
        if not is_encrypted(b_vault_data):
            return b_vault_data, True
        return self._vault.decrypt(b_vault_data, filename=b_file_name), False

    def _get_file_contents(self, file_name: str) -> tuple[bytes, bool]:
        if not file_name or not isinstance(file_name, (binary_type, text_type)):
            raise AnsibleParserError("Invalid filename: '%s'" % to_native(file_name))

        b_file_name = to_bytes(self.path_dwim(file_name))
        if not self.path_exists(file_name):
            raise AnsibleFileNotFound("Unable to retrieve file contents", file_name=file_name)

        try:
            with open(b_file_name, 'rb') as f:
                return self._decrypt_if_vault_data(f.read(), b_file_name)
        except (IOError, OSError) as e:
            raise AnsibleParserError("an error occurred while trying to read the file '%s': %s" % (file_name, to_native(e)), orig_exc=e)

    def get_basedir(self) -> str:
        return self._basedir

    def set_basedir(self, basedir: str) -> None:
        if basedir is not None:
            self._basedir = to_text(basedir)

    def path_dwim(self, given: str) -> str:
        given = to_text(unquote(given), errors='surrogate_or_strict')
        if given.startswith(to_text(os.path.sep)) or given.startswith(u'~'):
            path = given
        else:
            path = os.path.join(to_text(self._basedir, errors='surrogate_or_strict'), given)
        return unfrackpath(path, follow=False)

    def _is_role(self, path: str) -> bool:
        b_path = to_bytes(path, errors='surrogate_or_strict')
        b_path_dirname = os.path.dirname(b_path)
        b_upath = to_bytes(unfrackpath(path, follow=False), errors='surrogate_or_strict')

        untasked = [os.path.join(b_path, f) for f in [b'main.yml', b'main.yaml', b'main']]
        tasked = [os.path.join(d, f) for d in [b_upath, b_path_dirname] for f in [b'tasks/main.yml', b'tasks/main.yaml', b'tasks/main', b'meta/main.yml', b'meta/main.yaml', b'meta/main']]

        return bool(RE_TASKS.search(path) and (any(map(os.path.exists, untasked)) or any(map(os.path.exists, tasked))))

    def path_dwim_relative(self, path: str, dirname: str, source: str, is_role: bool = False) -> str:
        source = to_text(source, errors='surrogate_or_strict')
        if source.startswith(to_text(os.path.sep)) or source.startswith(u'~'):
            return unfrackpath(source, follow=False)

        search = [os.path.join(path, dirname, source)]
        basedir = unfrackpath(path, follow=False)
        if not is_role:
            is_role = self._is_role(path)
        if is_role and RE_TASKS.search(path):
            basedir = unfrackpath(os.path.dirname(path), follow=False)

        cur_basedir = self._basedir
        self.set_basedir(basedir)
        search.extend([
            unfrackpath(os.path.join(basedir, dirname, source), follow=False),
            unfrackpath(os.path.join(basedir, 'tasks', source), follow=False) if is_role and not source.endswith(dirname) else None,
            unfrackpath(os.path.join(dirname, source), follow=False),
            unfrackpath(os.path.join(basedir, source), follow=False),
            self.path_dwim(os.path.join(dirname, source)),
            self.path_dwim(source)
        ])
        self.set_basedir(cur_basedir)

        for candidate in filter(None, search):
            if os.path.exists(to_bytes(candidate, errors='surrogate_or_strict')):
                return candidate
        return search[-1]

    def path_dwim_relative_stack(self, paths: list[str], dirname: str, source: str, is_role: bool = False) -> str:
        if not source:
            display.warning('Invalid request to find a file that matches a "null" value')
            raise AnsibleFileNotFound(file_name=source, paths=[])
        
        if source.startswith('~') or source.startswith(os.path.sep):
            test_path = unfrackpath(source, follow=False)
            if os.path.exists(to_bytes(test_path, errors='surrogate_or_strict')):
                return test_path
            raise AnsibleFileNotFound(file_name=source, paths=[test_path])

        b_dirname, b_source = to_bytes(dirname), to_bytes(source)
        search = []
        for path in paths:
            upath = unfrackpath(path, follow=False)
            b_upath = to_bytes(upath, errors='surrogate_or_strict')
            if (is_role or self._is_role(path)) and os.path.dirname(b_upath).endswith(b'/tasks'):
                search.extend([os.path.join(os.path.dirname(os.path.dirname(b_upath)), b_dirname, b_source), os.path.join(b_upath, b_source)])
            else:
                if b_source.split(b'/')[0] != b_dirname:
                    search.append(os.path.join(b_upath, b_dirname, b_source))
                search.append(os.path.join(b_upath, b_source))

        b_basedir = to_bytes(self.get_basedir(), errors='surrogate_or_strict')
        if b_source.split(b'/')[0] != b_dirname:
            search.append(os.path.join(b_basedir, b_dirname, b_source))
        search.append(os.path.join(b_basedir, b_source))

        for b_candidate in search:
            if os.path.exists(b_candidate):
                return to_text(b_candidate)
        raise AnsibleFileNotFound(file_name=source, paths=[to_native(p) for p in search])

    def _create_content_tempfile(self, content: str | bytes) -> str:
        fd, path = tempfile.mkstemp(dir=C.DEFAULT_LOCAL_TMP)
        with os.fdopen(fd, 'wb') as f:
            f.write(to_bytes(content))
        return path

    def get_real_file(self, file_path: str, decrypt: bool = True) -> str:
        if not file_path or not isinstance(file_path, (binary_type, text_type)):
            raise AnsibleParserError("Invalid filename: '%s'" % to_native(file_path))
        if not self.path_exists(file_path) or not self.is_file(file_path):
            raise AnsibleFileNotFound(file_name=file_path)

        real_path = self.path_dwim(file_path)
        if decrypt:
            with open(to_bytes(real_path), 'rb') as f:
                if is_encrypted_file(f, count=len(b_HEADER)):
                    if not self._vault.secrets:
                        raise AnsibleParserError("A vault password or secret must be specified to decrypt %s" % to_native(file_path))
                    data = self._vault.decrypt(f.read(), filename=real_path)
                    real_path = self._create_content_tempfile(data)
                    self._tempfiles.add(real_path)
        return real_path

    def cleanup_tmp_file(self, file_path: str) -> None:
        if file_path in self._tempfiles:
            os.unlink(file_path)
            self._tempfiles.remove(file_path)

    def cleanup_all_tmp_files(self) -> None:
        for f in list(self._tempfiles):
            try:
                self.cleanup_tmp_file(f)
            except Exception as e:
                display.warning("Unable to cleanup temp files: %s" % to_text(e))

    def find_vars_files(self, path: str, name: str, extensions: list[str] | None = None, allow_dir: bool = True) -> list[str]:
        b_path = to_bytes(os.path.join(path, name))
        exts = extensions if extensions is not None else ([''] + C.YAML_FILENAME_EXTENSIONS)
        for ext in exts:
            full_path = b_path + (to_bytes(ext) if '.' in ext else (b'.' + to_bytes(ext) if ext else b''))
            if self.path_exists(to_text(full_path)):
                if self.is_directory(to_text(full_path)):
                    return self._get_dir_vars_files(to_text(full_path), exts) if allow_dir else []
                return [to_text(full_path)]
        return []

    def _get_dir_vars_files(self, path: str, extensions: list[str]) -> list[str]:
        found = []
        for spath in sorted(self.list_directory(path)):
            if not spath.startswith(u'.') and not spath.endswith(u'~'):
                full = os.path.join(path, spath)
                ext = os.path.splitext(spath)[-1]
                if self.is_directory(full) and not ext:
                    found.extend(self._get_dir_vars_files(full, extensions))
                elif self.is_file(full) and (not ext or to_text(ext) in extensions):
                    found.append(full)
        return found