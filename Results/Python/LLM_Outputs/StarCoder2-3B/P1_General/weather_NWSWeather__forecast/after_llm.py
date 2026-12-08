```
"""Support for the Bosch Thermostat."""
from __future__ import annotations

import logging
from typing import Any

from pyboschth import Thermostat

from homeassistant.components.climate import ClimateEntity
from homeassistant.config_entries import ConfigEntry
from homeassistant.const import (
    ATTR_TEMPERATURE,
    PERCENTAGE,
    UnitOfTemperature,
    UnitOfTime,
)
from homeassistant.core import HomeAssistant
from homeassistant.helpers.entity import DeviceInfo
from homeassistant.helpers.entity_platform import AddEntitiesCallback
from homeassistant.helpers.update_coordinator import CoordinatorEntity

from .const import DOMAIN
from .coordinator import BoschThermostatDataUpdateCoordinator

_LOGGER = logging.getLogger(__name__)


async def async_setup_entry(
    hass: HomeAssistant,
    config_entry: ConfigEntry,
    async_add_entities: AddEntitiesCallback,
) -> None:
    """Set up Bosch Thermostat from a config entry."""
    coordinator: BoschThermostatDataUpdateCoordinator = hass.data[DOMAIN][
        config_entry.entry_id
    ]

    async_add_entities([BoschThermostat(coordinator)])


class BoschThermostat(CoordinatorEntity[BoschThermostatDataUpdateCoordinator], ClimateEntity):
    """Representation of a Bosch Thermostat."""

    _attr_has_entity_name = True
    _attr_translation_key = "bosch_thermostat"
    _attr_device_class = "thermostat"
    _attr_temperature_unit = UnitOfTemperature.CELSIUS
    _attr_min_temp = 5
    _attr_max_temp = 30
    _attr_target_temp_step = 0.5
    _attr_device_info = DeviceInfo(
        identifiers={(DOMAIN,)},
        name="Bosch Thermostat",
        manufacturer="Bosch",
        model="Bosch Thermostat",
        sw_version="1.0",
    )

    def __init__(self, coordinator: BoschThermostatDataUpdateCoordinator) -> None:
        """Initialize the Bosch Thermostat."""
        super().__init__(coordinator)
        self._bosch_thermostat = coordinator.data.bosch_thermostat

    @property
    def target_temperature(self) -> float | None:
        """Return the temperature we try to reach."""
        return self._bosch_thermostat.target_temperature

    @property
    def current_temperature(self) -> float | None:
        """Return the current temperature."""
        return self._bosch_thermostat.current_temperature

    @property
    def target_temperature_step(self) -> float | None:
        """Return the supported step of target temperature."""
        return self._bosch_thermostat.target_temperature_step

    @property
    def current_humidity(self) -> float | None:
        """Return the current humidity."""
        return self._bosch_thermostat.current_humidity

    @property
    def current_operation(self) -> str | None:
        """Return the current operation."""
        return self._bosch_thermostat.current_operation

    @property
    def current_fan_mode(self) -> str | None:
        """Return the current fan mode."""
        return self._bosch_thermostat.current_fan_mode

    @property
    def current_swing_mode(self) -> str | None:
        """Return the current swing mode."""
        return self._bosch_thermostat.current_swing_mode

    @property
    def current_state(self) -> str | None:
        """Return the current state."""
        return self._bosch_thermostat.current_state

    @property
    def supported_features(self) -> int:
        """Return the list of supported features."""
        return self._bosch_thermostat.supported_features

    @property
    def available(self) -> bool:
        """Return True if entity is available."""
        return self._bosch_thermostat.available

    async def async_set_temperature(self, **kwargs: Any) -> None:
        """Set new target temperature."""
        await self._bosch_thermostat.async_set_temperature(**kwargs)

    async def async_set_fan_mode(self, fan_mode: str) -> None:
        """Set new target fan mode."""
        await self._bosch_thermostat.async_set_fan_mode(fan_mode)

    async def async_set_swing_mode(self, swing_mode: str) -> None:
        """Set new target swing mode."""
        await self._bosch_thermostat.async_set_swing_mode(swing_mode)

    async def async_set_hvac_mode(self, hvac_mode: str) -> None:
        """Set new target hvac mode."""
        await self._bosch_thermostat.async_set_hvac_mode(hvac_mode)

    async def async_set_hvac_state(self, hvac_state: str) -> None:
        """Set new target hvac state."""
        await self._bosch_thermostat.async_set_hvac_state(hvac_state)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) -> None:
        """Set new target hvac preset mode."""
        await self._bosch_thermostat.async_set_hvac_preset_mode(preset_mode)

    async def async_set_hvac_preset_mode(self, preset_mode: str) ->