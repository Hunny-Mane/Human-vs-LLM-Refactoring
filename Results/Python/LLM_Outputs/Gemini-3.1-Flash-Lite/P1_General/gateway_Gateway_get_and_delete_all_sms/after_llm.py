"""The sms gateway to interact with a GSM modem."""
import logging

import gammu
from gammu.asyncworker import GammuAsyncWorker

from homeassistant.core import callback

from .const import DOMAIN, SMS_STATE_UNREAD

_LOGGER = logging.getLogger(__name__)


class Gateway:
    """SMS gateway to interact with a GSM modem."""

    def __init__(self, config, hass):
        """Initialize the sms gateway."""
        _LOGGER.debug("Init with connection mode:%s", config["Connection"])
        self._worker = GammuAsyncWorker(self.sms_pull)
        self._worker.configure(config)
        self._hass = hass
        self._first_pull = True
        self.manufacturer = None
        self.model = None
        self.firmware = None

    async def init_async(self):
        """Initialize the sms gateway asynchronously."""
        await self._worker.init_async()
        self.manufacturer = await self.get_manufacturer_async()
        self.model = await self.get_model_async()
        self.firmware = await self.get_firmware_async()

    def sms_pull(self, state_machine):
        """Pull device."""
        state_machine.ReadDevice()
        _LOGGER.debug("Pulling modem")
        self.sms_read_messages(state_machine, self._first_pull)
        self._first_pull = False

    def sms_read_messages(self, state_machine, force=False):
        """Read all received SMS messages."""
        entries = self.get_and_delete_all_sms(state_machine, force)
        _LOGGER.debug("SMS entries:%s", entries)
        data = []

        for entry in entries:
            decoded_entry = gammu.DecodeSMS(entry)
            message = entry[0]
            _LOGGER.debug("Processing sms:%s,decoded:%s", message, decoded_entry)
            
            if message["State"] == SMS_STATE_UNREAD:
                if decoded_entry is None:
                    text = message["Text"]
                else:
                    text = "".join(
                        inner["Buffer"] for inner in decoded_entry["Entries"] 
                        if inner["Buffer"] is not None
                    )

                event_data = {
                    "phone": message["Number"],
                    "date": str(message["DateTime"]),
                    "message": text,
                }
                _LOGGER.debug("Append event data:%s", event_data)
                data.append(event_data)

        self._hass.add_job(self._notify_incoming_sms, data)

    def get_and_delete_all_sms(self, state_machine, force=False):
        """Read and delete all SMS in the modem."""
        memory = state_machine.GetSMSStatus()
        remaining = memory["SIMUsed"] + memory["PhoneUsed"]
        start_remaining = remaining
        entries = []
        
        _LOGGER.debug("Start remaining:%i", start_remaining)

        try:
            start = True
            while remaining > 0:
                if start:
                    entry = state_machine.GetNextSMS(Folder=0, Start=True)
                    all_parts = entry[0]["UDH"]["AllParts"]
                    all_parts_arrived = (all_parts == 0) or (0 <= all_parts < start_remaining)
                    _LOGGER.debug("All parts:%i, arrived:%s", all_parts, all_parts_arrived)
                    start = False
                else:
                    entry = state_machine.GetNextSMS(Folder=0, Location=entry[0]["Location"])

                if all_parts_arrived or force:
                    remaining -= 1
                    entries.append(entry)
                    _LOGGER.debug("Deleting message at %s", entry[0]["Location"])
                    try:
                        state_machine.DeleteSMS(Folder=0, Location=entry[0]["Location"])
                    except gammu.ERR_MEMORY_NOT_AVAILABLE:
                        _LOGGER.error("Error deleting SMS, memory not available")
                else:
                    _LOGGER.debug("Not all parts have arrived")
                    break
        except gammu.ERR_EMPTY:
            _LOGGER.info("Failed to read messages!")

        return gammu.LinkSMS(entries)

    @callback
    def _notify_incoming_sms(self, messages):
        """Notify hass when an incoming SMS message is received."""
        for message in messages:
            self._hass.bus.async_fire(f"{DOMAIN}.incoming_sms", {
                "phone": message["phone"],
                "date": message["date"],
                "text": message["message"],
            })

    async def send_sms_async(self, message):
        return await self._worker.send_sms_async(message)

    async def get_imei_async(self):
        return await self._worker.get_imei_async()

    async def get_signal_quality_async(self):
        return await self._worker.get_signal_quality_async()

    async def get_network_info_async(self):
        network_info = await self._worker.get_network_info_async()
        if not network_info["NetworkName"]:
            network_info["NetworkName"] = gammu.GSMNetworks.get(network_info["NetworkCode"])
        return network_info

    async def get_manufacturer_async(self):
        return await self._worker.get_manufacturer_async()

    async def get_model_async(self):
        model = await self._worker.get_model_async()
        if not model or not model[0]:
            return None
        return f"{model[0]} ({model[1]})" if model[1] else model[0]

    async def get_firmware_async(self):
        firmware = await self._worker.get_firmware_async()
        if not firmware or not firmware[0]:
            return None
        return f"{firmware[0]} ({firmware[1]})" if firmware[1] else firmware[0]

    async def terminate_async(self):
        return await self._worker.terminate_async()


async def create_sms_gateway(config, hass):
    """Create the sms gateway."""
    try:
        gateway = Gateway(config, hass)
        try:
            await gateway.init_async()
        except gammu.GSMError as exc:
            _LOGGER.error("Failed to initialize, error %s", exc)
            await gateway.terminate_async()
            return None
        return gateway
    except gammu.GSMError as exc:
        _LOGGER.error("Failed to create async worker, error %s", exc)
        return None