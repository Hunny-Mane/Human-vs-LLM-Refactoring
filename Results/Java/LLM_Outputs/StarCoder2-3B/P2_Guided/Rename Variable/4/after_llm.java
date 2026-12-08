st.java
[role="xpack"]
[[ml-datafeed-api]]
=== Datafeed APIs
++++
<titleabbrev>Datafeed APIs</titleabbrev>
++++

The following APIs are used to create, get, update, and delete datafeeds.

include::ml-datafeed-create.asciidoc[]

include::ml-datafeed-get.asciidoc[]

include::ml-datafeed-update.asciidoc[]

include::ml-datafeed-delete.asciidoc[]

include::ml-datafeed-pause.asciidoc[]

include::ml-datafeed-resume.asciidoc[]

include::ml-datafeed-stats.asciidoc[]

include::ml-datafeed-list.asciidoc[]

include::ml-datafeed-clear-cache.asciidoc[]

include::ml-datafeed-clear-cache-tet.asciidoc[]

include::ml-put-trained-model-api-request.asciidoc[]

include::ml-put-trained-model-api-response.asciidoc[]

include::ml-put-trained-model-api-example.asciidoc[]
[role="xpack"]
[[ml-put-trained-model-api]]
=== Put trained model API
++++
<titleabbrev>Put trained model API</titleabbrev>
++++

Adds or replaces a trained model.

[[ml-put-trained-model-api-request]]
==== {api-request-title}

`PUT _ml/trained_models/<model_id>`

[[ml-put-trained-model-api-prereq]]
==== {api-prereq-title}

You must have `manage` or `manage_ml` cluster privileges to use this API.

[[ml-put-trained-model-api-desc]]
==== {api-description-title}

Adds or replaces a trained model.

[[ml-put-trained-model-api-path-params]]
==== {api-path-parms-title}

`model_id`::
(Required, string)
The ID of the trained model.

[[ml-put-trained-model-api-query-params]]
==== {api-query-parms-title}

`description`::
(Optional, string)
The description of the trained model.

`model_memory`::
(Optional, string)
The memory used by the model.

`model_size`::
(Optional, string)
The size of the model.

`model_type`::
(Optional, string)
The type of the model.

`model_version`::
(Optional, string)
The version of the model.

`model_uri`::
(Optional, string)
The URI of the model.

`model_format`::
(Optional, string)
The format of the model.

`model_format_version`::
(Optional, string)
The format version of the model.

`model_language`::
(Optional, string)
The language of the model.

`model_language_version`::
(Optional, string)
The language version of the model.

`model_language_version_date`::
(Optional, string)
The language version date of the model.

`model_language_version_date_utc`::
(Optional, string)
The language version date of the model in UTC.

`model_language_version_date_utc_ms`::
(Optional, string)
The language version date of the model in UTC in milliseconds.

`model_language_version_date_utc_ms_nano`::
(Optional, string)
The language version date of the model in UTC in milliseconds and nanoseconds.

`model_language_version_date_utc_nano`::
(Optional, string)
The language version date of the model in UTC in nanoseconds.

`model_language_version_date_utc_nano_ms`::
(Optional, string)
The language version date of the model in UTC in nanoseconds and milliseconds.

`model_language_version_date_utc_nano_ms_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, milliseconds, and nanoseconds.

`model_language_version_date_utc_nano_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds.

`model_language_version_date_utc_nano_ns_ms`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, milliseconds, and nanoseconds.

`model_language_version_date_utc_nano_ns_ms_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, milliseconds, and nanoseconds.

`model_language_version_date_utc_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds.

`model_language_version_date_utc_ns_ms`::
(Optional, string)
The language version date of the model in UTC in nanoseconds and milliseconds.

`model_language_version_date_utc_ns_ms_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, milliseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano`::
(Optional, string)
The language version date of the model in UTC in nanoseconds and nanoseconds.

`model_language_version_date_utc_ns_nano_ms`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, and milliseconds.

`model_language_version_date_utc_ns_nano_ms_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.

`model_language_version_date_utc_ns_nano_ns_ms_ns_ns_ns_ns_ns_ns_ns`::
(Optional, string)
The language version date of the model in UTC in nanoseconds, nanoseconds, milliseconds, nanoseconds, and nanoseconds.