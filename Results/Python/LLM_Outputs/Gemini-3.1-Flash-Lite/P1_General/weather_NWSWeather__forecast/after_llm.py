"""Support for NWS weather service."""
from __future__ import annotations

from types import MappingProxyType
from typing import TYPE_CHECKING, Any, cast

from homeassistant.components.weather import (
    ATTR_CONDITION_CLEAR_NIGHT,
    ATTR_CONDITION_SUNNY,
    ATTR_FORECAST_CONDITION,
    ATTR_FORECAST_HUMIDITY,
    ATTR_FORECAST_IS_DAYTIME,
    ATTR_FORECAST_NATIVE_DEW_POINT,
    ATTR_FORECAST_NATIVE_TEMP,
    ATTR_FORECAST_NATIVE_WIND_SPEED,
    ATTR_FORECAST_PRECIPITATION_PROBABILITY,
    ATTR_FORECAST_TIME,
    ATTR_FORECAST_WIND_BEARING,
    DOMAIN as WEATHER_DOMAIN,
    CoordinatorWeatherEntity,
    Forecast,
    WeatherEntityFeature,
)
from homeassistant.config_entries import ConfigEntry
from homeassistant.const import (
    CONF_LATITUDE,
    CONF_LONGITUDE,
    UnitOfLength,
    UnitOfPressure,
    UnitOfSpeed,
    UnitOfTemperature,
)
from homeassistant.core import HomeAssistant, callback
from homeassistant.helpers import entity_registry as er
from homeassistant.helpers.entity_platform import AddEntitiesCallback
from homeassistant.util.dt import utcnow
from homeassistant.util.unit_conversion import SpeedConverter, TemperatureConverter

from . import NWSData, base_unique_id, device_info
from .const import (
    ATTR_FORECAST_DETAILED_DESCRIPTION,
    ATTRIBUTION,
    CONDITION_CLASSES,
    DAYNIGHT,
    DOMAIN,
    FORECAST_VALID_TIME,
    HOURLY,
    OBSERVATION_VALID_TIME,
)

PARALLEL_UPDATES = 0


def convert_condition(time: str, weather: tuple[tuple[str, int | None], ...]) -> str:
    """Convert NWS codes to HA condition."""
    conditions = [w[0] for w in weather]

    # Choose condition with highest priority.
    cond = next(
        (
            key
            for key, value in CONDITION_CLASSES.items()
            if any(condition in value for condition in conditions)
        ),
        conditions[0],
    )

    if cond == "clear":
        return ATTR_CONDITION_SUNNY if time == "day" else ATTR_CONDITION_CLEAR_NIGHT
    return cond


def _calculate_unique_id(entry_data: MappingProxyType[str, Any], mode: str) -> str:
    """Calculate unique ID."""
    return f"{base_unique_id(entry_data[CONF_LATITUDE], entry_data[CONF_LONGITUDE])}_{mode}"


async def async_setup_entry(
    hass: HomeAssistant, entry: ConfigEntry, async_add_entities: AddEntitiesCallback
) -> None:
    """Set up the NWS weather platform."""
    entity_registry = er.async_get(hass)
    nws_data: NWSData = hass.data[DOMAIN][entry.entry_id]

    entities = [NWSWeather(entry.data, nws_data, DAYNIGHT)]

    if entity_registry.async_get_entity_id(
        WEATHER_DOMAIN, DOMAIN, _calculate_unique_id(entry.data, HOURLY)
    ):
        entities.append(NWSWeather(entry.data, nws_data, HOURLY))

    async_add_entities(entities, False)


if TYPE_CHECKING:
    class NWSForecast(Forecast):
        """Forecast with extra fields needed for NWS."""
        detailed_description: str | None


