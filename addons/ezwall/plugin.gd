@tool
extends EditorPlugin

const AUTOLOAD_NAME := "Ezwall"
const AUTOLOAD_PATH := "res://addons/ezwall/ezwall.gd"

var _export_plugin: EzwallExportPlugin


func _enter_tree() -> void:
	_export_plugin = EzwallExportPlugin.new()
	add_export_plugin(_export_plugin)
	add_autoload_singleton(AUTOLOAD_NAME, AUTOLOAD_PATH)


func _exit_tree() -> void:
	remove_autoload_singleton(AUTOLOAD_NAME)
	if _export_plugin != null:
		remove_export_plugin(_export_plugin)
		_export_plugin = null


class EzwallExportPlugin extends EditorExportPlugin:
	const PLUGIN_NAME := "EzwallGodotPlugin"

	func _supports_platform(platform: EditorExportPlatform) -> bool:
		return platform is EditorExportPlatformAndroid

	func _get_name() -> String:
		return PLUGIN_NAME

	func _get_android_libraries(_platform: EditorExportPlatform, debug: bool) -> PackedStringArray:
		if debug:
			return PackedStringArray(["ezwall/bin/debug/EzwallGodotPlugin-debug.aar"])
		return PackedStringArray(["ezwall/bin/release/EzwallGodotPlugin-release.aar"])

	func _get_android_dependencies(_platform: EditorExportPlatform, _debug: bool) -> PackedStringArray:
		return PackedStringArray(["com.github.ezwall-org:ezwall-android-sdk:1.0.0"])

	func _get_android_dependencies_maven_repos(_platform: EditorExportPlatform, _debug: bool) -> PackedStringArray:
		return PackedStringArray(["https://jitpack.io"])
