package com.eightsjj.keyboard.keystrokes;

import com.eightsjj.keyboard.config.KeyboardConfig;
import com.eightsjj.keyboard.gui.Ui;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/**
 * Draws the keyboard + mouse keystrokes widget. Used both on the in-game HUD and
 * as the live, draggable preview inside the settings menu.
 */
public final class KeystrokesRenderer {
	private static final int KEY_FILL = 0xF014161B;
	private static final int KEY_BORDER = 0xFFDDE1E7;
	private static final int KEY_TEXT = 0xFFFFFFFF;
	private static final float KEY_TEXT_SCALE = 0.72F;

	private KeystrokesRenderer() {
	}

	public static int baseWidth() {
		boolean keyboard = KeyboardConfig.showKeyboard;
		boolean mouse = KeyboardConfig.showMouse;
		int width = 0;

		if (keyboard) {
			width += KeyLayouts.keyboardWidth(KeyboardConfig.layout);
		}

		if (mouse) {
			if (width > 0) {
				width += KeyLayouts.MOUSE_GAP;
			}

			width += KeyLayouts.MOUSE_W;
		}

		return width;
	}

	public static int baseHeight() {
		if (KeyboardConfig.showKeyboard) {
			return KeyLayouts.KEYBOARD_HEIGHT;
		}

		if (KeyboardConfig.showMouse) {
			return KeyLayouts.MOUSE_H;
		}

		return 0;
	}

	public static float scaledWidth() {
		return baseWidth() * KeyboardConfig.scale;
	}

	public static float scaledHeight() {
		return baseHeight() * KeyboardConfig.scale;
	}

	/**
	 * GUI-space bounds of the overlay at its saved position: {left, top, width, height}.
	 * Width and height are zero when both keyboard and mouse are hidden.
	 */
	public static float[] bounds(int screenWidth, int screenHeight) {
		float width = scaledWidth();
		float height = scaledHeight();
		if (width <= 0.0F || height <= 0.0F) {
			return new float[]{0.0F, 0.0F, 0.0F, 0.0F};
		}

		float maxLeft = Math.max(0.0F, screenWidth - width);
		float maxTop = Math.max(0.0F, screenHeight - height);
		float left = Math.max(0.0F, Math.min(maxLeft, Math.round(KeyboardConfig.posX * maxLeft)));
		float top = Math.max(0.0F, Math.min(maxTop, Math.round(KeyboardConfig.posY * maxTop)));
		return new float[]{left, top, width, height};
	}

	public static void renderHud(GuiGraphics graphics, Minecraft minecraft) {
		if (scaledWidth() <= 0.0F || scaledHeight() <= 0.0F) {
			return;
		}

		float[] bounds = bounds(graphics.guiWidth(), graphics.guiHeight());
		renderAt(graphics, bounds[0], bounds[1], minecraft);
	}

	/** Renders the widget with its top-left corner at (left, top) in current GUI coordinates. */
	public static void renderAt(GuiGraphics graphics, float left, float top, Minecraft minecraft) {
		int baseWidth = baseWidth();
		int baseHeight = baseHeight();
		if (baseWidth <= 0 || baseHeight <= 0) {
			return;
		}

		int accent = KeyboardConfig.accent();
		graphics.pose().pushMatrix();
		graphics.pose().translate(left, top);
		graphics.pose().scale(KeyboardConfig.scale, KeyboardConfig.scale);

		if (KeyboardConfig.showBackdrop) {
			Ui.roundedPanel(graphics, -4, -4, baseWidth + 8, baseHeight + 8, 5, 0x9910141A, 0x66DDE1E7);
		}

		int mouseX = 0;
		int mouseY = 0;
		if (KeyboardConfig.showKeyboard) {
			drawKeyboard(graphics, minecraft, 0, 0, accent);
			mouseX = KeyLayouts.keyboardWidth(KeyboardConfig.layout) + KeyLayouts.MOUSE_GAP;
			mouseY = KeyLayouts.MOUSE_TOP;
		}

		if (KeyboardConfig.showMouse) {
			drawMouse(graphics, minecraft, mouseX, mouseY, accent);
		}

		graphics.pose().popMatrix();
	}

