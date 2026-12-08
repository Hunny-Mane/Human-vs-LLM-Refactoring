"""
Cross Site Request Forgery Middleware.

This module provides a middleware that implements protection
against request forgeries from other sites.
"""
import logging
import string
from collections import defaultdict
from urllib.parse import urlparse

from django.conf import settings
from django.core.exceptions import DisallowedHost, ImproperlyConfigured
from django.http import UnreadablePostError
from django.http.request import HttpHeaders
from django.urls import get_callable
from django.utils.cache import patch_vary_headers
from django.utils.crypto import constant_time_compare, get_random_string
from django.utils.deprecation import MiddlewareMixin
from django.utils.functional import cached_property
from django.utils.http import is_same_domain
from django.utils.log import log_response
from django.utils.regex_helper import _lazy_re_compile

logger = logging.getLogger("django.security.csrf")
invalid_token_chars_re = _lazy_re_compile("[^a-zA-Z0-9]")

REASON_BAD_ORIGIN = "Origin checking failed - %s does not match any trusted origins."
REASON_NO_REFERER = "Referer checking failed - no Referer."
REASON_BAD_REFERER = "Referer checking failed - %s does not match any trusted origins."
REASON_NO_CSRF_COOKIE = "CSRF cookie not set."
REASON_CSRF_TOKEN_MISSING = "CSRF token missing."
REASON_MALFORMED_REFERER = "Referer checking failed - Referer is malformed."
REASON_INSECURE_REFERER = "Referer checking failed - Referer is insecure while host is secure."
REASON_INCORRECT_LENGTH = "has incorrect length"
REASON_INVALID_CHARACTERS = "has invalid characters"

CSRF_SECRET_LENGTH = 32
CSRF_TOKEN_LENGTH = 2 * CSRF_SECRET_LENGTH
CSRF_ALLOWED_CHARS = string.ascii_letters + string.digits
CSRF_SESSION_KEY = "_csrftoken"


def _get_failure_view():
    return get_callable(settings.CSRF_FAILURE_VIEW)


def _get_new_csrf_string():
    return get_random_string(CSRF_SECRET_LENGTH, allowed_chars=CSRF_ALLOWED_CHARS)


def _mask_cipher_secret(secret):
    mask = _get_new_csrf_string()
    chars = CSRF_ALLOWED_CHARS
    pairs = zip((chars.index(x) for x in secret), (chars.index(x) for x in mask))
    cipher = "".join(chars[(x + y) % len(chars)] for x, y in pairs)
    return mask + cipher


def _unmask_cipher_token(token):
    mask = token[:CSRF_SECRET_LENGTH]
    token = token[CSRF_SECRET_LENGTH:]
    chars = CSRF_ALLOWED_CHARS
    pairs = zip((chars.index(x) for x in token), (chars.index(x) for x in mask))
    return "".join(chars[x - y] for x, y in pairs)


def _add_new_csrf_cookie(request):
    csrf_secret = _get_new_csrf_string()
    request.META.update({
        "CSRF_COOKIE": (_mask_cipher_secret(csrf_secret) if settings.CSRF_COOKIE_MASKED else csrf_secret),
        "CSRF_COOKIE_NEEDS_UPDATE": True,
    })
    return csrf_secret


def get_token(request):
    if "CSRF_COOKIE" in request.META:
        csrf_secret = request.META["CSRF_COOKIE"]
        request.META["CSRF_COOKIE_NEEDS_UPDATE"] = True
    else:
        csrf_secret = _add_new_csrf_cookie(request)
    return _mask_cipher_secret(csrf_secret)


def rotate_token(request):
    _add_new_csrf_cookie(request)


class InvalidTokenFormat(Exception):
    def __init__(self, reason):
        self.reason = reason


def _check_token_format(token):
    if len(token) not in (CSRF_TOKEN_LENGTH, CSRF_SECRET_LENGTH):
        raise InvalidTokenFormat(REASON_INCORRECT_LENGTH)
    if invalid_token_chars_re.search(token):
        raise InvalidTokenFormat(REASON_INVALID_CHARACTERS)


def _does_token_match(request_csrf_token, csrf_secret):
    if len(request_csrf_token) == CSRF_TOKEN_LENGTH:
        request_csrf_token = _unmask_cipher_token(request_csrf_token)
    return constant_time_compare(request_csrf_token, csrf_secret)


class RejectRequest(Exception):
    def __init__(self, reason):
        self.reason = reason


