extends Node

signal on_error(error_message: String)

var flashlight: Object = null


# Change this to _ready() if you want automatically init
func init() -> void:
	if Engine.has_singleton("Flashlight"):
		flashlight = Engine.get_singleton("Flashlight")
		init_signals()


func init_signals() -> void:
	flashlight.connect("flashlight_error", Callable(self, "_on_error"))


func _on_error(error_message: String) -> void:
	emit_signal("on_error", error_message)


func on() -> void:
	if not flashlight:
		not_found_plugin()
		return
	
	flashlight.toggle(true)


func off() -> void:
	if not flashlight:
		not_found_plugin()
		return
	
	flashlight.toggle(false)


func not_found_plugin() -> void:
	print('[Flashlight] Not found plugin. Please ensure that you checked Flashlight plugin in the export template')
