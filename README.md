# Ezwall Godot 4 SDK (Android Plugin v2)

Thin Godot 4.2+ Android Plugin v2 wrapping the official [Ezwall Android Offerwall SDK](https://github.com/ezwall-org/ezwall-android-sdk) (`1.0.0`, `minSdk 24+`).
Opens the hosted Ezwall offerwall (Offers, Surveys, and My account) fullscreen inside your Android game and emits `offerwall_opened`, `offerwall_closed`, and `offerwall_error(code, message)` GDScript signals.

## Requirements

- Godot 4.2 or newer (Android Gradle Build enabled in Android export preset)
- Android `minSdk 24` or higher

## Installation

1. Build the plugin AARs (or download them from the GitHub Releases page):

```powershell
# Windows (PowerShell)
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat :plugin:assembleDebug :plugin:assembleRelease
```

```bash
# macOS / Linux
./gradlew :plugin:assembleDebug :plugin:assembleRelease
```

2. Copy the generated AARs into the addon directory:
   - `plugin/build/outputs/aar/plugin-debug.aar` -> `addons/ezwall/bin/debug/EzwallGodotPlugin-debug.aar`
   - `plugin/build/outputs/aar/plugin-release.aar` -> `addons/ezwall/bin/release/EzwallGodotPlugin-release.aar`
3. Copy `addons/ezwall/` into your Godot project's `res://addons/ezwall/` folder.
4. In Godot, open **Project -> Project Settings -> Plugins** and enable **Ezwall Offerwall**.
   - This automatically registers the `Ezwall` Autoload singleton and configures Gradle (`https://jitpack.io` and `com.github.ezwall-org:ezwall-android-sdk:1.0.0`) during Android export.
5. In **Project -> Export -> Android**, enable **Use Gradle Build**, set **Min SDK** to `24` (or higher), and enable **EzwallGodotPlugin** under **Plugins**.

## Quick launch (GDScript)

```gdscript
extends Control

func _ready() -> void:
	Ezwall.configure("https://ezwall.org", true)
	Ezwall.offerwall_opened.connect(_on_wall_opened)
	Ezwall.offerwall_closed.connect(_on_wall_closed)
	Ezwall.offerwall_error.connect(_on_wall_error)

func _on_earn_gems_pressed() -> void:
	Ezwall.show_offerwall(
		"11111111-1111-4111-8111-111111111111",
		PlayerState.authenticated_user_id,
		"ALL",
		"shop_button"
	)

func _on_wall_opened() -> void:
	print("Offerwall opened")

func _on_wall_closed() -> void:
	# Refresh player balance from your backend / Firebase / PlayFab
	PlayerState.refresh_balance()

func _on_wall_error(code: String, message: String) -> void:
	push_warning("Ezwall error %s: %s" % [code, message])
```

Never embed a placement API key inside your Godot export.

## Secure session launch (recommended for games with a backend)

Request a one-time `iframe_url` on your server via `POST /api/v1/partner/sessions` (omit `embed_origin` for Android App placements), then pass it to Godot:

```gdscript
Ezwall.show_offerwall_with_session_url(session_url_from_server)
```

## Rewarding players

All rewards are delivered to your backend via signed GET postbacks configured in **Postbacks -> Offers** and **Postbacks -> Surveys**. See [ezwall-postback-examples](https://github.com/ezwall-org/ezwall-postback-examples) for ready-to-deploy Firebase Cloud Functions, PlayFab, Node.js, and PHP receivers.

## Google Play Data Safety

When targeting Android 13+, the underlying Android SDK declares `com.google.android.gms.permission.AD_ID`. For child-directed or Families Policy games, call `Ezwall.configure("https://ezwall.org", false)`. In **Google Play Console -> App content -> Data safety**, disclose:

- Data type: Device or other IDs (Advertising ID)
- Collected and shared: Yes (ephemeral session use, encrypted in transit over HTTPS)
- Purposes: Advertising or marketing; Fraud prevention, security and compliance
- Optional: Yes (users can opt out in Android settings, or disable via `collect_gaid = false`)
