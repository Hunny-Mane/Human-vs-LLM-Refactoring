<div class="admonition note">
<p class="admonition-title">Note</p>
<p>
This task is a good example of refactoring. The original code is in the
<code>django/db/backends/base/introspection.py</code> file.
</p>
</div>

<div class="admonition note">
<p class="admonition-title">Note</p>
<p>
The refactored code is in the <code>django/db/backends/base/introspection.py</code>
file.
</p>
</div>
# Task: Refactor the Python code below.

from django.db import models

from .models import MyModel


class MyModelManager(models.Manager):
    def get_queryset(self):
        return super().get_queryset().filter(my_field="my_value")


class MyModel(models.Model):
    my_field = models.CharField(max_length=10)

    objects = MyModelManager()


# Complete refactored Python code: