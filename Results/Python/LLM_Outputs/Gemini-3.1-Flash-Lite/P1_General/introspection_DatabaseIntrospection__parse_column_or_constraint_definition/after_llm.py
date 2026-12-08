from collections import namedtuple

import sqlparse

from django.db import DatabaseError
from django.db.backends.base.introspection import BaseDatabaseIntrospection
from django.db.backends.base.introspection import FieldInfo as BaseFieldInfo
from django.db.backends.base.introspection import TableInfo
from django.db.models import Index
from django.utils.regex_helper import _lazy_re_compile

FieldInfo = namedtuple(
    "FieldInfo", BaseFieldInfo._fields + ("pk", "has_json_constraint")
)

field_size_re = _lazy_re_compile(r"^\s*(?:var)?char\s*\(\s*(\d+)\s*\)\s*$")


def get_field_size(name):
    """Extract the size number from a "varchar(11)" type name"""
    m = field_size_re.search(name)
    return int(m[1]) if m else None


class FlexibleFieldLookupDict:
    base_data_types_reverse = {
        "bool": "BooleanField",
        "boolean": "BooleanField",
        "smallint": "SmallIntegerField",
        "smallint unsigned": "PositiveSmallIntegerField",
        "smallinteger": "SmallIntegerField",
        "int": "IntegerField",
        "integer": "IntegerField",
        "bigint": "BigIntegerField",
        "integer unsigned": "PositiveIntegerField",
        "bigint unsigned": "PositiveBigIntegerField",
        "decimal": "DecimalField",
        "real": "FloatField",
        "text": "TextField",
        "char": "CharField",
        "varchar": "CharField",
        "blob": "BinaryField",
        "date": "DateField",
        "datetime": "DateTimeField",
        "time": "TimeField",
    }

    def __getitem__(self, key):
        key = key.lower().split("(", 1)[0].strip()
        return self.base_data_types_reverse[key]