class CsrfViewMiddleware(MiddlewareMixin):
    @cached_property
    def csrf_trusted_origins_hosts(self):
        return [urlparse(origin).netloc.lstrip("*") for origin in settings.CSRF_TRUSTED_ORIGINS]

    @cached_property
    def allowed_origins_exact(self):
        return {origin for origin in settings.CSRF_TRUSTED_ORIGINS if "*" not in origin}

    @cached_property
    def allowed_origin_subdomains(self):
        allowed_origin_subdomains = defaultdict(list)
        for parsed in (urlparse(origin) for origin in settings.CSRF_TRUSTED_ORIGINS if "*" in origin):
            allowed_origin_subdomains[parsed.scheme].append(parsed.netloc.lstrip("*"))
        return allowed_origin_subdomains

    def _accept(self, request):
        request.csrf_processing_done = True
        return None

    def _reject(self, request, reason):
        response = _get_failure_view()(request, reason=reason)
        log_response("Forbidden (%s): %s", reason, request.path, response=response, request=request, logger=logger)
        return response

    def _get_secret(self, request):
        if settings.CSRF_USE_SESSIONS:
            if not hasattr(request, 'session'):
                raise ImproperlyConfigured("CSRF_USE_SESSIONS is enabled, but request.session is not set.")
            csrf_secret = request.session.get(CSRF_SESSION_KEY)
        else:
            csrf_secret = request.COOKIES.get(settings.CSRF_COOKIE_NAME)
            if csrf_secret:
                _check_token_format(csrf_secret)
        
        if csrf_secret and len(csrf_secret) == CSRF_TOKEN_LENGTH:
            csrf_secret = _unmask_cipher_token(csrf_secret)
        return csrf_secret

    def _set_csrf_cookie(self, request, response):
        if settings.CSRF_USE_SESSIONS:
            if request.session.get(CSRF_SESSION_KEY) != request.META["CSRF_COOKIE"]:
                request.session[CSRF_SESSION_KEY] = request.META["CSRF_COOKIE"]
        else:
            response.set_cookie(
                settings.CSRF_COOKIE_NAME, request.META["CSRF_COOKIE"],
                max_age=settings.CSRF_COOKIE_AGE, domain=settings.CSRF_COOKIE_DOMAIN,
                path=settings.CSRF_COOKIE_PATH, secure=settings.CSRF_COOKIE_SECURE,
                httponly=settings.CSRF_COOKIE_HTTPONLY, samesite=settings.CSRF_COOKIE_SAMESITE,
            )
            patch_vary_headers(response, ("Cookie",))

    def _origin_verified(self, request):
        request_origin = request.META["HTTP_ORIGIN"]
        try:
            good_origin = f"{'https' if request.is_secure() else 'http'}://{request.get_host()}"
            if request_origin == good_origin: return True
        except DisallowedHost: pass
        if request_origin in self.allowed_origins_exact: return True
        try:
            parsed = urlparse(request_origin)
            return any(is_same_domain(parsed.netloc, host) for host in self.allowed_origin_subdomains.get(parsed.scheme, ()))
        except ValueError: return False

    def _check_referer(self, request):
        referer = request.META.get("HTTP_REFERER")
        if not referer: raise RejectRequest(REASON_NO_REFERER)
        try:
            parsed = urlparse(referer)
        except ValueError: raise RejectRequest(REASON_MALFORMED_REFERER)
        if not parsed.scheme or not parsed.netloc: raise RejectRequest(REASON_MALFORMED_REFERER)
        if parsed.scheme != "https": raise RejectRequest(REASON_INSECURE_REFERER)
        if any(is_same_domain(parsed.netloc, host) for host in self.csrf_trusted_origins_hosts): return
        
        good_referer = settings.SESSION_COOKIE_DOMAIN if settings.CSRF_USE_SESSIONS else settings.CSRF_COOKIE_DOMAIN
        if good_referer is None:
            try: good_referer = request.get_host()
            except DisallowedHost: raise RejectRequest(REASON_BAD_REFERER % referer)
        else:
            port = request.get_port()
            if port not in ("443", "80"): good_referer = f"{good_referer}:{port}"
        if not is_same_domain(parsed.netloc, good_referer): raise RejectRequest(REASON_BAD_REFERER % referer)

    def _bad_token_message(self, reason, token_source):
        if token_source != "POST":
            token_source = f"the {HttpHeaders.parse_header_name(token_source)!r} HTTP header"
        return f"CSRF token from {token_source} {reason}."

    def _check_token(self, request):
        try:
            csrf_secret = self._get_secret(request)
        except InvalidTokenFormat as exc:
            raise RejectRequest(f"CSRF cookie {exc.reason}.")
        if csrf_secret is None: raise RejectRequest(REASON_NO_CSRF_COOKIE)

        request_csrf_token = ""
        if request.method == "POST":
            try: request_csrf_token = request.POST.get("csrfmiddlewaretoken", "")
            except UnreadablePostError: pass
        
        token_source = "POST"
        if not request_csrf_token:
            token_source = settings.CSRF_HEADER_NAME
            request_csrf_token = request.META.get(token_source)
            if not request_csrf_token: raise RejectRequest(REASON_CSRF_TOKEN_MISSING)

        try: _check_token_format(request_csrf_token)
        except InvalidTokenFormat as exc: raise RejectRequest(self._bad_token_message(exc.reason, token_source))
        if not _does_token_match(request_csrf_token, csrf_secret):
            raise RejectRequest(self._bad_token_message("incorrect", token_source))

    def process_request(self, request):
        try:
            csrf_secret = self._get_secret(request)
            if csrf_secret: request.META["CSRF_COOKIE"] = csrf_secret
        except InvalidTokenFormat:
            _add_new_csrf_cookie(request)

    def process_view(self, request, callback, callback_args, callback_kwargs):
        if getattr(request, "csrf_processing_done", False) or getattr(callback, "csrf_exempt", False):
            return None
        if request.method in ("GET", "HEAD", "OPTIONS", "TRACE") or getattr(request, "_dont_enforce_csrf_checks", False):
            return self._accept(request)
        if "HTTP_ORIGIN" in request.META:
            if not self._origin_verified(request):
                return self._reject(request, REASON_BAD_ORIGIN % request.META["HTTP_ORIGIN"])
        elif request.is_secure():
            try: self._check_referer(request)
            except RejectRequest as exc: return self._reject(request, exc.reason)
        try: self._check_token(request)
        except RejectRequest as exc: return self._reject(request, exc.reason)
        return self._accept(request)

    def process_response(self, request, response):
        if request.META.get("CSRF_COOKIE_NEEDS_UPDATE"):
            self._set_csrf_cookie(request, response)
            request.META["CSRF_COOKIE_NEEDS_UPDATE"] = False
        return response