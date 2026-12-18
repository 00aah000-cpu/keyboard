package com.eightsjj.keyboard.keystrokes;

import com.eightsjj.keyboard.config.KeyboardConfig.Layout;
import java.util.List;
import org.lwjgl.glfw.GLFW;

/**
 * Key geometry for the two overlay layouts. Sizes are in GUI pixels before the
 * user's scale multiplier is applied.
 */
public final class KeyLayouts {
	public static final int KEY_W = 9;
	public static final int KEY_H = 9;
	public static final int GAP = 1;
	public static final int UNIT = KEY_W + GAP;
	public static final int ROW_GAP = GAP;
	public static final int KEYBOARD_HEIGHT = 5 * KEY_H + 4 * ROW_GAP;
	public static final int MOUSE_W = 24;
	public static final int MOUSE_H = 42;
	public static final int MOUSE_GAP = 6;
	public static final int MOUSE_TOP = (KEYBOARD_HEIGHT - MOUSE_H) / 2;

	private static final List<List<KeySpec>> FULL = buildFull();
	private static final List<List<KeySpec>> SMALL = buildSmall();

	private KeyLayouts() {
	}

	public static List<List<KeySpec>> rows(Layout layout) {
		return layout == Layout.SMALL ? SMALL : FULL;
	}

	public static int keyboardWidth(Layout layout) {
		int maxUnits = 0;
		for (List<KeySpec> row : rows(layout)) {
			float units = 0.0F;
			for (KeySpec key : row) {
				units += key.units();
			}

			maxUnits = Math.max(maxUnits, Math.round(units));
		}

		return maxUnits * UNIT - GAP;
	}

	private static List<List<KeySpec>> buildFull() {
		return List.of(
			List.of(
				KeySpec.of("Esc", GLFW.GLFW_KEY_ESCAPE),
				KeySpec.of("1", GLFW.GLFW_KEY_1),
				KeySpec.of("2", GLFW.GLFW_KEY_2),
				KeySpec.of("3", GLFW.GLFW_KEY_3),
				KeySpec.of("4", GLFW.GLFW_KEY_4),
				KeySpec.of("5", GLFW.GLFW_KEY_5),
				KeySpec.of("6", GLFW.GLFW_KEY_6),
				KeySpec.of("7", GLFW.GLFW_KEY_7),
				KeySpec.of("8", GLFW.GLFW_KEY_8),
				KeySpec.of("9", GLFW.GLFW_KEY_9),
				KeySpec.of("0", GLFW.GLFW_KEY_0),
				KeySpec.of("-", GLFW.GLFW_KEY_MINUS),
				KeySpec.of("=", GLFW.GLFW_KEY_EQUAL),
				KeySpec.wide("Bksp", 2.0F, GLFW.GLFW_KEY_BACKSPACE)
			),
			List.of(
				KeySpec.wide("Tab", 1.5F, GLFW.GLFW_KEY_TAB),
				KeySpec.of("Q", GLFW.GLFW_KEY_Q),
				KeySpec.of("W", GLFW.GLFW_KEY_W),
				KeySpec.of("E", GLFW.GLFW_KEY_E),
				KeySpec.of("R", GLFW.GLFW_KEY_R),
				KeySpec.of("T", GLFW.GLFW_KEY_T),
				KeySpec.of("Y", GLFW.GLFW_KEY_Y),
				KeySpec.of("U", GLFW.GLFW_KEY_U),
				KeySpec.of("I", GLFW.GLFW_KEY_I),
				KeySpec.of("O", GLFW.GLFW_KEY_O),
				KeySpec.of("P", GLFW.GLFW_KEY_P),
				KeySpec.of("[", GLFW.GLFW_KEY_LEFT_BRACKET),
				KeySpec.of("]", GLFW.GLFW_KEY_RIGHT_BRACKET),
				KeySpec.wide("\\", 1.5F, GLFW.GLFW_KEY_BACKSLASH)
			),
			List.of(
				KeySpec.wide("Caps", 1.75F, GLFW.GLFW_KEY_CAPS_LOCK),
				KeySpec.of("A", GLFW.GLFW_KEY_A),
				KeySpec.of("S", GLFW.GLFW_KEY_S),
				KeySpec.of("D", GLFW.GLFW_KEY_D),
				KeySpec.of("F", GLFW.GLFW_KEY_F),
				KeySpec.of("G", GLFW.GLFW_KEY_G),
				KeySpec.of("H", GLFW.GLFW_KEY_H),
				KeySpec.of("J", GLFW.GLFW_KEY_J),
				KeySpec.of("K", GLFW.GLFW_KEY_K),
				KeySpec.of("L", GLFW.GLFW_KEY_L),
				KeySpec.of(";", GLFW.GLFW_KEY_SEMICOLON),
				KeySpec.of("'", GLFW.GLFW_KEY_APOSTROPHE),
				KeySpec.wide("Enter", 2.25F, GLFW.GLFW_KEY_ENTER)
			),
			List.of(
				KeySpec.wide("Shift", 2.25F, GLFW.GLFW_KEY_LEFT_SHIFT),
				KeySpec.of("Z", GLFW.GLFW_KEY_Z),
				KeySpec.of("X", GLFW.GLFW_KEY_X),
				KeySpec.of("C", GLFW.GLFW_KEY_C),
				KeySpec.of("V", GLFW.GLFW_KEY_V),
				KeySpec.of("B", GLFW.GLFW_KEY_B),
				KeySpec.of("N", GLFW.GLFW_KEY_N),
				KeySpec.of("M", GLFW.GLFW_KEY_M),
				KeySpec.of(",", GLFW.GLFW_KEY_COMMA),
				KeySpec.of(".", GLFW.GLFW_KEY_PERIOD),
				KeySpec.of("/", GLFW.GLFW_KEY_SLASH),
				KeySpec.wide("Shift", 2.75F, GLFW.GLFW_KEY_RIGHT_SHIFT)
			),
			List.of(
				KeySpec.wide("Ctrl", 1.25F, GLFW.GLFW_KEY_LEFT_CONTROL),
				KeySpec.wide("Win", 1.25F, GLFW.GLFW_KEY_LEFT_SUPER),
				KeySpec.wide("Alt", 1.25F, GLFW.GLFW_KEY_LEFT_ALT),
				KeySpec.wide("", 6.25F, GLFW.GLFW_KEY_SPACE),
				KeySpec.wide("Alt", 1.25F, GLFW.GLFW_KEY_RIGHT_ALT),
				KeySpec.wide("Fn", 1.25F, -1),
				KeySpec.wide("Menu", 1.25F, GLFW.GLFW_KEY_MENU),
				KeySpec.wide("Ctrl", 1.25F, GLFW.GLFW_KEY_RIGHT_CONTROL)
			)
		);
	}

