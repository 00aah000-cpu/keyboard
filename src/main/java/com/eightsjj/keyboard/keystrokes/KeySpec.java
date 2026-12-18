package com.eightsjj.keyboard.keystrokes;

/**
 * One key cap on the overlay.
 *
 * @param label text drawn on the key (empty for space)
 * @param units width in key units (1.0 is a normal square key)
 * @param code  GLFW key code polled for the pressed state, or -1 for decorative keys
 */
public record KeySpec(String label, float units, int code) {
	public static KeySpec of(String label, int code) {
		return new KeySpec(label, 1.0F, code);
	}

	public static KeySpec wide(String label, float units, int code) {
		return new KeySpec(label, units, code);
	}
}
