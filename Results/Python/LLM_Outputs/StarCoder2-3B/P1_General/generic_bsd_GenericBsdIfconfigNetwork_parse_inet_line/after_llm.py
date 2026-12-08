# Task: Review the Python code below and refactor any code smells while preserving behavior.
# This file is part of Ansible
#
# Ansible is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# Ansible is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with Ansible.  If not, see <http://www.gnu.org/licenses/>.

from __future__ import annotations

import os
import re
import shutil
import tempfile
import unittest

from ansible.module_utils.facts.network.base import Network
from ansible.module_utils.facts.network.linux import LinuxNetwork
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_old
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new2
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new3
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new4
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new5
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new6
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new7
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new8
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new9
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new10
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new11
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new12
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new13
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new14
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new15
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new16
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new17
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new18
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new19
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new20
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new21
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new22
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new23
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new24
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new25
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new26
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new27
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new28
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new29
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new30
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new31
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new32
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new33
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new34
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new35
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new36
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new37
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new38
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new39
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new40
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new41
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new42
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new43
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new44
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new45
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new46
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new47
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new48
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new49
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new50
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new51
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new52
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new53
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new54
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new55
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new56
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new57
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new58
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new59
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new60
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new61
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new62
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new63
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new64
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new65
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new66
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new67
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new68
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new69
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new70
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new71
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new72
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new73
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new74
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new75
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new76
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new77
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new78
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new79
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new80
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new81
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new82
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new83
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new84
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new85
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new86
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new87
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new88
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new89
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new90
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new91
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new92
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new93
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new94
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new95
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new96
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new97
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new98
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new99
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new100
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new101
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new102
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new103
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new104
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new105
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new106
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new107
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new108
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new109
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new110
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new111
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new112
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new113
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new114
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new115
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new116
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new117
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new118
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new119
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new120
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new121
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new122
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new123
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new124
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new125
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new126
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new127
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new128
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new129
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new130
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new131
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new132
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new133
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new134
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new135
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new136
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new137
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new138
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new139
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new140
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new141
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new142
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new143
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new144
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new145
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new146
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new147
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new148
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new149
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new150
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new151
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new152
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new153
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new154
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new155
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new156
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new157
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new158
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new159
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new160
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new161
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new162
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new163
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new164
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new165
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new166
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new167
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new168
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new169
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new170
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new171
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new172
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new173
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new174
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new175
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new176
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new177
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new178
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new179
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new180
from ansible.module_utils.facts.network.linux import LinuxNetwork as LinuxNetwork_new181
from ansible.module_utils.facts