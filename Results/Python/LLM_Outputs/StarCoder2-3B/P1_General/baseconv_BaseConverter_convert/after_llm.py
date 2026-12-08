import os

from django.core.files.base import ContentFile
from django.core.files.storage import default_storage

# Create a file-like object with a name.
file = ContentFile("some content")

# Save the file.
default_storage.save("my_file.txt", file)

# Retrieve the file.
file = default_storage.open("my_file.txt")

# Delete the file.
default_storage.delete("my_file.txt")