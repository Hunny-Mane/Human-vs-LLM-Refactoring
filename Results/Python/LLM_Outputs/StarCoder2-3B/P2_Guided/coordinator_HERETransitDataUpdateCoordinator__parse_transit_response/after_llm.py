```
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup entry."""
    entry = MockConfigEntry(
        domain=DOMAIN,
        data={
            CONF_NAME: MOCK_CONFIG[CONF_NAME],
            CONF_PASSWORD: MOCK_CONFIG[CONF_PASSWORD],
        },
    )
    entry.add_to_hass(hass)

    with patch(
        "homeassistant.components.google_assistant.GoogleAssistant.async_get_device",
        return_value=async_get_google_assistant_device(hass),
    ) as mock_device:
        assert await async_setup_component(hass, DOMAIN, {})
        await hass.async_block_till_done()
        mock_device.assert_called_once()
"""The tests for the Google Assistant integration."""
from unittest.mock import patch

from homeassistant.components.google_assistant.const import DOMAIN
from homeassistant.components.google_assistant.helpers import (
    async_get_google_assistant_device,
)
from homeassistant.const import CONF_NAME, CONF_PASSWORD
from homeassistant.core import HomeAssistant
from homeassistant.setup import async_setup_component

from tests.common import MockConfigEntry

from . import MOCK_CONFIG


async def test_setup(hass: HomeAssistant) -> None:
    """Test setup."""
    assert await async_setup_component(hass, DOMAIN, MOCK_CONFIG)
    await hass.async_block_till_done()
    assert len(hass.config_entries.async_entries(DOMAIN)) == 1
    assert hass.data[DOMAIN]


async def test_setup_entry(hass: HomeAssistant) -> None:
    """Test setup