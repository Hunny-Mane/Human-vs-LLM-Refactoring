#!/usr/bin/env python
# Copyright: (c) 2017, Ansible Project
# GNU General Public License v3.0+ (see COPYING or https://www.gnu.org/licenses/gpl-3.0.txt)
# PYTHON_ARGCOMPLETE_OK

from __future__ import annotations

from ansible.cli import CLI
import os
import yaml
import shlex
import subprocess
from collections.abc import Mapping

from ansible import context
import ansible.plugins.loader as plugin_loader
from ansible import constants as C
from ansible.cli.arguments import option_helpers as opt_help
from ansible.config.manager import ConfigManager, Setting
from ansible.errors import AnsibleError, AnsibleOptionsError
from ansible.module_utils.common.text.converters import to_native, to_text, to_bytes
from ansible.module_utils.common.json import json_dump
from ansible.module_utils.six import string_types
from ansible.parsing.quoting import is_quoted
from ansible.parsing.yaml.dumper import AnsibleDumper
from ansible.utils.color import stringc
from ansible.utils.display import Display
from ansible.utils.path import unfrackpath

display = Display()


def yaml_dump(data, default_flow_style=False, default_style=None):
    return yaml.dump(data, Dumper=AnsibleDumper, default_flow_style=default_flow_style, default_style=default_style)


def yaml_short(data):
    return yaml_dump(data, default_flow_style=True, default_style="''")


def get_constants():
    ''' helper method to ensure we can template based on existing constants '''
    if not hasattr(get_constants, 'cvars'):
        get_constants.cvars = {k: getattr(C, k) for k in dir(C) if not k.startswith('__')}
    return get_constants.cvars


