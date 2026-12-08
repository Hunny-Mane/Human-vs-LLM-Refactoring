import asyncio
import logging
import types

from asgiref.sync import async_to_sync, sync_to_async

from django.conf import settings
from django.core.exceptions import ImproperlyConfigured, MiddlewareNotUsed
from django.core.signals import request_finished
from django.db import connections, transaction
from django.urls import get_resolver, set_urlconf
from django.utils.log import log_response
from django.utils.module_loading import import_string

from .exception import convert_exception_to_response

logger = logging.getLogger("django.request")


class BaseHandler:
    _view_middleware = None
    _template_response_middleware = None
    _exception_middleware = None
    _middleware_chain = None

    def load_middleware(self, is_async=False):
        """
        Populate middleware lists from settings.MIDDLEWARE.
        """
        self._view_middleware = []
        self._template_response_middleware = []
        self._exception_middleware = []

        get_response = self._get_response_async if is_async else self._get_response
        handler = convert_exception_to_response(get_response)
        handler_is_async = is_async

        for middleware_path in reversed(settings.MIDDLEWARE):
            middleware = import_string(middleware_path)
            middleware_can_sync = getattr(middleware, "sync_capable", True)
            middleware_can_async = getattr(middleware, "async_capable", False)
            
            if not middleware_can_sync and not middleware_can_async:
                raise RuntimeError(
                    f"Middleware {middleware_path} must have at least one of "
                    "sync_capable/async_capable set to True."
                )
            
            middleware_is_async = middleware_can_async if (not handler_is_async and middleware_can_sync) else middleware_can_async
            
            try:
                adapted_handler = self.adapt_method_mode(
                    middleware_is_async,
                    handler,
                    handler_is_async,
                    debug=settings.DEBUG,
                    name=f"middleware {middleware_path}",
                )
                mw_instance = middleware(adapted_handler)
            except MiddlewareNotUsed as exc:
                if settings.DEBUG:
                    logger.debug("MiddlewareNotUsed(%r): %s", middleware_path, exc) if str(exc) else logger.debug("MiddlewareNotUsed: %r", middleware_path)
                continue
            else:
                handler = adapted_handler

            if mw_instance is None:
                raise ImproperlyConfigured(f"Middleware factory {middleware_path} returned None.")

            if hasattr(mw_instance, "process_view"):
                self._view_middleware.insert(0, self.adapt_method_mode(is_async, mw_instance.process_view))
            if hasattr(mw_instance, "process_template_response"):
                self._template_response_middleware.append(self.adapt_method_mode(is_async, mw_instance.process_template_response))
            if hasattr(mw_instance, "process_exception"):
                self._exception_middleware.append(self.adapt_method_mode(False, mw_instance.process_exception))

            handler = convert_exception_to_response(mw_instance)
            handler_is_async = middleware_is_async

        self._middleware_chain = self.adapt_method_mode(is_async, handler, handler_is_async)

    def adapt_method_mode(self, is_async, method, method_is_async=None, debug=False, name=None):
        if method_is_async is None:
            method_is_async = asyncio.iscoroutinefunction(method)
        
        if is_async and not method_is_async:
            if debug:
                logger.debug("Synchronous handler adapted for %s.", name or f"method {method.__qualname__}()")
            return sync_to_async(method, thread_sensitive=True)
        elif not is_async and method_is_async:
            if debug:
                logger.debug("Asynchronous handler adapted for %s.", name or f"method {method.__qualname__}()")
            return async_to_sync(method)
        return method

    def get_response(self, request):
        set_urlconf(settings.ROOT_URLCONF)
        response = self._middleware_chain(request)
        response._resource_closers.append(request.close)
        if response.status_code >= 400:
            log_response("%s: %s", response.reason_phrase, request.path, response=response, request=request)
        return response

    async def get_response_async(self, request):
        set_urlconf(settings.ROOT_URLCONF)
        response = await self._middleware_chain(request)
        response._resource_closers.append(request.close)
        if response.status_code >= 400:
            await sync_to_async(log_response, thread_sensitive=False)("%s: %s", response.reason_phrase, request.path, response=response, request=request)
        return response

    def _get_response(self, request):
        response = None
        callback, args, kwargs = self.resolve_request(request)

        for middleware_method in self._view_middleware:
            response = middleware_method(request, callback, args, kwargs)
            if response: break

        if response is None:
            wrapped_callback = self.make_view_atomic(callback)
            if asyncio.iscoroutinefunction(wrapped_callback):
                wrapped_callback = async_to_sync(wrapped_callback)
            try:
                response = wrapped_callback(request, *args, **kwargs)
            except Exception as e:
                response = self.process_exception_by_middleware(e, request)
                if response is None: raise

        self.check_response(response, callback)

        if hasattr(response, "render") and callable(response.render):
            for middleware_method in self._template_response_middleware:
                response = middleware_method(request, response)
                self.check_response(response, middleware_method, name=f"{middleware_method.__self__.__class__.__name__}.process_template_response")
            try:
                response = response.render()
            except Exception as e:
                response = self.process_exception_by_middleware(e, request)
                if response is None: raise
        return response

    async def _get_response_async(self, request):
        response = None
        callback, args, kwargs = self.resolve_request(request)

        for middleware_method in self._view_middleware:
            response = await middleware_method(request, callback, args, kwargs)
            if response: break

        if response is None:
            wrapped_callback = self.make_view_atomic(callback)
            if not asyncio.iscoroutinefunction(wrapped_callback):
                wrapped_callback = sync_to_async(wrapped_callback, thread_sensitive=True)
            try:
                response = await wrapped_callback(request, *args, **kwargs)
            except Exception as e:
                response = await sync_to_async(self.process_exception_by_middleware, thread_sensitive=True)(e, request)
                if response is None: raise

        self.check_response(response, callback)

        if hasattr(response, "render") and callable(response.render):
            for middleware_method in self._template_response_middleware:
                response = await middleware_method(request, response)
                self.check_response(response, middleware_method, name=f"{middleware_method.__self__.__class__.__name__}.process_template_response")
            try:
                response = await (response.render() if asyncio.iscoroutinefunction(response.render) else sync_to_async(response.render, thread_sensitive=True)())
            except Exception as e:
                response = await sync_to_async(self.process_exception_by_middleware, thread_sensitive=True)(e, request)
                if response is None: raise

        if asyncio.iscoroutine(response):
            raise RuntimeError("Response is still a coroutine.")
        return response

    def resolve_request(self, request):
        urlconf = getattr(request, "urlconf", settings.ROOT_URLCONF)
        set_urlconf(urlconf)
        resolver = get_resolver(urlconf)
        request.resolver_match = resolver.resolve(request.path_info)
        return request.resolver_match

    def check_response(self, response, callback, name=None):
        if response is not None and not asyncio.iscoroutine(response):
            return
        if not name:
            name = f"The view {callback.__module__}.{callback.__name__ if isinstance(callback, types.FunctionType) else callback.__class__.__name__ + '.__call__'}"
        raise ValueError(f"{name} didn't return an HttpResponse object. It returned {'None' if response is None else 'an unawaited coroutine'} instead.")

    def make_view_atomic(self, view):
        non_atomic_requests = getattr(view, "_non_atomic_requests", set())
        for alias, settings_dict in connections.settings.items():
            if settings_dict["ATOMIC_REQUESTS"] and alias not in non_atomic_requests:
                if asyncio.iscoroutinefunction(view):
                    raise RuntimeError("You cannot use ATOMIC_REQUESTS with async views.")
                view = transaction.atomic(using=alias)(view)
        return view

    def process_exception_by_middleware(self, exception, request):
        for middleware_method in self._exception_middleware:
            response = middleware_method(request, exception)
            if response: return response
        return None


def reset_urlconf(sender, **kwargs):
    set_urlconf(None)


request_finished.connect(reset_urlconf)