"""The HERE Travel Time integration."""
from __future__ import annotations

from datetime import datetime, time, timedelta
import logging
from typing import Any

import here_routing
from here_routing import (
    HERERoutingApi,
    HERERoutingTooManyRequestsError,
    Return,
    RoutingMode,
    Spans,
    TransportMode,
)
import here_transit
from here_transit import (
    HERETransitApi,
    HERETransitConnectionError,
    HERETransitDepartureArrivalTooCloseError,
    HERETransitNoRouteFoundError,
    HERETransitTooManyRequestsError,
)
import voluptuous as vol

from homeassistant.const import UnitOfLength
from homeassistant.core import HomeAssistant
import homeassistant.helpers.config_validation as cv
from homeassistant.helpers.location import find_coordinates
from homeassistant.helpers.update_coordinator import DataUpdateCoordinator, UpdateFailed
from homeassistant.util import dt as dt_util
from homeassistant.util.unit_conversion import DistanceConverter

from .const import DEFAULT_SCAN_INTERVAL, DOMAIN, ROUTE_MODE_FASTEST
from .model import HERETravelTimeConfig, HERETravelTimeData

BACKOFF_MULTIPLIER = 1.1

_LOGGER = logging.getLogger(__name__)


class BaseHERECoordinator(DataUpdateCoordinator[Any]):
    """Base class for HERE coordinators."""

    def __init__(self, hass: HomeAssistant, config: HERETravelTimeConfig) -> None:
        """Initialize."""
        super().__init__(
            hass,
            _LOGGER,
            name=DOMAIN,
            update_interval=timedelta(seconds=DEFAULT_SCAN_INTERVAL),
        )
        self.config = config

    def _reset_interval(self) -> None:
        """Reset update interval to default."""
        if self.update_interval != timedelta(seconds=DEFAULT_SCAN_INTERVAL):
            _LOGGER.debug("Resetting update interval to %s", DEFAULT_SCAN_INTERVAL)
            self.update_interval = timedelta(seconds=DEFAULT_SCAN_INTERVAL)

    def _handle_rate_limit(self, error: Exception) -> None:
        """Handle rate limit errors."""
        assert self.update_interval is not None
        new_interval = self.update_interval.total_seconds() * BACKOFF_MULTIPLIER
        _LOGGER.debug("Rate limit reached. Increasing interval to %s", new_interval)
        self.update_interval = timedelta(seconds=new_interval)
        raise UpdateFailed("Rate limit has been reached") from error


class HERERoutingDataUpdateCoordinator(BaseHERECoordinator):
    """here_routing DataUpdateCoordinator."""

    def __init__(self, hass: HomeAssistant, api_key: str, config: HERETravelTimeConfig) -> None:
        """Initialize."""
        super().__init__(hass, config)
        self._api = HERERoutingApi(api_key)

    async def _async_update_data(self) -> HERETravelTimeData:
        """Get the latest data from the HERE Routing API."""
        origin, destination, arrival, departure = prepare_parameters(self.hass, self.config)
        route_mode = RoutingMode.FAST if self.config.route_mode == ROUTE_MODE_FASTEST else RoutingMode.SHORT

        try:
            response = await self._api.route(
                transport_mode=TransportMode(self.config.travel_mode),
                origin=here_routing.Place(origin[0], origin[1]),
                destination=here_routing.Place(destination[0], destination[1]),
                routing_mode=route_mode,
                arrival_time=arrival,
                departure_time=departure,
                return_values=[Return.POLYINE, Return.SUMMARY],
                spans=[Spans.NAMES],
            )
        except HERERoutingTooManyRequestsError as error:
            self._handle_rate_limit(error)

        self._reset_interval()
        return self._parse_routing_response(response)

    def _parse_routing_response(self, response: dict[str, Any]) -> HERETravelTimeData:
        """Parse the routing response dict."""
        route = response["routes"][0]
        sections = route["sections"]
        
        distance = sum(DistanceConverter.convert(s["summary"]["length"], UnitOfLength.METERS, UnitOfLength.KILOMETERS) for s in sections)
        duration = sum(s["summary"]["baseDuration"] for s in sections)
        duration_in_traffic = sum(s["summary"]["duration"] for s in sections)

        first, last = sections[0], sections[-1]
        origin_name = first["spans"][0].get("names", [{}])[0].get("value")
        destination_name = last["spans"][-1].get("names", [{}])[0].get("value")

        return HERETravelTimeData(
            attribution=None,
            duration=round(duration / 60),
            duration_in_traffic=round(duration_in_traffic / 60),
            distance=distance,
            origin=f"{first['departure']['place']['location']['lat']},{first['departure']['place']['location']['lng']}",
            destination=f"{last['arrival']['place']['location']['lat']},{last['arrival']['place']['location']['lng']}",
            origin_name=origin_name,
            destination_name=destination_name,
        )


