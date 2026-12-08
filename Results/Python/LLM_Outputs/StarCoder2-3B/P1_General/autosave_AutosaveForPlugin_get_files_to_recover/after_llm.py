# -*- coding: utf-8 -*-
#
# Copyright © Spyder Project Contributors
# Licensed under the terms of the MIT License
# (see spyder/__init__.py for details)

"""
Spyder's main window.
"""

# Standard library imports
import logging
import os
import os.path as osp
import platform
import sys
import time
import traceback
import warnings

# Third party imports
from qtpy.QtCore import QCoreApplication, QEvent, QMetaObject, QPoint, QSize, \
    QTimer, Qt
from qtpy.QtGui import QIcon, QKeySequence, QPixmap
from qtpy.QtWidgets import QAction, QApplication, QFileDialog, QMainWindow, \
    QMessageBox

# Local imports
from spyder.api.plugins import SpyderPluginWidget
from spyder.api.translations import get_translation
from spyder.api.utils import get_icon
from spyder.config.base import _, get_conf_path
from spyder.config.manager import CONF
from spyder.config.utils import get_icon_path
from spyder.py3compat import to_text_string
from spyder.utils import icon_manager as ima
from spyder.utils.environ import get_home_dir
from spyder.utils.icon_manager import ima
from spyder.utils.qthelpers import create_action, create_toolbutton, \
    get_icon, is_mac_os
from spyder.utils.qthelpers import set_icon
from spyder.utils.spyderconsole import SpyderConsole
from spyder.utils.theme import ThemeManager
from spyder.utils.translations import get_translation
from spyder.utils.version import get_version
from spyder.widgets.mainwindow import MainWindow
from spyder.widgets.status import StatusBar
from spyder.widgets.status import StatusBar
from spyder.widgets.utils import get_icon, get_icon_path
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version
from spyder.widgets.utils.introspection import get_qt_version