	private static void drawKeyboard(GuiGraphics graphics, Minecraft minecraft, int originX, int originY, int accent) {
		List<List<KeySpec>> rows = KeyLayouts.rows(KeyboardConfig.layout);
		int y = originY;

		for (List<KeySpec> row : rows) {
			float cursor = 0.0F;

			for (KeySpec key : row) {
				int x0 = originX + Math.round(cursor * KeyLayouts.UNIT);
				int x1 = originX + Math.round((cursor + key.units()) * KeyLayouts.UNIT) - KeyLayouts.GAP;
				int width = x1 - x0;
				boolean pressed = key.code() >= 0 && InputConstants.isKeyDown(minecraft.getWindow(), key.code());
				drawKey(graphics, minecraft.font, x0, y, width, KeyLayouts.KEY_H, key.label(), pressed, accent);
				cursor += key.units();
			}

			y += KeyLayouts.KEY_H + KeyLayouts.ROW_GAP;
		}
	}

	private static void drawKey(
		GuiGraphics graphics,
		Font font,
		int x,
		int y,
		int width,
		int height,
		String label,
		boolean pressed,
		int accent
	) {
		int fill = pressed ? accent : KEY_FILL;
		int border = pressed ? Ui.mix(accent, 0xFFFFFFFF, 0.35F) : KEY_BORDER;
		Ui.roundedPanel(graphics, x, y, width, height, 2, fill, border);

		if (label.isEmpty()) {
			return;
		}

		int textWidth = font.width(label);
		if (textWidth <= 0) {
			return;
		}

		float textScale = Math.min(KEY_TEXT_SCALE, Math.max(0.22F, (width - 2.0F) / textWidth));
		float textX = x + (width - textWidth * textScale) / 2.0F;
		float textY = y + (height - 8.0F * textScale) / 2.0F - 0.3F;
		graphics.pose().pushMatrix();
		graphics.pose().translate(textX, textY);
		graphics.pose().scale(textScale, textScale);
		graphics.drawString(font, label, 0, 0, KEY_TEXT, false);
		graphics.pose().popMatrix();
	}

	private static void drawMouse(GuiGraphics graphics, Minecraft minecraft, int ox, int oy, int accent) {
		long window = minecraft.getWindow().handle();
		boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		boolean right = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
		boolean middle = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
		int width = KeyLayouts.MOUSE_W;
		int height = KeyLayouts.MOUSE_H;

		for (int ly = 0; ly < height; ly++) {
			int runStart = -1;
			int runColor = 0;

			for (int lx = 0; lx <= width; lx++) {
				int color = lx < width ? mousePixel(lx, ly, width, height, left, right, accent) : 0;

				if (color != 0) {
					if (runStart < 0) {
						runStart = lx;
						runColor = color;
					} else if (color != runColor) {
						graphics.fill(ox + runStart, oy + ly, ox + lx, oy + ly + 1, runColor);
						runStart = lx;
						runColor = color;
					}
				} else if (runStart >= 0) {
					graphics.fill(ox + runStart, oy + ly, ox + lx, oy + ly + 1, runColor);
					runStart = -1;
				}
			}
		}

		int wheelX = ox + width / 2 - 2;
		int wheelY = oy + 5;
		Ui.roundedPanel(graphics, wheelX, wheelY, 4, 17, 2, middle ? accent : 0xFF262B34, KEY_BORDER);
	}

	private static int mousePixel(int lx, int ly, int width, int height, boolean left, boolean right, int accent) {
		float px = lx + 0.5F;
		float py = ly + 0.5F;
		float cx = width / 2.0F;
		float radius = (width - 2) / 2.0F;
		float capTop = radius;
		float capBottom = height - radius;

		if (!inCapsule(px, py, cx, capTop, capBottom, radius)) {
			return 0;
		}

		if (!inCapsule(px, py, cx, capTop, capBottom, radius - 1.0F)) {
			return KEY_BORDER;
		}

		if (ly <= 18) {
			if (lx < 9) {
				return left ? accent : KEY_FILL;
			}

			if (lx == 9) {
				return KEY_BORDER;
			}

			if (lx <= 13) {
				return KEY_FILL;
			}

			if (lx == 14) {
				return KEY_BORDER;
			}

			return right ? accent : KEY_FILL;
		}

		if (ly == 19) {
			return KEY_BORDER;
		}

		return KEY_FILL;
	}

	private static boolean inCapsule(float px, float py, float cx, float capTop, float capBottom, float radius) {
		if (px < cx - radius || px > cx + radius) {
			return false;
		}

		if (py < capTop) {
			float dx = px - cx;
			float dy = py - capTop;
			return dx * dx + dy * dy <= radius * radius;
		}

		if (py > capBottom) {
			float dx = px - cx;
			float dy = py - capBottom;
			return dx * dx + dy * dy <= radius * radius;
		}

		return true;
	}
}
