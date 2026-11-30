package gg.ezwall.godot

import gg.ezwall.sdk.Ezwall
import gg.ezwall.sdk.EzwallConfig
import gg.ezwall.sdk.EzwallView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EzwallGodotMapperTest {
    @Test
    fun buildConfigDefaultsAndConfiguresEzwall() {
        val defaultCfg = EzwallGodotMapper.buildConfig("   ", true)
        assertEquals(EzwallConfig.DEFAULT_BASE_URL, defaultCfg.baseUrl)
        assertTrue(defaultCfg.collectGaid)

        val customCfg = EzwallGodotMapper.buildConfig("https://dev.ezwall.org/", false)
        Ezwall.configure(customCfg)
        assertEquals("https://dev.ezwall.org", Ezwall.getConfig().baseUrl)
        assertFalse(Ezwall.getConfig().collectGaid)

        // Reset global SDK config.
        Ezwall.configure(EzwallConfig())
    }

    @Test
    fun buildOptionsParsesViewAndConvertsEmptySubIdsToNull() {
        val opts = EzwallGodotMapper.buildOptions("offers", "shop", "", null)
        assertEquals(EzwallView.OFFERS, opts.view)
        assertEquals("shop", opts.subId1)
        assertNull(opts.subId2)
        assertNull(opts.subId3)

        assertEquals(EzwallView.SURVEYS, EzwallGodotMapper.parseView("SURVEYS"))
        assertEquals(EzwallView.ALL, EzwallGodotMapper.parseView("unknown"))
    }
}
