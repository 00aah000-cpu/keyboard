package com.eightsjj.keyboard.gui;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Small drawing helpers and the shared palette for the Keyboard menu and overlay.
 */
public final class Ui {
	public static final int TEXT = 0xFFF2F5FA;
	public static final int MUTED = 0xFF8A94A8;
	public static final int PANEL = 0xF40B0F17;
	public static final int PANEL_BORDER = 0xFF2A3242;
	public static final int CARD = 0xFF131923;
	public static final int CARD_HOVER = 0xFF1A2330;
	public static final int LINE = 0xFF222B3A;
	public static final int TRACK = 0xFF1D2532;
	public static final int ROSE = 0xFFFF6B81;

	private Ui() {
	}

	public static int withAlpha(int color, int alpha) {
		int safeAlpha = Math.max(0, Math.min(255, alpha));
		return (color & 0x00FFFFFF) | (safeAlpha << 24);
	}

	public static int mix(int first, int second, float amount) {
		float t = Math.max(0.0F, Math.min(1.0F, amount));
		int a = (int)(((first >>> 24) & 0xFF) * (1.0F - t) + ((second >>> 24) & 0xFF) * t);
		int r = (int)(((first >>> 16) & 0xFF) * (1.0F - t) + ((second >>> 16) & 0xFF) * t);
		int g = (int)(((first >>> 8) & 0xFF) * (1.0F - t) + ((second >>> 8) & 0xFF) * t);
		int b = (int)((first & 0xFF) * (1.0F - t) + (second & 0xFF) * t);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	/**
	 * Fills a rounded rectangle by drawing one horizontal scanline per row with a
	 * pixel-circle corner cut. Works with any (including negative) coordinates.
	 */
	public static void roundedFill(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color) {
		if (width <= 0 || height <= 0) {
			return;
		}

		int r = Math.min(radius, Math.min(width / 2, height / 2));

		for (int row = 0; row < height; row++) {
			int inset = 0;
			if (r > 0 && row < r) {
				inset = cornerInset(r, row);
			} else if (r > 0 && row >= height - r) {
				inset = cornerInset(r, height - 1 - row);
			}

			inset = Math.min(inset, width / 2);
			int x1 = x + inset;
			int x2 = x + width - inset;
			if (x2 > x1) {
				graphics.fill(x1, y + row, x2, y + row + 1, color);
			}
		}
	}

	/** Rounded rectangle with a 1px border. */
	public static void roundedPanel(GuiGraphics graphics, int x, int y, int width, int height, int radius, int fill, int border) {
		if (width <= 0 || height <= 0) {
			return;
		}

		if (border == 0 || width <= 2 || height <= 2) {
			roundedFill(graphics, x, y, width, height, radius, border == 0 ? fill : border);
			if (border != 0 && width > 2 && height > 2) {
				roundedFill(graphics, x + 1, y + 1, width - 2, height - 2, Math.max(0, radius - 1), fill);
			}
			return;
		}

		roundedFill(graphics, x, y, width, height, radius, border);
		roundedFill(graphics, x + 1, y + 1, width - 2, height - 2, Math.max(0, radius - 1), fill);
	}

	/** Draws only the 1px rounded outline of the given rectangle. */
	public static void roundedBorder(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color) {
		if (width < 3 || height < 3) {
			return;
		}

		int r = Math.min(radius, Math.min(width / 2, height / 2));

		for (int row = 0; row < height; row++) {
			int inset = 0;
			if (r > 0 && row < r) {
				inset = cornerInset(r, row);
			} else if (r > 0 && row >= height - r) {
				inset = cornerInset(r, height - 1 - row);
			}

			inset = Math.min(inset, width / 2 - 1);
			if (row == 0 || row == height - 1) {
				graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
			} else {
				graphics.fill(x + inset, y + row, x + inset + 1, y + row + 1, color);
				graphics.fill(x + width - 1 - inset, y + row, x + width - inset, y + row + 1, color);
			}
		}
	}

	/** Small iOS-style toggle switch. */
	public static void switchControl(GuiGraphics graphics, int x, int y, int width, int height, boolean on, int accent) {
		int radius = Math.max(1, height / 2);
		int track = on ? mix(accent, 0xFF0B0F17, 0.25F) : 0xFF242D3C;
		roundedFill(graphics, x, y, width, height, radius, track);
		if (on) {
			roundedFill(graphics, x + 1, y + 1, width - 2, height - 2, Math.max(1, radius - 1), withAlpha(accent, 150));
		}

		int knob = height - 4;
		int knobX = on ? x + width - knob - 2 : x + 2;
		int knobY = y + 2;
		roundedFill(graphics, knobX, knobY, knob, knob, Math.max(1, knob / 2), on ? 0xFFFFFFFF : 0xFF8792A6);
	}

	private static int cornerInset(int radius, int rowFromEdge) {
		double dy = radius - (rowFromEdge + 0.5);
		double inside = radius * radius - dy * dy;
		double cut = radius - Math.sqrt(Math.max(0.0, inside)) - 0.5;
		return Math.max(0, (int)Math.ceil(cut));
	}
}