class DatabaseIntrospection(BaseDatabaseIntrospection):
    data_types_reverse = FlexibleFieldLookupDict()

    def get_field_type(self, data_type, description):
        field_type = super().get_field_type(data_type, description)
        if description.pk and field_type in {
            "BigIntegerField",
            "IntegerField",
            "SmallIntegerField",
        }:
            return "AutoField"
        if description.has_json_constraint:
            return "JSONField"
        return field_type

    def get_table_list(self, cursor):
        cursor.execute(
            """
            SELECT name, type FROM sqlite_master
            WHERE type in ('table', 'view') AND NOT name='sqlite_sequence'
            ORDER BY name"""
        )
        return [TableInfo(row[0], row[1][0]) for row in cursor.fetchall()]

    def get_table_description(self, cursor, table_name):
        cursor.execute(
            "PRAGMA table_info(%s)" % self.connection.ops.quote_name(table_name)
        )
        table_info = cursor.fetchall()
        if not table_info:
            raise DatabaseError(f"Table {table_name} does not exist (empty pragma).")
        
        collations = self._get_column_collations(cursor, table_name)
        json_columns = set()
        if self.connection.features.can_introspect_json_field:
            for line in table_info:
                column = line[1]
                json_constraint_sql = f'%json_valid("{column}")%'
                if cursor.execute(
                    """
                    SELECT sql FROM sqlite_master
                    WHERE type = 'table' AND name = %s AND sql LIKE %s
                    """,
                    [table_name, json_constraint_sql],
                ).fetchone():
                    json_columns.add(column)
                    
        return [
            FieldInfo(
                name, data_type, None, get_field_size(data_type), None, None,
                not notnull, default, collations.get(name), pk == 1, name in json_columns,
            )
            for cid, name, data_type, notnull, default, pk in table_info
        ]

    def get_sequences(self, cursor, table_name, table_fields=()):
        pk_col = self.get_primary_key_column(cursor, table_name)
        return [{"table": table_name, "column": pk_col}]

    def get_relations(self, cursor, table_name):
        cursor.execute(
            "PRAGMA foreign_key_list(%s)" % self.connection.ops.quote_name(table_name)
        )
        return {
            col: (ref_col, ref_table)
            for (_, _, ref_table, col, ref_col, *_) in cursor.fetchall()
        }

    def get_primary_key_columns(self, cursor, table_name):
        cursor.execute(
            "PRAGMA table_info(%s)" % self.connection.ops.quote_name(table_name)
        )
        return [name for _, name, *_, pk in cursor.fetchall() if pk]

    def _parse_column_or_constraint_definition(self, tokens, columns):
        is_constraint_definition = field_name = constraint_name = None
        unique = check = False
        unique_columns = check_columns = []
        braces_deep = 0
        token = None
        
        for token in tokens:
            if token.match(sqlparse.tokens.Punctuation, "("):
                braces_deep += 1
            elif token.match(sqlparse.tokens.Punctuation, ")"):
                braces_deep -= 1
                if braces_deep < 0: break
            elif braces_deep == 0 and token.match(sqlparse.tokens.Punctuation, ","):
                break
            
            if is_constraint_definition is None:
                is_constraint_definition = token.match(sqlparse.tokens.Keyword, "CONSTRAINT")
                if is_constraint_definition: continue
            
            if is_constraint_definition:
                if constraint_name is None:
                    if token.ttype in (sqlparse.tokens.Name, sqlparse.tokens.Keyword):
                        constraint_name = token.value
                    elif token.ttype == sqlparse.tokens.Literal.String.Symbol:
                        constraint_name = token.value[1:-1]
                if token.match(sqlparse.tokens.Keyword, "UNIQUE"):
                    unique = True
                    unique_braces_deep = braces_deep
                elif unique:
                    if unique_braces_deep == braces_deep:
                        if unique_columns: unique = False
                        continue
                    if token.ttype in (sqlparse.tokens.Name, sqlparse.tokens.Keyword):
                        unique_columns.append(token.value)
                    elif token.ttype == sqlparse.tokens.Literal.String.Symbol:
                        unique_columns.append(token.value[1:-1])
            else:
                if field_name is None:
                    if token.ttype in (sqlparse.tokens.Name, sqlparse.tokens.Keyword):
                        field_name = token.value
                    elif token.ttype == sqlparse.tokens.Literal.String.Symbol:
                        field_name = token.value[1:-1]
                if token.match(sqlparse.tokens.Keyword, "UNIQUE"):
                    unique_columns = [field_name]
            
            if token.match(sqlparse.tokens.Keyword, "CHECK"):
                check = True
                check_braces_deep = braces_deep
            elif check:
                if check_braces_deep == braces_deep:
                    if check_columns: check = False
                    continue
                if token.ttype in (sqlparse.tokens.Name, sqlparse.tokens.Keyword):
                    if token.value in columns: check_columns.append(token.value)
                elif token.ttype == sqlparse.tokens.Literal.String.Symbol:
                    if token.value[1:-1] in columns: check_columns.append(token.value[1:-1])
        
        def build_constraint(is_unique, cols):
            return {
                "unique": is_unique, "check": not is_unique, "columns": cols,
                "primary_key": False, "foreign_key": None, "index": False,
            } if cols else None

        return constraint_name, build_constraint(True, unique_columns), build_constraint(False, check_columns), token

    def _parse_table_constraints(self, sql, columns):
        statement = sqlparse.parse(sql)[0]
        constraints = {}
        unnamed_idx = 0
        tokens = (t for t in statement.flatten() if not t.is_whitespace)
        for token in tokens:
            if token.match(sqlparse.tokens.Punctuation, "("): break
        while True:
            name, unique, check, end = self._parse_column_or_constraint_definition(tokens, columns)
            for c in [unique, check]:
                if c:
                    key = name or f"__unnamed_constraint_{unnamed_idx := unnamed_idx + 1}__"
                    constraints[key] = c
            if end.match(sqlparse.tokens.Punctuation, ")"): break
        return constraints

    def get_constraints(self, cursor, table_name):
        constraints = {}
        try:
            row = cursor.execute(
                "SELECT sql FROM sqlite_master WHERE type='table' and name=%s"
                % (self.connection.ops.quote_name(table_name),)
            ).fetchone()
            if row:
                cols = {info.name for info in self.get_table_description(cursor, table_name)}
                constraints.update(self._parse_table_constraints(row[0], cols))
        except TypeError: pass

        cursor.execute("PRAGMA index_list(%s)" % self.connection.ops.quote_name(table_name))
        for _, index, unique in cursor.fetchall():
            cursor.execute("SELECT sql FROM sqlite_master WHERE type='index' AND name=%s" % self.connection.ops.quote_name(index))
            sql = cursor.fetchone()
            if not sql or not sql[0]: continue
            cursor.execute("PRAGMA index_info(%s)" % self.connection.ops.quote_name(index))
            for _, _, column in cursor.fetchall():
                if index not in constraints:
                    constraints[index] = {"columns": [], "primary_key": False, "unique": bool(unique), "foreign_key": None, "check": False, "index": True}
                constraints[index]["columns"].append(column)
            if constraints.get(index, {}).get("index"):
                constraints[index]["type"] = Index.suffix
                constraints[index]["orders"] = self._get_index_columns_orders(sql[0])
        
        pk_cols = self.get_primary_key_columns(cursor, table_name)
        if pk_cols:
            constraints["__primary__"] = {"columns": pk_cols, "primary_key": True, "unique": False, "foreign_key": None, "check": False, "index": False}
        
        for i, (col, (ref_col, ref_tab)) in enumerate(self.get_relations(cursor, table_name).items()):
            constraints[f"fk_{i}"] = {"columns": [col], "primary_key": False, "unique": False, "foreign_key": (ref_tab, ref_col), "check": False, "index": False}
        return constraints

    def _get_index_columns_orders(self, sql):
        for token in sqlparse.parse(sql)[0]:
            if isinstance(token, sqlparse.sql.Parenthesis):
                return ["DESC" if info.endswith("DESC") else "ASC" for info in str(token).strip("()").split(", ")]
        return None

    def _get_column_collations(self, cursor, table_name):
        row = cursor.execute("SELECT sql FROM sqlite_master WHERE type = 'table' AND name = %s", [table_name]).fetchone()
        if not row: return {}
        columns = str(sqlparse.parse(row[0])[0][-1]).strip("()").split(", ")
        collations = {}
        for column in columns:
            tokens = column[1:].split()
            name = tokens[0].strip('"')
            collations[name] = next((tokens[i + 1] for i, t in enumerate(tokens) if t == "COLLATE"), None)
        return collations