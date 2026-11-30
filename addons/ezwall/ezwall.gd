extends Node

const DEFAULT_BASE_URL := "https://ezwall.org"
const SINGLETON_NAME := "EzwallGodotPlugin"

signal offerwall_opened()
signal offerwall_closed()
signal offerwall_error(code: String, message: String)

var _plugin: Object = null


func _ready() -> void:
	if Engine.has_singleton(SINGLETON_NAME):
		_plugin = Engine.get_singleton(SINGLETON_NAME)
		_plugin.connect("offerwall_opened", _on_offerwall_opened)
		_plugin.connect("offerwall_closed", _on_offerwall_closed)
		_plugin.connect("offerwall_error", _on_offerwall_error)


func is_available() -> bool:
	return _plugin != null


func configure(base_url: String = DEFAULT_BASE_URL, collect_gaid: bool = true) -> void:
	if _plugin == null:
		return
	_plugin.configure(base_url, collect_gaid)


func show_offerwall(
	placement_id: String,
	external_user_id: String,
	view: String = "ALL",
	sub_id1: String = "",
	sub_id2: String = "",
	sub_id3: String = ""
) -> void:
	if _plugin == null:
		offerwall_error.emit("UNSUPPORTED_PLATFORM", "Ezwall Android plugin is available only on Android exports.")
		return
	if placement_id.strip_edges().is_empty() or external_user_id.strip_edges().is_empty():
		offerwall_error.emit("INVALID_PARAMETERS", "placement_id and external_user_id must not be empty.")
		return
	_plugin.showOfferwall(placement_id, external_user_id, view, sub_id1, sub_id2, sub_id3)


func show_offerwall_with_session_url(session_url: String) -> void:
	if _plugin == null:
		offerwall_error.emit("UNSUPPORTED_PLATFORM", "Ezwall Android plugin is available only on Android exports.")
		return
	if session_url.strip_edges().is_empty():
		offerwall_error.emit("INVALID_SESSION_URL", "session_url must not be empty.")
		return
	_plugin.showOfferwallWithSessionUrl(session_url)


func _on_offerwall_opened() -> void:
	offerwall_opened.emit()


func _on_offerwall_closed() -> void:
	offerwall_closed.emit()


func _on_offerwall_error(code: String, message: String) -> void:
	offerwall_error.emit(code, message)
