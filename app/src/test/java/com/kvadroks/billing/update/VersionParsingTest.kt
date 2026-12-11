package com.kvadroks.billing.update

import com.kvadroks.download_install.utils.isNewVersionAvailable
import com.kvadroks.download_install.utils.shouldNotifyUpdate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionParsingTest {

    @Test
    fun `new version is available when latest is higher`() {
        assertTrue(isNewVersionAvailable("0.003", "0.004"))
        assertTrue(isNewVersionAvailable("1.0", "1.10"))
        assertTrue(isNewVersionAvailable("v1.2.3", "1.2.4"))
    }

    @Test
    fun `new version is not available for same or lower version`() {
        assertFalse(isNewVersionAvailable("0.004", "0.004"))
        assertFalse(isNewVersionAvailable("0.004", "0.003"))
        assertFalse(isNewVersionAvailable("1.0", "1.0.0"))
    }

    @Test
    fun `blank versions are not treated as available`() {
        assertFalse(isNewVersionAvailable("", "0.004"))
        assertFalse(isNewVersionAvailable("0.004", "  "))
    }

    @Test
    fun `notify only when version is new and was not notified before`() {
        assertTrue(
            shouldNotifyUpdate(
                currentVersion = "0.003",
                latestVersion = "0.004",
                lastNotifiedVersion = null
            )
        )
        assertFalse(
            shouldNotifyUpdate(
                currentVersion = "0.003",
                latestVersion = "0.004",
                lastNotifiedVersion = "0.004"
            )
        )
        assertTrue(
            shouldNotifyUpdate(
                currentVersion = "0.003",
                latestVersion = "0.004",
                lastNotifiedVersion = "0.004",
                forceNotify = true
            )
        )
    }
}
