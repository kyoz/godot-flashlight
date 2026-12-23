extends Node


func _ready() -> void:
	Flashlight.init()
	
	var _o: int = Flashlight.connect("on_error", Callable(self, "_on_error"))


func _on_error(error_message: String) -> void:
	print("Flashlight failed with error: " + error_message)


func _on_OnBtn_pressed() -> void:
	Flashlight.on()


func _on_OffBtn_pressed() -> void:
	Flashlight.off()
