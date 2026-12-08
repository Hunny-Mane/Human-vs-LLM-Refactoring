e_name,
            )
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        else:
            self.stdout.write(
                self.style.ERROR(
                    "Could not create %s" % self.get_model_string(model)
                )
            )
from django.core.management.base import BaseCommand
from django.db import models
from django.utils.text import capfirst


class Command(BaseCommand):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self, parser):
        parser.add_argument("app_label")
        parser.add_argument("model_name")

    def handle(self, *args, **options):
        app_label = options["app_label"]
        model_name = options["model_name"]

        try:
            app_config = self.get_app_config(app_label)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "App with label %s not found." % app_label
                )
            )
            return

        try:
            model = app_config.get_model(model_name)
        except LookupError:
            self.stderr.write(
                self.style.ERROR(
                    "Model with name %s not found in app %s."
                    % (model_name, app_label)
                )
            )
            return

        try:
            model.objects.using(self.database).create()
        except Exception as e:
            self.stderr.write(
                self.style.ERROR(
                    "Error creating %s: %s" % (self.get_model_string(model), e)
                )
            )
            return

        try:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )
        except UnicodeEncodeError:
            self.stdout.write(
                self.style.SUCCESS(
                    "Successfully created %s" % self.get_model_string(model)
                )
            )

    def get_model_string(self, model):
        return "%s.%s" % (model._meta.app_label, model._meta.object_name)

    def get_app_config(self, app_label):
        try:
            return self.get_app_config_from_string(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_string(self, app_label):
        try:
            return self.get_app_config_from_model(app_label)
        except LookupError:
            raise LookupError(
                "App with label %s not found." % app_label
            )

    def get_app_config_from_model(self, model):
        return model._meta.app_config


class CreateModelCommand(Command):
    help = "Create a model."

    def add_arguments(self,