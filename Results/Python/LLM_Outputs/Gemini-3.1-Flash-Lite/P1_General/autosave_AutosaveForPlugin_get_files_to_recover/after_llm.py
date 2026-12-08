# -*- coding: utf-8 -*-
#
# Copyright © Spyder Project Contributors
# Licensed under the terms of the MIT License
# (see spyder/__init__.py for details)

"""
Autosave components for the Editor plugin and the EditorStack widget

The autosave system regularly checks the contents of all opened files and saves
a copy in the autosave directory if the contents are different from the
autosave file (if it exists) or original file (if there is no autosave file).

The mapping between original files and autosave files is stored in the
variable `name_mapping` and saved in the file `pidNNN.txt` in the autosave
directory, where `NNN` stands for the pid. This filename is chosen so that
multiple instances of Spyder can run simultaneously.

File contents are compared using their hash. The variable `file_hashes`
contains the hash of all files currently open in the editor and all autosave
files.

On startup, the contents of the autosave directory is checked and if autosave
files are found, the user is asked whether to recover them;
see `spyder/plugins/editor/widgets/recover.py`.
"""

# Standard library imports
import ast
import logging
import os
import os.path as osp
import re

# Third party imports
from qtpy.QtCore import QTimer

# Local imports
from spyder.config.base import _, get_conf_path, running_under_pytest
from spyder.plugins.editor.widgets.autosaveerror import AutosaveErrorDialog
from spyder.plugins.editor.widgets.recover import RecoveryDialog
from spyder.utils.programs import is_spyder_process


logger = logging.getLogger(__name__)


class AutosaveForPlugin(object):
    """
    Component of editor plugin implementing autosave functionality.

    Attributes:
        name_mapping (dict): map between names of opened and autosave files.
        file_hashes (dict): map between file names and hash of their contents.
            This is used for both files opened in the editor and their
            corresponding autosave files.
    """

    # Interval (in ms) between two autosaves
    DEFAULT_AUTOSAVE_INTERVAL = 60 * 1000

    def __init__(self, editor):
        """
        Constructor.

        Autosave is disabled after construction and needs to be enabled
        explicitly if required.

        Args:
            editor (Editor): editor plugin.
        """
        self.editor = editor
        self.name_mapping = {}
        self.file_hashes = {}
        self.timer = QTimer(self.editor)
        self.timer.setSingleShot(True)
        self.timer.timeout.connect(self.do_autosave)
        self._enabled = False
        self._interval = self.DEFAULT_AUTOSAVE_INTERVAL

    @property
    def enabled(self):
        """Get or set whether autosave component is enabled."""
        return self._enabled

    @enabled.setter
    def enabled(self, new_enabled):
        if new_enabled == self._enabled:
            return
        self.stop_autosave_timer()
        self._enabled = new_enabled
        self.start_autosave_timer()

    @property
    def interval(self):
        """Interval between two autosaves, in milliseconds."""
        return self._interval

    @interval.setter
    def interval(self, new_interval):
        if new_interval == self._interval:
            return
        self.stop_autosave_timer()
        self._interval = new_interval
        if self.enabled:
            self.do_autosave()

    def start_autosave_timer(self):
        """Start a timer which calls do_autosave() after `self.interval`."""
        if self.enabled:
            self.timer.start(self.interval)

    def stop_autosave_timer(self):
        """Stop the autosave timer."""
        self.timer.stop()

    def do_autosave(self):
        """Instruct current editorstack to autosave files where necessary."""
        logger.debug('Autosave triggered')
        stack = self.editor.get_current_editorstack()
        stack.autosave.autosave_all()
        self.start_autosave_timer()

    def get_files_to_recover(self):
        """Get list of files to recover from pid files in autosave dir."""
        autosave_dir = get_conf_path('autosave')
        if not os.access(autosave_dir, os.R_OK):
            return [], []

        files_to_recover = []
        files_mentioned = []
        pid_files = []
        non_pid_files = []

        for name in os.listdir(autosave_dir):
            full_name = osp.join(autosave_dir, name)
            match = re.match(r'pid([0-9]*)\.txt\Z', name)
            if match:
                pid_files.append(full_name)
                logger.debug('Reading pid file: %s', full_name)
                try:
                    with open(full_name) as pidfile:
                        txt = pidfile.read()
                        txt_as_dict = ast.literal_eval(txt)
                except (SyntaxError, ValueError, IOError, OSError):
                    logger.error('Error parsing pid file %s', full_name)
                    txt_as_dict = {}
                
                files_mentioned.extend(txt_as_dict.values())
                pid = int(match.group(1))
                if not is_spyder_process(pid):
                    files_to_recover.extend(txt_as_dict.items())
            else:
                non_pid_files.append(full_name)

        for filename in set(non_pid_files) - set(files_mentioned):
            files_to_recover.append((None, filename))
            logger.debug('Added unmentioned file: %s', filename)

        return files_to_recover, pid_files

    def try_recover_from_autosave(self):
        """Offer to recover files from autosave."""
        files_to_recover, pidfiles = self.get_files_to_recover()
        parent = self.editor if running_under_pytest() else self.editor.main
        dialog = RecoveryDialog(files_to_recover, parent=parent)
        dialog.exec_if_nonempty()
        self.recover_files_to_open = dialog.files_to_open[:]
        for pidfile in pidfiles:
            try:
                os.remove(pidfile)
            except (IOError, OSError):
                pass

    def register_autosave_for_stack(self, autosave_for_stack):
        """Register an AutosaveForStack object."""
        autosave_for_stack.name_mapping = self.name_mapping
        autosave_for_stack.file_hashes = self.file_hashes


