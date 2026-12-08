import json
import os
import re

from django.apps import apps
from django.conf import settings
from django.http import HttpResponse, HttpResponseRedirect, JsonResponse
from django.template import Context, Engine
from django.urls import translate_url
from django.utils.formats import get_format
from django.utils.http import url_has_allowed_host_and_scheme
from django.utils.translation import check_for_language, get_language
from django.utils.translation.trans_real import DjangoTranslation
from django.views.generic import View

LANGUAGE_QUERY_PARAMETER = "language"


def set_language(request):
    """
    Redirect to a given URL while setting the chosen language in the session
    (if enabled) and in a cookie.
    """
    next_url = request.POST.get("next", request.GET.get("next"))
    
    def is_safe(url):
        return url_has_allowed_host_and_scheme(
            url=url,
            allowed_hosts={request.get_host()},
            require_https=request.is_secure(),
        )

    if (next_url or request.accepts("text/html")) and not is_safe(next_url):
        next_url = request.META.get("HTTP_REFERER")
        if not is_safe(next_url):
            next_url = "/"

    response = HttpResponseRedirect(next_url) if next_url else HttpResponse(status=204)
    
    if request.method == "POST":
        lang_code = request.POST.get(LANGUAGE_QUERY_PARAMETER)
        if lang_code and check_for_language(lang_code):
            if next_url:
                next_trans = translate_url(next_url, lang_code)
                if next_trans != next_url:
                    response = HttpResponseRedirect(next_trans)
            response.set_cookie(
                settings.LANGUAGE_COOKIE_NAME,
                lang_code,
                max_age=settings.LANGUAGE_COOKIE_AGE,
                path=settings.LANGUAGE_COOKIE_PATH,
                domain=settings.LANGUAGE_COOKIE_DOMAIN,
                secure=settings.LANGUAGE_COOKIE_SECURE,
                httponly=settings.LANGUAGE_COOKIE_HTTPONLY,
                samesite=settings.LANGUAGE_COOKIE_SAMESITE,
            )
    return response


def get_formats():
    """Return all formats strings required for i18n to work."""
    format_settings = (
        "DATE_FORMAT", "DATETIME_FORMAT", "TIME_FORMAT", "YEAR_MONTH_FORMAT",
        "MONTH_DAY_FORMAT", "SHORT_DATE_FORMAT", "SHORT_DATETIME_FORMAT",
        "FIRST_DAY_OF_WEEK", "DECIMAL_SEPARATOR", "THOUSAND_SEPARATOR",
        "NUMBER_GROUPING", "DATE_INPUT_FORMATS", "TIME_INPUT_FORMATS",
        "DATETIME_INPUT_FORMATS",
    )
    return {attr: get_format(attr) for attr in format_settings}


js_catalog_template = r"""
{% autoescape off %}
'use strict';
{
  const globals = this;
  const django = globals.django || (globals.django = {});

  {% if plural %}
  django.pluralidx = function(n) {
    const v = {{ plural }};
    return typeof v === 'boolean' ? (v ? 1 : 0) : v;
  };
  {% else %}
  django.pluralidx = function(count) { return (count == 1) ? 0 : 1; };
  {% endif %}

  django.catalog = django.catalog || {};
  {% if catalog_str %}
  const newcatalog = {{ catalog_str }};
  Object.assign(django.catalog, newcatalog);
  {% endif %}

  if (!django.jsi18n_initialized) {
    django.gettext = function(msgid) {
      const value = django.catalog[msgid];
      return typeof value === 'undefined' ? msgid : (typeof value === 'string' ? value : value[0]);
    };

    django.ngettext = function(singular, plural, count) {
      const value = django.catalog[singular];
      if (typeof value === 'undefined') return (count == 1) ? singular : plural;
      return Array.isArray(value) ? value[django.pluralidx(count)] : value;
    };

    django.gettext_noop = function(msgid) { return msgid; };

    django.pgettext = function(context, msgid) {
      let value = django.gettext(context + '\x04' + msgid);
      return value.includes('\x04') ? msgid : value;
    };

    django.npgettext = function(context, singular, plural, count) {
      let value = django.ngettext(context + '\x04' + singular, context + '\x04' + plural, count);
      return value.includes('\x04') ? django.ngettext(singular, plural, count) : value;
    };

    django.interpolate = function(fmt, obj, named) {
      return named ? fmt.replace(/%\(\w+\)s/g, (m) => obj[m.slice(2,-2)]) : fmt.replace(/%s/g, () => obj.shift());
    };

    django.formats = {{ formats_str }};
    django.get_format = function(format_type) { return django.formats[format_type] ?? format_type; };

    Object.assign(globals, {
        pluralidx: django.pluralidx, gettext: django.gettext, ngettext: django.ngettext,
        gettext_noop: django.gettext_noop, pgettext: django.pgettext, npgettext: django.npgettext,
        interpolate: django.interpolate, get_format: django.get_format
    });

    django.jsi18n_initialized = true;
  }
};
{% endautoescape %}
"""


class JavaScriptCatalog(View):
    domain = "djangojs"
    packages = None

    def get(self, request, *args, **kwargs):
        locale = get_language()
        domain = kwargs.get("domain", self.domain)
        packages = kwargs.get("packages", "")
        packages = packages.split("+") if packages else self.packages
        paths = self.get_paths(packages) if packages else None
        self.translation = DjangoTranslation(locale, domain=domain, localedirs=paths)
        return self.render_to_response(self.get_context_data(**kwargs))

    def get_paths(self, packages):
        allowable = {app.name: app for app in apps.get_app_configs()}
        if not all(p in allowable for p in packages):
            raise ValueError("Invalid package(s) provided to JavaScriptCatalog")
        return [os.path.join(allowable[p].path, "locale") for p in packages]

    @property
    def _plural_string(self):
        catalog = self.translation._catalog
        if "" in catalog:
            for line in catalog[""].split("\n"):
                if line.startswith("Plural-Forms:"):
                    return line.split(":", 1)[1].strip()
        return None

    def get_plural(self):
        plural = self._plural_string
        if plural:
            return next(el.split("=", 1)[1].strip() for el in plural.split(";") if el.strip().startswith("plural="))
        return None

    def get_catalog(self):
        pdict, catalog, translation, seen = {}, {}, self.translation, set()
        while translation:
            for key, value in translation._catalog.items():
                if key == "" or key in seen: continue
                if isinstance(key, str): catalog[key] = value
                elif isinstance(key, tuple): pdict.setdefault(key[0], {})[key[1]] = value
                else: raise TypeError(key)
                seen.add(key)
            translation = translation._fallback
        
        num_plurals = int(re.search(r"nplurals=\s*(\d+)", self._plural_string or "")[1]) if self._plural_string else 2
        for k, v in pdict.items():
            catalog[k] = [v.get(i, "") for i in range(num_plurals)]
        return catalog

    def get_context_data(self, **kwargs):
        return {"catalog": self.get_catalog(), "formats": get_formats(), "plural": self.get_plural()}

    def render_to_response(self, context, **response_kwargs):
        def indent(s): return s.replace("\n", "\n  ")
        context["catalog_str"] = indent(json.dumps(context["catalog"], sort_keys=True, indent=2)) if context["catalog"] else None
        context["formats_str"] = indent(json.dumps(context["formats"], sort_keys=True, indent=2))
        return HttpResponse(Engine().from_string(js_catalog_template).render(Context(context)), 'text/javascript; charset="utf-8"')


class JSONCatalog(JavaScriptCatalog):
    def render_to_response(self, context, **response_kwargs):
        return JsonResponse(context)