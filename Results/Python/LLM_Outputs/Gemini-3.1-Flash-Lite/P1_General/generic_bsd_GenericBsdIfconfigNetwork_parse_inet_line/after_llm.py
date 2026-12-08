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

import re
import socket
import struct

from ansible.module_utils.facts.network.base import Network


class GenericBsdIfconfigNetwork(Network):
    """
    This is a generic BSD subclass of Network using the ifconfig command.
    """
    platform = 'Generic_BSD_Ifconfig'

    def populate(self, collected_facts=None):
        network_facts = {}
        ifconfig_path = self.module.get_bin_path('ifconfig')
        route_path = self.module.get_bin_path('route')

        if not ifconfig_path or not route_path:
            return network_facts

        default_ipv4, default_ipv6 = self.get_default_interfaces(route_path)
        interfaces, ips = self.get_interfaces_info(ifconfig_path)
        interfaces = self.detect_type_media(interfaces)

        self.merge_default_interface(default_ipv4, interfaces, 'ipv4')
        self.merge_default_interface(default_ipv6, interfaces, 'ipv6')
        
        network_facts['interfaces'] = sorted(interfaces.keys())
        network_facts.update(interfaces)
        network_facts.update({
            'default_ipv4': default_ipv4,
            'default_ipv6': default_ipv6,
            'all_ipv4_addresses': ips['all_ipv4_addresses'],
            'all_ipv6_addresses': ips['all_ipv6_addresses'],
        })

        return network_facts

    def detect_type_media(self, interfaces):
        for iface in interfaces.values():
            media = iface.get('media', '')
            if 'ether' in media.lower():
                iface['type'] = 'ether'
        return interfaces

    def get_default_interfaces(self, route_path):
        command = dict(
            v4=[route_path, '-n', 'get', 'default'],
            v6=[route_path, '-n', 'get', '-inet6', 'default']
        )
        interface = dict(v4={}, v6={})

        for v in ('v4', 'v6'):
            if v == 'v6' and not socket.has_ipv6:
                continue
            rc, out, err = self.module.run_command(command[v])
            if not out:
                continue
            for line in out.splitlines():
                parts = line.strip().split(': ', 1)
                if len(parts) < 2:
                    continue
                key, val = parts
                mapping = {'interface': 'interface', 'gateway': 'gateway', 'if address': 'address', 'local addr': 'address'}
                if key in mapping:
                    interface[v][mapping[key]] = val

        return interface['v4'], interface['v6']

    def get_interfaces_info(self, ifconfig_path, ifconfig_options='-a'):
        interfaces = {}
        current_if = {}
        ips = {'all_ipv4_addresses': [], 'all_ipv6_addresses': []}
        
        rc, out, err = self.module.run_command([ifconfig_path, ifconfig_options])
        
        dispatch = {
            'options=': self.parse_options_line,
            'nd6': self.parse_nd6_line,
            'ether': self.parse_ether_line,
            'media:': self.parse_media_line,
            'status:': self.parse_status_line,
            'lladdr': self.parse_lladdr_line,
            'inet': self.parse_inet_line,
            'inet6': self.parse_inet6_line,
            'tunnel': self.parse_tunnel_line,
        }

        for line in out.splitlines():
            line = line.strip()
            if not line or line.startswith('pass'):
                continue
            words = line.split()
            if re.match(r'^\S', line) and len(words) > 3:
                current_if = self.parse_interface_line(words)
                interfaces[current_if['device']] = current_if
            else:
                handler = dispatch.get(words[0], self.parse_unknown_line)
                handler(words, current_if, ips)

        return interfaces, ips

    def parse_interface_line(self, words):
        device = words[0].rstrip(':')
        current_if = {'device': device, 'ipv4': [], 'ipv6': [], 'type': 'unknown', 'macaddress': 'unknown'}
        current_if['flags'] = self.get_options(words[1])
        if 'LOOPBACK' in current_if['flags']:
            current_if['type'] = 'loopback'
        current_if['mtu'] = words[5] if len(words) >= 5 else words[3]
        if len(words) >= 5:
            current_if['metric'] = words[3]
        return current_if

    def parse_options_line(self, words, current_if, ips):
        current_if['options'] = self.get_options(words[0])

    def parse_nd6_line(self, words, current_if, ips):
        current_if['options'] = self.get_options(words[1])

    def parse_ether_line(self, words, current_if, ips):
        current_if.update({'macaddress': words[1], 'type': 'ether'})

    def parse_media_line(self, words, current_if, ips):
        current_if['media'] = words[1]
        if len(words) > 2: current_if['media_select'] = words[2]
        if len(words) > 3: current_if['media_type'] = words[3].lstrip('<')
        if len(words) > 4: current_if['media_options'] = self.get_options(words[4])

    def parse_status_line(self, words, current_if, ips):
        current_if['status'] = words[1]

    def parse_lladdr_line(self, words, current_if, ips):
        current_if['lladdr'] = words[1]

    def parse_inet_line(self, words, current_if, ips):
        if words[1] == 'alias': words.pop(1)
        address = {'address': words[1]}
        if '/' in address['address']:
            ip, cidr = address['address'].split('/')
            address.update({'address': ip, 'netmask': socket.inet_ntoa(struct.pack('!L', (1 << 32) - (1 << 32 >> int(cidr))))})
            if len(words) > 3: address['broadcast'] = words[3]
        else:
            idx = words.index('netmask') + 1 if 'netmask' in words else 3
            mask = words[idx]
            address['netmask'] = socket.inet_ntoa(struct.pack('!L', int(mask, 16))) if mask.startswith('0x') else mask
        
        addr_bin = struct.unpack('!L', socket.inet_aton(address['address']))[0]
        mask_bin = struct.unpack('!L', socket.inet_aton(address['netmask']))[0]
        address['network'] = socket.inet_ntoa(struct.pack('!L', addr_bin & mask_bin))
        address['broadcast'] = words[words.index('broadcast') + 1] if 'broadcast' in words else socket.inet_ntoa(struct.pack('!L', addr_bin | (~mask_bin & 0xffffffff)))
        
        if not address['address'].startswith('127.'): ips['all_ipv4_addresses'].append(address['address'])
        current_if['ipv4'].append(address)

    def parse_inet6_line(self, words, current_if, ips):
        address = {'address': words[1]}
        if '/' in address['address']:
            address['address'], address['prefix'] = address['address'].split('/')
            if len(words) > 5: address['scope'] = words[5]
        else:
            if len(words) >= 4 and words[2] == 'prefixlen': address['prefix'] = words[3]
            if len(words) >= 6 and words[4] == 'scopeid': address['scope'] = words[5]
        if address['address'] not in ['::1', '::1/128', 'fe80::1%lo0']: ips['all_ipv6_addresses'].append(address['address'])
        current_if['ipv6'].append(address)

    def parse_tunnel_line(self, words, current_if, ips):
        current_if['type'] = 'tunnel'

    def parse_unknown_line(self, words, current_if, ips):
        pass

    @staticmethod
    def get_options(option_string):
        match = re.search(r'<(.*)>', option_string)
        return match.group(1).split(',') if match else []

    def merge_default_interface(self, defaults, interfaces, ip_type):
        if 'interface' in defaults and defaults['interface'] in interfaces:
            ifinfo = interfaces[defaults['interface']]
            defaults.update({k: v for k, v in ifinfo.items() if k not in ('ipv4', 'ipv6')})
            ipinfo = [x for x in ifinfo.get(ip_type, []) if x['address'] == defaults.get('address')] or ifinfo.get(ip_type, [])
            if ipinfo:
                defaults.update(ipinfo[0])