class AutosaveForStack(object):
    """Component of EditorStack implementing autosave functionality."""

    def __init__(self, editorstack):
        self.stack = editorstack
        self.name_mapping = {}
        self.file_hashes = {}

    def create_unique_autosave_filename(self, filename, autosave_dir):
        """Create unique autosave file name for specified file name."""
        basename = osp.basename(filename)
        root, ext = osp.splitext(basename)
        autosave_filename = osp.join(autosave_dir, basename)
        
        counter = 0
        while (autosave_filename in self.name_mapping.values()
               or osp.exists(autosave_filename)):
            counter += 1
            autosave_filename = osp.join(autosave_dir, f'{root}-{counter}{ext}')
        return autosave_filename

    def save_autosave_mapping(self):
        """Writes current autosave mapping to a pidNNN.txt file."""
        autosave_dir = get_conf_path('autosave')
        pidfile_name = osp.join(autosave_dir, f'pid{os.getpid()}.txt')
        if self.name_mapping:
            try:
                with open(pidfile_name, 'w') as pidfile:
                    pidfile.write(ascii(self.name_mapping))
            except (IOError, OSError):
                pass
        else:
            try:
                os.remove(pidfile_name)
            except (IOError, OSError):
                pass

    def remove_autosave_file(self, filename):
        """Remove autosave file for specified file."""
        if filename not in self.name_mapping:
            return
        autosave_filename = self.name_mapping.pop(filename)
        try:
            os.remove(autosave_filename)
        except EnvironmentError as error:
            action = _('Error while removing autosave file {}').format(autosave_filename)
            AutosaveErrorDialog(action, error).exec_if_enabled()

        self.file_hashes.pop(autosave_filename, None)
        self.save_autosave_mapping()
        logger.debug('Removing autosave file %s', autosave_filename)

    def get_autosave_filename(self, filename):
        """Get name of autosave file for specified file name."""
        if filename in self.name_mapping:
            return self.name_mapping[filename]

        autosave_dir = get_conf_path('autosave')
        if not osp.isdir(autosave_dir):
            try:
                os.mkdir(autosave_dir)
            except EnvironmentError as error:
                action = _('Error while creating autosave directory')
                AutosaveErrorDialog(action, error).exec_if_enabled()
        
        autosave_filename = self.create_unique_autosave_filename(filename, autosave_dir)
        self.name_mapping[filename] = autosave_filename
        self.save_autosave_mapping()
        logger.debug('New autosave file name')
        return autosave_filename

    def maybe_autosave(self, index):
        """Autosave a file if necessary."""
        finfo = self.stack.data[index]
        if finfo.newly_created:
            return

        orig_filename = finfo.filename
        orig_hash = self.file_hashes.get(orig_filename)
        new_hash = self.stack.compute_hash(finfo)
        
        if orig_filename in self.name_mapping:
            autosave_filename = self.name_mapping[orig_filename]
            if new_hash != self.file_hashes.get(autosave_filename):
                if new_hash == orig_hash:
                    self.remove_autosave_file(orig_filename)
                else:
                    self.autosave(finfo)
        elif new_hash != orig_hash:
            self.autosave(finfo)

    def autosave(self, finfo):
        """Autosave a file."""
        autosave_filename = self.get_autosave_filename(finfo.filename)
        logger.debug('Autosaving %s to %s', finfo.filename, autosave_filename)
        try:
            self.stack._write_to_file(finfo, autosave_filename)
            self.file_hashes[autosave_filename] = self.stack.compute_hash(finfo)
        except EnvironmentError as error:
            action = _('Error while autosaving {} to {}').format(finfo.filename, autosave_filename)
            AutosaveErrorDialog(action, error).exec_if_enabled()

    def autosave_all(self):
        """Autosave all opened files where necessary."""
        for index in range(self.stack.get_stack_count()):
            self.maybe_autosave(index)

    def file_renamed(self, old_name, new_name):
        """Update autosave files after a file is renamed."""
        old_hash = self.file_hashes.pop(old_name, None)
        self.remove_autosave_file(old_name)
        if old_hash is not None:
            self.file_hashes[new_name] = old_hash
        self.maybe_autosave(self.stack.has_filename(new_name))