	private static List<List<KeySpec>> buildSmall() {
		return List.of(
			List.of(
				KeySpec.of("Esc", GLFW.GLFW_KEY_ESCAPE),
				KeySpec.of("1", GLFW.GLFW_KEY_1),
				KeySpec.of("2", GLFW.GLFW_KEY_2),
				KeySpec.of("3", GLFW.GLFW_KEY_3),
				KeySpec.of("4", GLFW.GLFW_KEY_4),
				KeySpec.of("5", GLFW.GLFW_KEY_5)
			),
			List.of(
				KeySpec.of("Tab", GLFW.GLFW_KEY_TAB),
				KeySpec.of("Q", GLFW.GLFW_KEY_Q),
				KeySpec.of("W", GLFW.GLFW_KEY_W),
				KeySpec.of("E", GLFW.GLFW_KEY_E),
				KeySpec.of("R", GLFW.GLFW_KEY_R),
				KeySpec.of("T", GLFW.GLFW_KEY_T)
			),
			List.of(
				KeySpec.of("Caps", GLFW.GLFW_KEY_CAPS_LOCK),
				KeySpec.of("A", GLFW.GLFW_KEY_A),
				KeySpec.of("S", GLFW.GLFW_KEY_S),
				KeySpec.of("D", GLFW.GLFW_KEY_D),
				KeySpec.of("F", GLFW.GLFW_KEY_F),
				KeySpec.of("G", GLFW.GLFW_KEY_G)
			),
			List.of(
				KeySpec.of("Shift", GLFW.GLFW_KEY_LEFT_SHIFT),
				KeySpec.of("Z", GLFW.GLFW_KEY_Z),
				KeySpec.of("X", GLFW.GLFW_KEY_X),
				KeySpec.of("C", GLFW.GLFW_KEY_C),
				KeySpec.of("V", GLFW.GLFW_KEY_V),
				KeySpec.of("B", GLFW.GLFW_KEY_B)
			),
			List.of(
				KeySpec.of("Ctrl", GLFW.GLFW_KEY_LEFT_CONTROL),
				KeySpec.of("Fn", -1),
				KeySpec.wide("", 4.0F, GLFW.GLFW_KEY_SPACE)
			)
		);
	}
}