class ConfigCLI(CLI):
    """ Config command line class """

    name = 'ansible-config'

    def __init__(self, args, callback=None):
        self.config_file = None
        self.config = None
        super(ConfigCLI, self).__init__(args, callback)

    def init_parser(self):
        super(ConfigCLI, self).init_parser(desc="View ansible configuration.")

        common = opt_help.ArgumentParser(add_help=False)
        opt_help.add_verbosity_options(common)
        common.add_argument('-c', '--config', dest='config_file',
                            help="path to configuration file, defaults to first file found in precedence.")
        common.add_argument("-t", "--type", action="store", default='base', dest='type', 
                            choices=['all', 'base'] + list(C.CONFIGURABLE_PLUGINS),
                            help="Filter down to a specific plugin type.")
        common.add_argument('args', help='Specific plugin to target, requires type of plugin to be set', nargs='*')

        subparsers = self.parser.add_subparsers(dest='action')
        subparsers.required = True

        list_parser = subparsers.add_parser('list', help='Print all config options', parents=[common])
        list_parser.set_defaults(func=self.execute_list)
        list_parser.add_argument('--format', '-f', dest='format', action='store', choices=['json', 'yaml'], default='yaml',
                                 help='Output format for list')

        dump_parser = subparsers.add_parser('dump', help='Dump configuration', parents=[common])
        dump_parser.set_defaults(func=self.execute_dump)
        dump_parser.add_argument('--only-changed', '--changed-only', dest='only_changed', action='store_true',
                                 help="Only show configurations that have changed from the default")
        dump_parser.add_argument('--format', '-f', dest='format', action='store', choices=['json', 'yaml', 'display'], default='display',
                                 help='Output format for dump')

        view_parser = subparsers.add_parser('view', help='View configuration file', parents=[common])
        view_parser.set_defaults(func=self.execute_view)

        init_parser = subparsers.add_parser('init', help='Create initial configuration', parents=[common])
        init_parser.set_defaults(func=self.execute_init)
        init_parser.add_argument('--format', '-f', dest='format', action='store', choices=['ini', 'env', 'vars'], default='ini',
                                 help='Output format for init')
        init_parser.add_argument('--disabled', dest='commented', action='store_true', default=False,
                                 help='Prefixes all entries with a comment character to disable them')

    def post_process_args(self, options):
        options = super(ConfigCLI, self).post_process_args(options)
        display.verbosity = options.verbosity
        return options

    def run(self):
        super(ConfigCLI, self).run()

        if context.CLIARGS['config_file']:
            self.config_file = unfrackpath(context.CLIARGS['config_file'], follow=False)
            b_config = to_bytes(self.config_file)
            if os.path.exists(b_config) and os.access(b_config, os.R_OK):
                self.config = ConfigManager(self.config_file)
            else:
                raise AnsibleOptionsError('The provided configuration file is missing or not accessible: %s' % to_native(self.config_file))
        else:
            self.config = C.config
            self.config_file = self.config._config_file

        if self.config_file:
            if not os.path.exists(self.config_file):
                raise AnsibleOptionsError("%s does not exist or is not accessible" % self.config_file)
            if not os.path.isfile(self.config_file):
                raise AnsibleOptionsError("%s is not a valid file" % self.config_file)
            os.environ['ANSIBLE_CONFIG'] = to_native(self.config_file)
        elif context.CLIARGS['action'] == 'view':
            raise AnsibleError('Invalid or no config file was supplied')

        context.CLIARGS['func']()

    def execute_view(self):
        try:
            with open(self.config_file, 'rb') as f:
                self.pager(to_text(f.read(), errors='surrogate_or_strict'))
        except Exception as e:
            raise AnsibleError("Failed to open config file: %s" % to_native(e))

    def _list_plugin_settings(self, ptype, plugins=None):
        entries = {}
        loader = getattr(plugin_loader, '%s_loader' % ptype)
        plugin_cs = [loader.get(p, class_only=True) for p in plugins] if plugins else loader.all(class_only=True)
        
        for plugin in plugin_cs:
            if plugin is None:
                continue
            name = plugin._load_name
            finalname = name
            if name.startswith('_'):
                if os.path.islink(plugin._original_path):
                    continue
                finalname = name.replace('_', '', 1) + ' (DEPRECATED)'
            entries[finalname] = self.config.get_configuration_definitions(ptype, name)
        return entries

    def _list_entries_from_args(self):
        config_entries = {}
        if context.CLIARGS['type'] in ('base', 'all'):
            config_entries = self.config.get_configuration_definitions(ignore_private=True)
        if context.CLIARGS['type'] != 'base':
            config_entries.setdefault('PLUGINS', {})
        if context.CLIARGS['type'] == 'all':
            for ptype in C.CONFIGURABLE_PLUGINS:
                config_entries['PLUGINS'][ptype.upper()] = self._list_plugin_settings(ptype)
        elif context.CLIARGS['type'] != 'base':
            config_entries['PLUGINS'][context.CLIARGS['type']] = self._list_plugin_settings(context.CLIARGS['type'], context.CLIARGS['args'])
        return config_entries

    def execute_list(self):
        config_entries = self._list_entries_from_args()
        fmt = context.CLIARGS['format']
        output = yaml_dump(config_entries) if fmt == 'yaml' else json_dump(config_entries)
        self.pager(to_text(output, errors='surrogate_or_strict'))

    def _get_settings_vars(self, settings, subkey):
        data = []
        prefix = '#' if context.CLIARGS['commented'] else ''
        for setting, opt in settings.items():
            if not opt.get('description'): continue
            default = opt.get('default', '')
            if subkey == 'env':
                stype = opt.get('type', '')
                if stype == 'boolean': default = '1' if default else '0'
                elif default:
                    if stype == 'list' and not isinstance(default, string_types):
                        default = ', '.join(default)
                    if isinstance(default, string_types) and not is_quoted(default):
                        default = shlex.quote(default)
                elif default is None: default = ''
            if subkey in opt and opt[subkey]:
                entry = opt[subkey][-1]['name']
                desc = opt['description'] if isinstance(opt['description'], string_types) else '\n#'.join(opt['description'])
                data.append('# %s(%s): %s' % (opt.get('name', setting), opt.get('type', 'string'), desc))
                if subkey == 'env':
                    if not entry.startswith('_ANSIBLE_'): data.append('%s%s=%s' % (prefix, entry, default))
                elif subkey == 'vars':
                    if not entry.startswith('_ansible_'): data.append(prefix + '%s: %s' % (entry, to_text(yaml_short(default), errors='surrogate_or_strict')))
                data.append('')
        return data

    def _get_settings_ini(self, settings):
        sections = {}
        for o, opt in settings.items():
            if not isinstance(opt, Mapping): continue
            if not opt.get('description'):
                for s, vals in self._get_settings_ini(opt).items():
                    sections.setdefault(s, []).extend(vals)
                continue
            desc = "# (%s) %s" % (opt.get('type', 'string'), opt['description'] if isinstance(opt['description'], string_types) else "\n# ".join(opt['description']))
            if 'ini' in opt and opt['ini']:
                entry = opt['ini'][-1]
                default = opt.get('default', '')
                if opt.get('type', '') == 'list' and not isinstance(default, string_types): default = ', '.join(default)
                elif default is None: default = ''
                key_name = (';%s' if context.CLIARGS['commented'] else '%s') % entry['key']
                sections.setdefault(entry['section'], []).append(desc + '\n%s=%s' % (key_name, default))
        return sections

    def execute_init(self):
        data = []
        config_entries = self._list_entries_from_args()
        plugin_types = config_entries.pop('PLUGINS', None)
        fmt = context.CLIARGS['format']
        if fmt == 'ini':
            sections = self._get_settings_ini(config_entries)
            if plugin_types:
                for ptype in plugin_types:
                    for s, vals in self._get_settings_ini(plugin_types[ptype]).items():
                        sections.setdefault(s, []).extend(vals)
            for section, keys in sections.items():
                data.extend(['[%s]' % section] + [k + '\n' for k in keys] + [''])
        elif fmt in ('env', 'vars'):
            data = self._get_settings_vars(config_entries, fmt)
            if plugin_types:
                for ptype in plugin_types:
                    for plugin in plugin_types[ptype].values():
                        data.extend(self._get_settings_vars(plugin, fmt))
        self.pager(to_text('\n'.join(data), errors='surrogate_or_strict'))

    def _render_settings(self, config):
        entries = []
        for setting in sorted(config):
            changed = (config[setting].origin not in ('default', 'REQUIRED'))
            if context.CLIARGS['format'] == 'display':
                if isinstance(config[setting], Setting):
                    color = 'green' if config[setting].origin == 'default' else ('red' if config[setting].origin == 'REQUIRED' else 'yellow')
                    msg = "%s(%s) = %s" % (setting, config[setting].origin, config[setting].value)
                else:
                    color, msg = 'green', "%s(%s) = %s" % (setting, 'default', config[setting].get('default'))
                entry = stringc(msg, color)
            else:
                entry = {key: getattr(config[setting], key) for key in config[setting]._fields}
            if not context.CLIARGS['only_changed'] or changed:
                entries.append(entry)
        return entries

    def _get_global_configs(self):
        config = {s: Setting(s, *C.config.get_config_value_and_origin(s, cfile=self.config_file, variables=get_constants()), None) 
                  for s in self.config.get_configuration_definitions(ignore_private=True)}
        return self._render_settings(config)

    def _get_plugin_configs(self, ptype, plugins):
        loader = getattr(plugin_loader, '%s_loader' % ptype)
        output = []
        plugin_cs = [loader.get(p, class_only=True) for p in plugins] if plugins else loader.all(class_only=True)
        for plugin in plugin_cs:
            if plugin is None: continue
            name = plugin._load_name
            if name.startswith('_') and os.path.islink(plugin._original_path): continue
            finalname = name.replace('_', '', 1) + ' (DEPRECATED)' if name.startswith('_') else name
            config_entries = self.config.get_configuration_definitions(ptype, name)
            for setting in config_entries:
                try:
                    v, o = C.config.get_config_value_and_origin(setting, cfile=self.config_file, plugin_type=ptype, plugin_name=name, variables=get_constants())
                except AnsibleError as e:
                    v, o = (None, 'REQUIRED') if to_text(e).startswith('No setting was provided') else (_ for _ in ()).throw(e)
                config_entries[setting] = Setting(setting, v, o or 'REQUIRED', None)
            results = self._render_settings(config_entries)
            if results:
                if context.CLIARGS['format'] == 'display':
                    output.extend(['\n%s:\n%s' % (finalname, '_' * len(finalname))] + results)
                else:
                    output.append({finalname: results})
        return output

    def execute_dump(self):
        if context.CLIARGS['type'] == 'base':
            output = self._get_global_configs()
        elif context.CLIARGS['type'] == 'all':
            output = self._get_global_configs()
            for ptype in C.CONFIGURABLE_PLUGINS:
                plugin_list = self._get_plugin_configs(ptype, context.CLIARGS['args'])
                if context.CLIARGS['format'] == 'display':
                    if not context.CLIARGS['only_changed'] or plugin_list:
                        output.extend(['\n%s:\n%s' % (ptype.upper(), '=' * len(ptype))] + plugin_list)
                else:
                    output.append({'%s_PLUGINS' % ptype.upper() if ptype not in ('modules', 'doc_fragments') else ptype.upper(): plugin_list})
        else:
            output = self._get_plugin_configs(context.CLIARGS['type'], context.CLIARGS['args'])
        
        fmt = context.CLIARGS['format']
        text = '\n'.join(output) if fmt == 'display' else (yaml_dump(output) if fmt == 'yaml' else json_dump(output))
        self.pager(to_text(text, errors='surrogate_or_strict'))


def main(args=None):
    ConfigCLI.cli_executor(args)


if __name__ == '__main__':
    main()