class HERETransitDataUpdateCoordinator(BaseHERECoordinator):
    """HERETransit DataUpdateCoordinator."""

    def __init__(self, hass: HomeAssistant, api_key: str, config: HERETravelTimeConfig) -> None:
        """Initialize."""
        super().__init__(hass, config)
        self._api = HERETransitApi(api_key)

    async def _async_update_data(self) -> HERETravelTimeData | None:
        """Get the latest data from the HERE Transit API."""
        origin, destination, arrival, departure = prepare_parameters(self.hass, self.config)
        try:
            response = await self._api.route(
                origin=here_transit.Place(latitude=origin[0], longitude=origin[1]),
                destination=here_transit.Place(latitude=destination[0], longitude=destination[1]),
                arrival_time=arrival,
                departure_time=departure,
                return_values=[here_transit.Return.POLYLINE, here_transit.Return.TRAVEL_SUMMARY],
            )
        except HERETransitTooManyRequestsError as error:
            self._handle_rate_limit(error)
        except HERETransitDepartureArrivalTooCloseError:
            return None
        except (HERETransitConnectionError, HERETransitNoRouteFoundError) as error:
            raise UpdateFailed from error

        self._reset_interval()
        return self._parse_transit_response(response)

    def _parse_transit_response(self, response: dict[str, Any]) -> HERETravelTimeData:
        """Parse the transit response dict."""
        sections = response["routes"][0]["sections"]
        distance = DistanceConverter.convert(sum(s["travelSummary"]["length"] for s in sections), UnitOfLength.METERS, UnitOfLength.KILOMETERS)
        duration = sum(s["travelSummary"]["duration"] for s in sections)
        
        return HERETravelTimeData(
            attribution=build_hass_attribution(sections),
            duration=round(duration / 60),
            duration_in_traffic=round(duration / 60),
            distance=distance,
            origin=f"{sections[0]['departure']['place']['location']['lat']},{sections[0]['departure']['place']['location']['lng']}",
            destination=f"{sections[-1]['arrival']['place']['location']['lat']},{sections[-1]['arrival']['place']['location']['lng']}",
            origin_name=sections[0]["departure"]["place"].get("name"),
            destination_name=sections[-1]["arrival"]["place"].get("name"),
        )


def prepare_parameters(hass: HomeAssistant, config: HERETravelTimeConfig) -> tuple[list[str], list[str], str | None, str | None]:
    """Prepare parameters for the HERE api."""
    def _get_coords(entity_id: str | None, lat: float | None, lon: float | None) -> list[str]:
        if entity_id:
            coords = find_coordinates(hass, entity_id)
            if not coords or coords == entity_id:
                raise UpdateFailed(f"Could not find valid coordinates for {entity_id}")
            try:
                parts = coords.split(",")
                vol.Schema(cv.gps(parts))
                return parts
            except (AttributeError, vol.Invalid) as ex:
                raise UpdateFailed(f"{entity_id} has invalid coordinates: {coords}") from ex
        return [str(lat), str(lon)]

    arrival = next_datetime(config.arrival).isoformat() if config.arrival else None
    departure = next_datetime(config.departure).isoformat() if config.departure else None
    return (
        _get_coords(config.origin_entity_id, config.origin_latitude, config.origin_longitude),
        _get_coords(config.destination_entity_id, config.destination_latitude, config.destination_longitude),
        arrival,
        departure,
    )


def build_hass_attribution(sections: list[dict[str, Any]]) -> str | None:
    """Build a hass frontend ready string out of the attributions."""
    attrs = []
    for section in sections:
        for attr in section.get("attributions", []):
            if href := attr.get("href"): attrs.append(href)
            if text := attr.get("text"): attrs.append(text)
    return ",".join(attrs) if attrs else None


def next_datetime(simple_time: time) -> datetime:
    """Take a time like 08:00:00 and combine it with the current date."""
    combined = datetime.combine(dt_util.start_of_local_day(), simple_time)
    return combined + timedelta(days=1) if combined < datetime.now() else combined