class NWSWeather(CoordinatorWeatherEntity):
    """Representation of a weather condition."""

    _attr_attribution = ATTRIBUTION
    _attr_should_poll = False
    _attr_supported_features = (
        WeatherEntityFeature.FORECAST_HOURLY | WeatherEntityFeature.FORECAST_TWICE_DAILY
    )
    _attr_native_temperature_unit = UnitOfTemperature.CELSIUS
    _attr_native_pressure_unit = UnitOfPressure.PA
    _attr_native_wind_speed_unit = UnitOfSpeed.KILOMETERS_PER_HOUR
    _attr_native_visibility_unit = UnitOfLength.METERS

    def __init__(
        self, entry_data: MappingProxyType[str, Any], nws_data: NWSData, mode: str
    ) -> None:
        """Initialise the platform."""
        super().__init__(
            observation_coordinator=nws_data.coordinator_observation,
            hourly_coordinator=nws_data.coordinator_forecast_hourly,
            twice_daily_coordinator=nws_data.coordinator_forecast,
            hourly_forecast_valid=FORECAST_VALID_TIME,
            twice_daily_forecast_valid=FORECAST_VALID_TIME,
        )
        self.nws = nws_data.api
        self.mode = mode
        self.coordinator_forecast_legacy = (
            nws_data.coordinator_forecast if mode == DAYNIGHT else nws_data.coordinator_forecast_hourly
        )
        self.station = self.nws.station
        self._attr_entity_registry_enabled_default = mode == DAYNIGHT
        self._attr_unique_id = _calculate_unique_id(entry_data, mode)
        self._attr_device_info = device_info(entry_data[CONF_LATITUDE], entry_data[CONF_LONGITUDE])
        self._attr_name = f"{self.station} {self.mode.title()}"

        self.observation: dict[str, Any] | None = None
        self._forecast_hourly: list[dict[str, Any]] | None = None
        self._forecast_legacy: list[dict[str, Any]] | None = None
        self._forecast_twice_daily: list[dict[str, Any]] | None = None

    async def async_added_to_hass(self) -> None:
        """Set up a listener and load data."""
        await super().async_added_to_hass()
        self.async_on_remove(
            self.coordinator_forecast_legacy.async_add_listener(self._handle_legacy_forecast_coordinator_update)
        )
        self._handle_coordinator_update()
        self._handle_hourly_forecast_coordinator_update()
        self._handle_twice_daily_forecast_coordinator_update()
        self._handle_legacy_forecast_coordinator_update()

    @callback
    def _handle_coordinator_update(self) -> None:
        self.observation = self.nws.observation
        self.async_write_ha_state()

    @callback
    def _handle_hourly_forecast_coordinator_update(self) -> None:
        self._forecast_hourly = self.nws.forecast_hourly

    @callback
    def _handle_twice_daily_forecast_coordinator_update(self) -> None:
        self._forecast_twice_daily = self.nws.forecast

    @callback
    def _handle_legacy_forecast_coordinator_update(self) -> None:
        self._forecast_legacy = self.nws.forecast if self.mode == DAYNIGHT else self.nws.forecast_hourly
        self.async_write_ha_state()

    @property
    def native_temperature(self) -> float | None:
        return self.observation.get("temperature") if self.observation else None

    @property
    def native_pressure(self) -> int | None:
        return self.observation.get("seaLevelPressure") if self.observation else None

    @property
    def humidity(self) -> float | None:
        return self.observation.get("relativeHumidity") if self.observation else None

    @property
    def native_wind_speed(self) -> float | None:
        return self.observation.get("windSpeed") if self.observation else None

    @property
    def wind_bearing(self) -> int | None:
        return self.observation.get("windDirection") if self.observation else None

    @property
    def condition(self) -> str | None:
        if self.observation and (weather := self.observation.get("iconWeather")):
            return convert_condition(cast(str, self.observation.get("iconTime")), weather)
        return None

    @property
    def native_visibility(self) -> int | None:
        return self.observation.get("visibility") if self.observation else None

    def _forecast(self, nws_forecast: list[dict[str, Any]] | None, mode: str) -> list[Forecast] | None:
        if nws_forecast is None:
            return None
        forecast = []
        for entry in nws_forecast:
            data: NWSForecast = {
                ATTR_FORECAST_DETAILED_DESCRIPTION: entry.get("detailedForecast"),
                ATTR_FORECAST_TIME: cast(str, entry.get("startTime")),
                ATTR_FORECAST_PRECIPITATION_PROBABILITY: entry.get("probabilityOfPrecipitation"),
                ATTR_FORECAST_HUMIDITY: entry.get("relativeHumidity"),
                ATTR_FORECAST_WIND_BEARING: entry.get("windBearing"),
            }
            data[ATTR_FORECAST_NATIVE_TEMP] = TemperatureConverter.convert(
                entry["temperature"], UnitOfTemperature.FAHRENHEIT, UnitOfTemperature.CELSIUS
            ) if entry.get("temperature") is not None else None
            data[ATTR_FORECAST_NATIVE_DEW_POINT] = TemperatureConverter.convert(
                entry["dewpoint"], UnitOfTemperature.FAHRENHEIT, UnitOfTemperature.CELSIUS
            ) if entry.get("dewpoint") is not None else None
            data[ATTR_FORECAST_NATIVE_WIND_SPEED] = SpeedConverter.convert(
                entry["windSpeedAvg"], UnitOfSpeed.MILES_PER_HOUR, UnitOfSpeed.KILOMETERS_PER_HOUR
            ) if entry.get("windSpeedAvg") is not None else None
            if mode == DAYNIGHT:
                data[ATTR_FORECAST_IS_DAYTIME] = entry.get("isDaytime")
            if (time := entry.get("iconTime")) and (weather := entry.get("iconWeather")):
                data[ATTR_FORECAST_CONDITION] = convert_condition(time, weather)
            forecast.append(data)
        return forecast

    @property
    def forecast(self) -> list[Forecast] | None:
        return self._forecast(self._forecast_legacy, self.mode)

    @callback
    def _async_forecast_hourly(self) -> list[Forecast] | None:
        return self._forecast(self._forecast_hourly, HOURLY)

    @callback
    def _async_forecast_twice_daily(self) -> list[Forecast] | None:
        return self._forecast(self._forecast_twice_daily, DAYNIGHT)

    @property
    def available(self) -> bool:
        last_success = self.coordinator.last_update_success and self.coordinator_forecast_legacy.last_update_success
        if self.coordinator.last_update_success_time and self.coordinator_forecast_legacy.last_update_success_time:
            return last_success or (
                utcnow() - self.coordinator.last_update_success_time < OBSERVATION_VALID_TIME
                and utcnow() - self.coordinator_forecast_legacy.last_update_success_time < FORECAST_VALID_TIME
            )
        return last_success

    async def async_update(self) -> None:
        await self.coordinator.async_request_refresh()
        await self.coordinator_forecast_legacy.async_request_refresh()