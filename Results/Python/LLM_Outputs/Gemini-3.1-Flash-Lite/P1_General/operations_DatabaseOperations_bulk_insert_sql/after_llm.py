import datetime
import uuid
from functools import lru_cache

from django.conf import settings
from django.db import DatabaseError, NotSupportedError
from django.db.backends.base.operations import BaseDatabaseOperations
from django.db.backends.utils import split_tzname_delta, strip_quotes, truncate_name
from django.db.models import AutoField, Exists, ExpressionWrapper, Lookup
from django.db.models.expressions import RawSQL
from django.db.models.sql.where import WhereNode
from django.utils import timezone
from django.utils.encoding import force_bytes, force_str
from django.utils.functional import cached_property
from django.utils.regex_helper import _lazy_re_compile

from .base import Database
from .utils import BulkInsertMapper, InsertVar, Oracle_datetime


class DatabaseOperations(BaseDatabaseOperations):
    # Oracle uses NUMBER(5), NUMBER(11), and NUMBER(19) for integer fields.
    integer_field_ranges = {
        "SmallIntegerField": (-99999999999, 99999999999),
        "IntegerField": (-99999999999, 99999999999),
        "BigIntegerField": (-9999999999999999999, 9999999999999999999),
        "PositiveBigIntegerField": (0, 9999999999999999999),
        "PositiveSmallIntegerField": (0, 99999999999),
        "PositiveIntegerField": (0, 99999999999),
        "SmallAutoField": (-99999, 99999),
        "AutoField": (-99999999999, 99999999999),
        "BigAutoField": (-9999999999999999999, 9999999999999999999),
    }
    set_operators = {**BaseDatabaseOperations.set_operators, "difference": "MINUS"}

    _sequence_reset_sql = """
DECLARE
    table_value integer;
    seq_value integer;
    seq_name user_tab_identity_cols.sequence_name%%TYPE;
BEGIN
    BEGIN
        SELECT sequence_name INTO seq_name FROM user_tab_identity_cols
        WHERE  table_name = '%(table_name)s' AND
               column_name = '%(column_name)s';
        EXCEPTION WHEN NO_DATA_FOUND THEN
            seq_name := '%(no_autofield_sequence_name)s';
    END;

    SELECT NVL(MAX(%(column)s), 0) INTO table_value FROM %(table)s;
    SELECT NVL(last_number - cache_size, 0) INTO seq_value FROM user_sequences
           WHERE sequence_name = seq_name;
    WHILE table_value > seq_value LOOP
        EXECUTE IMMEDIATE 'SELECT "'||seq_name||'".nextval FROM DUAL'
        INTO seq_value;
    END LOOP;
END;
/"""

    cast_char_field_without_max_length = "NVARCHAR2(2000)"
    cast_data_types = {
        "AutoField": "NUMBER(11)",
        "BigAutoField": "NUMBER(19)",
        "SmallAutoField": "NUMBER(5)",
        "TextField": cast_char_field_without_max_length,
    }

    _extract_format_re = _lazy_re_compile(r"[A-Z_]+")
    _tzname_re = _lazy_re_compile(r"^[\w/:+-]+$")

    def cache_key_culling_sql(self):
        cache_key = self.quote_name("cache_key")
        return (
            f"SELECT {cache_key} "
            f"FROM %s "
            f"ORDER BY {cache_key} OFFSET %%s ROWS FETCH FIRST 1 ROWS ONLY"
        )

    def date_extract_sql(self, lookup_type, sql, params):
        extract_sql = f"TO_CHAR({sql}, %s)"
        if lookup_type in ("week_day", "iso_week_day"):
            extract_sql = f"TO_CHAR({sql} - (1 if lookup_type == 'iso_week_day' else 0), %s)"
            extract_param = "D"
        elif lookup_type == "week":
            extract_param = "IW"
        elif lookup_type == "quarter":
            extract_param = "Q"
        elif lookup_type == "iso_year":
            extract_param = "IYYY"
        else:
            lookup_type = lookup_type.upper()
            if not self._extract_format_re.fullmatch(lookup_type):
                raise ValueError(f"Invalid lookup type: {lookup_type!r}")
            return f"EXTRACT({lookup_type} FROM {sql})", params
        return extract_sql, (*params, extract_param)

    def date_trunc_sql(self, lookup_type, sql, params, tzname=None):
        sql, params = self._convert_sql_to_tz(sql, params, tzname)
        trunc_map = {"year": "YEAR", "month": "MONTH", "quarter": "Q", "week": "IW"}
        if lookup_type in trunc_map:
            return f"TRUNC({sql}, %s)", (*params, trunc_map[lookup_type])
        return f"TRUNC({sql})", params

    def _prepare_tzname_delta(self, tzname):
        tzname, sign, offset = split_tzname_delta(tzname)
        return f"{sign}{offset}" if offset else tzname

    def _convert_sql_to_tz(self, sql, params, tzname):
        if not (settings.USE_TZ and tzname):
            return sql, params
        if not self._tzname_re.match(tzname):
            raise ValueError(f"Invalid time zone name: {tzname}")
        if self.connection.timezone_name != tzname:
            from_tz = self.connection.timezone_name
            to_tz = self._prepare_tzname_delta(tzname)
            return (
                f"CAST((FROM_TZ({sql}, '{from_tz}') AT TIME ZONE '{to_tz}') AS TIMESTAMP)",
                params,
            )
        return sql, params

    def datetime_cast_date_sql(self, sql, params, tzname):
        sql, params = self._convert_sql_to_tz(sql, params, tzname)
        return f"TRUNC({sql})", params

    def datetime_cast_time_sql(self, sql, params, tzname):
        sql, params = self._convert_sql_to_tz(sql, params, tzname)
        convert_sql = f"TO_TIMESTAMP(CONCAT('1900-01-01 ', TO_CHAR({sql}, 'HH24:MI:SS.FF')), 'YYYY-MM-DD HH24:MI:SS.FF')"
        return f"CASE WHEN {sql} IS NOT NULL THEN {convert_sql} ELSE NULL END", (*params, *params)

    def datetime_extract_sql(self, lookup_type, sql, params, tzname):
        return self.date_extract_sql(lookup_type, *self._convert_sql_to_tz(sql, params, tzname))

    def datetime_trunc_sql(self, lookup_type, sql, params, tzname):
        sql, params = self._convert_sql_to_tz(sql, params, tzname)
        trunc_map = {"year": "YEAR", "month": "MONTH", "quarter": "Q", "week": "IW", "hour": "HH24", "minute": "MI"}
        if lookup_type == "day":
            return f"TRUNC({sql})", params
        if lookup_type in trunc_map:
            return f"TRUNC({sql}, %s)", (*params, trunc_map[lookup_type])
        return f"CAST({sql} AS DATE)", params

    def time_trunc_sql(self, lookup_type, sql, params, tzname=None):
        sql, params = self._convert_sql_to_tz(sql, params, tzname)
        trunc_map = {"hour": "HH24", "minute": "MI"}
        if lookup_type == "second":
            return f"CAST({sql} AS DATE)", params
        if lookup_type in trunc_map:
            return f"TRUNC({sql}, %s)", (*params, trunc_map[lookup_type])
        return f"TRUNC({sql})", params

    def get_db_converters(self, expression):
        converters = super().get_db_converters(expression)
        internal_type = expression.output_field.get_internal_type()
        type_map = {
            "JSONField": self.convert_textfield_value,
            "TextField": self.convert_textfield_value,
            "BinaryField": self.convert_binaryfield_value,
            "BooleanField": self.convert_booleanfield_value,
            "DateField": self.convert_datefield_value,
            "TimeField": self.convert_timefield_value,
            "UUIDField": self.convert_uuidfield_value,
        }
        if internal_type in type_map:
            converters.append(type_map[internal_type])
        elif internal_type == "DateTimeField" and settings.USE_TZ:
            converters.append(self.convert_datetimefield_value)
        
        if expression.output_field.empty_strings_allowed:
            converters.append(self.convert_empty_bytes if internal_type == "BinaryField" else self.convert_empty_string)
        return converters

    def convert_textfield_value(self, value, expression, connection):
        return value.read() if isinstance(value, Database.LOB) else value

    def convert_binaryfield_value(self, value, expression, connection):
        return force_bytes(value.read()) if isinstance(value, Database.LOB) else value

    def convert_booleanfield_value(self, value, expression, connection):
        return bool(value) if value in (0, 1) else value

    def convert_datetimefield_value(self, value, expression, connection):
        return timezone.make_aware(value, self.connection.timezone) if value is not None else value

    def convert_datefield_value(self, value, expression, connection):
        return value.date() if isinstance(value, Database.Timestamp) else value

    def convert_timefield_value(self, value, expression, connection):
        return value.time() if isinstance(value, Database.Timestamp) else value

    def convert_uuidfield_value(self, value, expression, connection):
        return uuid.UUID(value) if value is not None else value

    @staticmethod
    def convert_empty_string(value, expression, connection):
        return "" if value is None else value

    @staticmethod
    def convert_empty_bytes(value, expression, connection):
        return b"" if value is None else value

    def deferrable_sql(self):
        return " DEFERRABLE INITIALLY DEFERRED"

    def fetch_returned_insert_columns(self, cursor, returning_params):
        columns = []
        for param in returning_params:
            value = param.get_value()
            if not value:
                raise DatabaseError("The database did not return a new row id.")
            columns.append(value[0])
        return tuple(columns)

    def field_cast_sql(self, db_type, internal_type):
        return "DBMS_LOB.SUBSTR(%s)" if db_type and db_type.endswith("LOB") and internal_type != "JSONField" else "%s"

    def no_limit_value(self):
        return None

    def limit_offset_sql(self, low_mark, high_mark):
        parts = []
        if low_mark: parts.append(f"OFFSET {low_mark} ROWS")
        if high_mark is not None: parts.append(f"FETCH FIRST {high_mark - (low_mark or 0)} ROWS ONLY")
        return " ".join(parts)

    def last_executed_query(self, cursor, sql, params):
        statement = cursor.statement
        if isinstance(params, (tuple, list)):
            for i, param in enumerate(reversed(params), start=1):
                statement = statement.replace(f":arg{len(params)-i}", force_str(param, errors="replace"))
        elif isinstance(params, dict):
            for key in sorted(params, key=len, reverse=True):
                statement = statement.replace(f":{key}", force_str(params[key], errors="replace"))
        return statement

    def last_insert_id(self, cursor, table_name, pk_name):
        sq_name = self._get_sequence_name(cursor, strip_quotes(table_name), pk_name)
        cursor.execute(f'"{sq_name}".currval')
        return cursor.fetchone()[0]

    def lookup_cast(self, lookup_type, internal_type=None):
        if lookup_type in ("iexact", "icontains", "istartswith", "iendswith"):
            return "UPPER(%s)"
        if internal_type == "JSONField" and lookup_type == "exact":
            return "DBMS_LOB.SUBSTR(%s)"
        return "%s"

    def max_in_list_size(self): return 1000
    def max_name_length(self): return 30
    def pk_default_value(self): return "NULL"
    def prep_for_iexact_query(self, x): return x
    def process_clob(self, value): return "" if value is None else value.read()

    def quote_name(self, name):
        if not (name.startswith('"') and name.endswith('"')):
            name = f'"{truncate_name(name, self.max_name_length())}"'
        return name.replace("%", "%%").upper()

    def regex_lookup(self, lookup_type):
        return f"REGEXP_LIKE(%%s, %%s, '{'c' if lookup_type == 'regex' else 'i'}')"

    def return_insert_columns(self, fields):
        if not fields: return "", ()
        field_names = [f"{self.quote_name(f.model._meta.db_table)}.{self.quote_name(f.column)}" for f in fields]
        params = [InsertVar(f) for f in fields]
        return f"RETURNING {', '.join(field_names)} INTO {', '.join(['%s'] * len(params))}", tuple(params)

    def __foreign_key_constraints(self, table_name, recursive):
        with self.connection.cursor() as cursor:
            if recursive:
                cursor.execute("""SELECT user_tables.table_name, rcons.constraint_name FROM user_tables 
                    JOIN user_constraints cons ON (user_tables.table_name = cons.table_name AND cons.constraint_type = ANY('P', 'U'))
                    LEFT JOIN user_constraints rcons ON (user_tables.table_name = rcons.table_name AND rcons.constraint_type = 'R')
                    START WITH user_tables.table_name = UPPER(%s) CONNECT BY NOCYCLE PRIOR cons.constraint_name = rcons.r_constraint_name
                    GROUP BY user_tables.table_name, rcons.constraint_name HAVING user_tables.table_name != UPPER(%s) ORDER BY MAX(level) DESC""", (table_name, table_name))
            else:
                cursor.execute("SELECT cons.table_name, cons.constraint_name FROM user_constraints cons WHERE cons.constraint_type = 'R' AND cons.table_name = UPPER(%s)", (table_name,))
            return cursor.fetchall()

    @cached_property
    def _foreign_key_constraints(self): return lru_cache(maxsize=512)(self.__foreign_key_constraints)

    def sql_flush(self, style, tables, *, reset_sequences=False, allow_cascade=False):
        if not tables: return []
        truncated_tables = {table.upper() for table in tables}
        constraints = set()
        for table in tables:
            for foreign_table, constraint in self._foreign_key_constraints(table, recursive=allow_cascade):
                if allow_cascade: truncated_tables.add(foreign_table)
                if constraint: constraints.add((foreign_table, constraint))
        
        sql = [f"{style.SQL_KEYWORD('ALTER')} {style.SQL_KEYWORD('TABLE')} {style.SQL_FIELD(self.quote_name(t))} {style.SQL_KEYWORD('DISABLE')} {style.SQL_KEYWORD('CONSTRAINT')} {style.SQL_FIELD(self.quote_name(c))} {style.SQL_KEYWORD('KEEP')} {style.SQL_KEYWORD('INDEX')};" for t, c in constraints]
        sql += [f"{style.SQL_KEYWORD('TRUNCATE')} {style.SQL_KEYWORD('TABLE')} {style.SQL_FIELD(self.quote_name(t))};" for t in truncated_tables]
        sql += [f"{style.SQL_KEYWORD('ALTER')} {style.SQL_KEYWORD('TABLE')} {style.SQL_FIELD(self.quote_name(t))} {style.SQL_KEYWORD('ENABLE')} {style.SQL_KEYWORD('CONSTRAINT')} {style.SQL_FIELD(self.quote_name(c))};" for t, c in constraints]
        
        if reset_sequences:
            sequences = [s for s in self.connection.introspection.sequence_list() if s["table"].upper() in truncated_tables]
            sql.extend(self.sequence_reset_by_name_sql(style, sequences))
        return sql

    def sequence_reset_by_name_sql(self, style, sequences):
        sql = []
        for s in sequences:
            table = self.quote_name(s["table"])
            column = self.quote_name(s["column"] or "id")
            sql.append(self._sequence_reset_sql % {"no_autofield_sequence_name": self._get_no_autofield_sequence_name(s["table"]), "table": table, "column": column, "table_name": strip_quotes(table), "column_name": strip_quotes(column)})
        return sql

    def sequence_reset_sql(self, style, model_list):
        output = []
        for model in model_list:
            for f in model._meta.local_fields:
                if isinstance(f, AutoField):
                    table = self.quote_name(model._meta.db_table)
                    column = self.quote_name(f.column)
                    output.append(self._sequence_reset_sql % {"no_autofield_sequence_name": self._get_no_autofield_sequence_name(model._meta.db_table), "table": table, "column": column, "table_name": strip_quotes(table), "column_name": strip_quotes(column)})
                    break
        return output

    def start_transaction_sql(self): return ""
    def tablespace_sql(self, tablespace, inline=False): return f"{'USING INDEX ' if inline else ''}TABLESPACE {self.quote_name(tablespace)}"
    def adapt_datefield_value(self, value): return value

    def adapt_datetimefield_value(self, value):
        if value is None or hasattr(value, "resolve_expression"): return value
        if timezone.is_aware(value):
            if not settings.USE_TZ: raise ValueError("Oracle backend does not support timezone-aware datetimes when USE_TZ is False.")
            value = timezone.make_naive(value, self.connection.timezone)
        return Oracle_datetime.from_datetime(value)

    def adapt_timefield_value(self, value):
        if value is None or hasattr(value, "resolve_expression"): return value
        if isinstance(value, str): return datetime.datetime.strptime(value, "%H:%M:%S")
        if timezone.is_aware(value): raise ValueError("Oracle backend does not support timezone-aware times.")
        return Oracle_datetime(1900, 1, 1, value.hour, value.minute, value.second, value.microsecond)

    def adapt_decimalfield_value(self, value, max_digits=None, decimal_places=None): return value

    def combine_expression(self, connector, sub_expressions):
        lhs, rhs = sub_expressions
        ops = {"%%": "MOD(%s)", "&": "BITAND(%s)", "^": "POWER(%s)"}
        if connector in ops: return ops[connector] % ",".join(sub_expressions)
        if connector == "|": return f"BITAND(-{lhs}-1,{rhs})+{lhs}"
        if connector == "<<": return f"({lhs} * POWER(2, {rhs}))"
        if connector == ">>": return f"FLOOR({lhs} / POWER(2, {rhs}))"
        if connector == "#": raise NotSupportedError("Bitwise XOR is not supported in Oracle.")
        return super().combine_expression(connector, sub_expressions)

    def _get_no_autofield_sequence_name(self, table):
        return f"{truncate_name(strip_quotes(table), self.max_name_length() - 3).upper()}_SQ"

    def _get_sequence_name(self, cursor, table, pk_name):
        cursor.execute("SELECT sequence_name FROM user_tab_identity_cols WHERE table_name = UPPER(%s) AND column_name = UPPER(%s)", [table, pk_name])
        row = cursor.fetchone()
        return row[0] if row else self._get_no_autofield_sequence_name(table)

    def bulk_insert_sql(self, fields, placeholder_rows):
        query = []
        for row in placeholder_rows:
            select = []
            for i, placeholder in enumerate(row):
                if fields[i]:
                    internal_type = getattr(fields[i], "target_field", fields[i]).get_internal_type()
                    placeholder = BulkInsertMapper.types.get(internal_type, "%s") % placeholder
                if not query: placeholder = f"{placeholder} col_{i}"
                select.append(placeholder)
            query.append(f"SELECT {', '.join(select)} FROM DUAL")
        return f"SELECT * FROM ({' UNION ALL '.join(query)})"

    def subtract_temporals(self, internal_type, lhs, rhs):
        if internal_type == "DateField":
            return f"NUMTODSINTERVAL(TO_NUMBER({lhs[0]} - {rhs[0]}), 'DAY')", (*lhs[1], *rhs[1])
        return super().subtract_temporals(internal_type, lhs, rhs)

    def bulk_batch_size(self, fields, objs):
        return self.connection.features.max_query_params // len(fields) if fields else len(objs)

    def conditional_expression_supported_in_where_clause(self, expression):
        if isinstance(expression, (Exists, Lookup, WhereNode)): return True
        if isinstance(expression, ExpressionWrapper) and expression.conditional:
            return self.conditional_expression_supported_in_where_clause(expression.expression)
        return isinstance(expression, RawSQL) and expression.conditional