package gg.ezwall.godot

import gg.ezwall.sdk.Ezwall
import gg.ezwall.sdk.EzwallError
import gg.ezwall.sdk.EzwallListener
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot

/**
 * Godot 4.2+ Android Plugin v2 wrapping gg.ezwall.sdk.Ezwall.
 */
class EzwallGodotPlugin(godot: Godot) : GodotPlugin(godot) {

    override fun getPluginName(): String = "EzwallGodotPlugin"

    override fun getPluginSignals(): MutableSet<SignalInfo> = mutableSetOf(
        SignalInfo(SIGNAL_OPENED),
        SignalInfo(SIGNAL_CLOSED),
        SignalInfo(SIGNAL_ERROR, String::class.java, String::class.java),
    )

    @UsedByGodot
    fun configure(baseUrl: String, collectGaid: Boolean) {
        try {
            Ezwall.configure(EzwallGodotMapper.buildConfig(baseUrl, collectGaid))
        } catch (error: IllegalArgumentException) {
            emitSignal(SIGNAL_ERROR, "INVALID_CONFIG", error.message ?: "Invalid Ezwall configuration.")
        }
    }

    @UsedByGodot
    fun showOfferwall(
        placementId: String,
        externalUserId: String,
        viewName: String,
        subId1: String,
        subId2: String,
        subId3: String,
    ) {
        val hostActivity = activity
        if (hostActivity == null) {
            emitSignal(SIGNAL_ERROR, "INVALID_PARAMETERS", "Godot Android Activity is null.")
            return
        }
        val options = EzwallGodotMapper.buildOptions(viewName, subId1, subId2, subId3)
        val listener = createListener()
        hostActivity.runOnUiThread {
            Ezwall.showOfferwall(hostActivity, placementId, externalUserId, options, listener)
        }
    }

    @UsedByGodot
    fun showOfferwallWithSessionUrl(sessionUrl: String) {
        val hostActivity = activity
        if (hostActivity == null) {
            emitSignal(SIGNAL_ERROR, "INVALID_PARAMETERS", "Godot Android Activity is null.")
            return
        }
        val listener = createListener()
        hostActivity.runOnUiThread {
            Ezwall.showOfferwallWithSessionUrl(hostActivity, sessionUrl, listener)
        }
    }

    private fun createListener(): EzwallListener = object : EzwallListener {
        override fun onOpened() {
            emitSignal(SIGNAL_OPENED)
        }

        override fun onClosed() {
            emitSignal(SIGNAL_CLOSED)
        }

        override fun onError(error: EzwallError) {
            emitSignal(SIGNAL_ERROR, error.code.name, error.message)
        }
    }

    companion object {
        private const val SIGNAL_OPENED = "offerwall_opened"
        private const val SIGNAL_CLOSED = "offerwall_closed"
        private const val SIGNAL_ERROR = "offerwall_error"
    }
}
