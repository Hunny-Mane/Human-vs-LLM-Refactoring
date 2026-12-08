import keyword
import re

from django.core.management.base import BaseCommand, CommandError
from django.db import DEFAULT_DB_ALIAS, connections
from django.db.models.constants import LOOKUP_SEP


class Command(BaseCommand):
    help = (
        "Introspects the database tables in the given database and outputs a Django "
        "model module."
    )
    requires_system_checks = []
    stealth_options = ("table_name_filter",)
    db_module = "django.db"

    def add_arguments(self, parser):
        parser.add_argument(
            "table",
            nargs="*",
            type=str,
            help="Selects what tables or views should be introspected.",
        )
        parser.add_argument(
            "--database",
            default=DEFAULT_DB_ALIAS,
            help=(
                'Nominates a database to introspect. Defaults to using the "default" '
                "database."
            ),
        )
        parser.add_argument(
            "--include-partitions",
            action="store_true",
            help="Also output models for partition tables.",
        )
        parser.add_argument(
            "--include-views",
            action="store_true",
            help="Also output models for database views.",
        )

    def handle(self, **options):
        try:
            for line in self.handle_inspection(options):
                self.stdout.write(line)
        except NotImplementedError:
            raise CommandError(
                "Database inspection isn't supported for the currently selected "
                "database backend."
            )

    def handle_inspection(self, options):
        connection = connections[options["database"]]
        table_name_filter = options.get("table_name_filter")

        def table2model(table_name):
            return re.sub(r"[^a-zA-Z0-9]", "", table_name.title())

        with connection.cursor() as cursor:
            yield "# This is an auto-generated Django model module."
            yield "# You'll have to do the following manually to clean this up:"
            yield "#   * Rearrange models' order"
            yield "#   * Make sure each model has one field with primary_key=True"
            yield (
                "#   * Make sure each ForeignKey and OneToOneField has `on_delete` set "
                "to the desired behavior"
            )
            yield (
                "#   * Remove `managed = False` lines if you wish to allow "
                "Django to create, modify, and delete the table"
            )
            yield (
                "# Feel free to rename the models, but don't rename db_table values or "
                "field names."
            )
            yield f"from {self.db_module} import models"
            
            known_models = []
            table_info = connection.introspection.get_table_list(cursor)
            types = {"t"}
            if options["include_partitions"]:
                types.add("p")
            if options["include_views"]:
                types.add("v")

            tables_to_inspect = options["table"] or sorted(
                info.name for info in table_info if info.type in types
            )

            for table_name in tables_to_inspect:
                if table_name_filter and callable(table_name_filter) and not table_name_filter(table_name):
                    continue
                try:
                    relations = connection.introspection.get_relations(cursor, table_name)
                except NotImplementedError:
                    relations = {}
                try:
                    constraints = connection.introspection.get_constraints(cursor, table_name)
                except NotImplementedError:
                    constraints = {}
                
                try:
                    primary_key_columns = connection.introspection.get_primary_key_columns(cursor, table_name)
                    primary_key_column = primary_key_columns[0] if primary_key_columns else None
                    unique_columns = [
                        c["columns"][0] for c in constraints.values()
                        if c["unique"] and len(c["columns"]) == 1
                    ]
                    table_description = connection.introspection.get_table_description(cursor, table_name)
                except Exception as e:
                    yield f"# Unable to inspect table '{table_name}': {e}"
                    continue

                model_name = table2model(table_name)
                yield f"\n\nclass {model_name}(models.Model):"
                known_models.append(model_name)
                
                used_column_names = []
                column_to_field_name = {}
                used_relations = set()
                
                for row in table_description:
                    comment_notes = []
                    extra_params = {}
                    column_name = row.name
                    is_relation = column_name in relations

                    att_name, params, notes = self.normalize_col_name(column_name, used_column_names, is_relation)
                    extra_params.update(params)
                    comment_notes.extend(notes)
                    used_column_names.append(att_name)
                    column_to_field_name[column_name] = att_name

                    if column_name == primary_key_column:
                        extra_params["primary_key"] = True
                        if len(primary_key_columns) > 1:
                            comment_notes.append("The composite primary key found, not supported. First column selected.")
                    elif column_name in unique_columns:
                        extra_params["unique"] = True

                    if is_relation:
                        ref_db_column, ref_db_table = relations[column_name]
                        if extra_params.pop("unique", False) or extra_params.get("primary_key"):
                            rel_type = "OneToOneField"
                        else:
                            rel_type = "ForeignKey"
                            ref_pk_column = connection.introspection.get_primary_key_column(cursor, ref_db_table)
                            if ref_pk_column and ref_pk_column != ref_db_column:
                                extra_params["to_field"] = ref_db_column
                        
                        rel_to = "self" if ref_db_table == table_name else table2model(ref_db_table)
                        field_type = f"{rel_type}({rel_to if rel_to in known_models else f"'{rel_to}'"}"
                        
                        if rel_to in used_relations:
                            extra_params["related_name"] = f"{model_name.lower()}_{att_name}_set"
                        used_relations.add(rel_to)
                    else:
                        field_type, field_params, field_notes = self.get_field_type(connection, table_name, row)
                        extra_params.update(field_params)
                        comment_notes.extend(field_notes)
                        field_type += "("

                    if att_name == "id" and extra_params == {"primary_key": True}:
                        if field_type == "AutoField(" or field_type == f"{connection.features.introspected_field_types['AutoField']}(":
                            continue

                    if row.null_ok:
                        extra_params.update({"blank": True, "null": True})

                    field_desc = f"{att_name} = {'models.' if '.' not in field_type else ''}{field_type}"
                    if field_type.startswith(("ForeignKey(", "OneToOneField(")):
                        field_desc += ", models.DO_NOTHING"

                    if extra_params:
                        sep = "" if field_desc.endswith("(") else ", "
                        field_desc += sep + ", ".join(f"{k}={v!r}" for k, v in extra_params.items())
                    
                    field_desc += ")"
                    if comment_notes:
                        field_desc += "  # " + " ".join(comment_notes)
                    yield f"    {field_desc}"

                is_view = any(info.name == table_name and info.type == "v" for info in table_info)
                is_partition = any(info.name == table_name and info.type == "p" for info in table_info)
                yield from self.get_meta(table_name, constraints, column_to_field_name, is_view, is_partition)

    def normalize_col_name(self, col_name, used_column_names, is_relation):
        field_params = {}
        field_notes = []
        new_name = col_name.lower()
        if new_name != col_name:
            field_notes.append("Field name made lowercase.")
        if is_relation:
            if new_name.endswith("_id"):
                new_name = new_name[:-3]
            else:
                field_params["db_column"] = col_name
        new_name, num_repl = re.subn(r"\W", "_", new_name)
        if num_repl > 0:
            field_notes.append("Field renamed to remove unsuitable characters.")
        new_name = new_name.replace(LOOKUP_SEP, "_")
        if LOOKUP_SEP in col_name:
            field_notes.append("Field renamed because it contained more than one '_' in a row.")
        if new_name.startswith("_"):
            new_name = f"field{new_name}"
            field_notes.append("Field renamed because it started with '_'.")
        if new_name.endswith("_"):
            new_name = f"{new_name}field"
            field_notes.append("Field renamed because it ended with '_'.")
        if keyword.iskeyword(new_name):
            new_name += "_field"
            field_notes.append("Field renamed because it was a Python reserved word.")
        if new_name[0].isdigit():
            new_name = f"number_{new_name}"
            field_notes.append("Field renamed because it wasn't a valid Python identifier.")
        if new_name in used_column_names:
            num = 0
            while f"{new_name}_{num}" in used_column_names:
                num += 1
            new_name = f"{new_name}_{num}"
            field_notes.append("Field renamed because of name conflict.")
        if col_name != new_name and field_notes:
            field_params["db_column"] = col_name
        return new_name, field_params, field_notes

    def get_field_type(self, connection, table_name, row):
        field_params = {}
        field_notes = []
        try:
            field_type = connection.introspection.get_field_type(row.type_code, row)
        except KeyError:
            field_type = "TextField"
            field_notes.append("This field type is a guess.")
        if field_type == "CharField" and row.internal_size:
            field_params["max_length"] = int(row.internal_size)
        if field_type in {"CharField", "TextField"} and row.collation:
            field_params["db_collation"] = row.collation
        if field_type == "DecimalField":
            if row.precision is None or row.scale is None:
                field_notes.append("max_digits and decimal_places have been guessed.")
                field_params["max_digits"] = row.precision if row.precision is not None else 10
                field_params["decimal_places"] = row.scale if row.scale is not None else 5
            else:
                field_params["max_digits"] = row.precision
                field_params["decimal_places"] = row.scale
        return field_type, field_params, field_notes

    def get_meta(self, table_name, constraints, column_to_field_name, is_view, is_partition):
        unique_together = []
        has_unsupported_constraint = False
        for params in constraints.values():
            if params["unique"]:
                cols = [x for x in params["columns"] if x is not None]
                if None in params["columns"]:
                    has_unsupported_constraint = True
                cols = [column_to_field_name[c] for c in cols if c in column_to_field_name]
                if len(cols) > 1:
                    unique_together.append(str(tuple(cols)))
        
        managed_comment = "  # Created from a view." if is_view else ("  # Created from a partition." if is_partition else "")
        meta = [""]
        if has_unsupported_constraint:
            meta.append("    # A unique constraint could not be introspected.")
        meta += [
            "    class Meta:",
            f"        managed = False{managed_comment}",
            f"        db_table = {table_name!r}",
        ]
        if unique_together:
            meta.append(f"        unique_together = ({', '.join(unique_together)},)")
        return meta