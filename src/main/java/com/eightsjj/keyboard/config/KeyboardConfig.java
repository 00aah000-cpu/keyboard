package com.eightsjj.keyboard.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * All settings for the Keyboard mod, stored in {@code config/keyboard.json}.
 */
public final class KeyboardConfig {
	public enum Layout {
		FULL("Full"),
		SMALL("Small");

		private final String label;

		Layout(String label) {
			this.label = label;
		}

		public String label() {
			return this.label;
		}
	}

	public static final int DEFAULT_ACCENT = 0xFF2E6BFF;
	public static final float MIN_SCALE = 0.5F;
	public static final float MAX_SCALE = 1.6F;
	public static final float DEFAULT_SCALE = 1.0F;
	public static final float DEFAULT_POS_X = 0.015F;
	public static final float DEFAULT_POS_Y = 0.72F;

	/** Preset click colors shown in the menu. */
	public static final int[] SWATCHES = {
		0xFF2E6BFF, 0xFF22D3EE, 0xFF2DD4BF, 0xFF34D399, 0xFFA3E635, 0xFFFACC15,
		0xFFFB923C, 0xFFF43F5E, 0xFFE879F9, 0xFFA78BFA, 0xFFF4F4F5
	};

	private static final Logger LOGGER = LoggerFactory.getLogger("Keyboard");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("keyboard.json");

	public static Layout layout = Layout.FULL;
	public static int accentColor = DEFAULT_ACCENT;
	public static boolean rainbow = false;
	public static float scale = DEFAULT_SCALE;
	public static boolean showKeyboard = true;
	public static boolean showMouse = true;
	public static boolean showBackdrop = false;
	public static float posX = DEFAULT_POS_X;
	public static float posY = DEFAULT_POS_Y;

	private KeyboardConfig() {
	}

	/** Current click color; animates through hues while Rainbow is enabled. */
	public static int accent() {
		if (rainbow) {
			float hue = (System.currentTimeMillis() % 6000L) / 6000.0F;
			return hsv(hue, 0.72F, 1.0F);
		}

		return accentColor;
	}

	public static int hsv(float hue, float saturation, float value) {
		float h = (hue - (float)Math.floor(hue)) * 6.0F;
		int sector = (int)h % 6;
		float f = h - (float)Math.floor(h);
		float p = value * (1.0F - saturation);
		float q = value * (1.0F - saturation * f);
		float t = value * (1.0F - saturation * (1.0F - f));
		float r;
		float g;
		float b;

		switch (sector) {
			case 0 -> {
				r = value;
				g = t;
				b = p;
			}
			case 1 -> {
				r = q;
				g = value;
				b = p;
			}
			case 2 -> {
				r = p;
				g = value;
				b = t;
			}
			case 3 -> {
				r = p;
				g = q;
				b = value;
			}
			case 4 -> {
				r = t;
				g = p;
				b = value;
			}
			default -> {
				r = value;
				g = p;
				b = q;
			}
		}

		return 0xFF000000 | (Math.round(r * 255.0F) << 16) | (Math.round(g * 255.0F) << 8) | Math.round(b * 255.0F);
	}

	public static int red() {
		return (accentColor >> 16) & 0xFF;
	}

	public static int green() {
		return (accentColor >> 8) & 0xFF;
	}

	public static int blue() {
		return accentColor & 0xFF;
	}

	public static void setRgb(int r, int g, int b) {
		accentColor = 0xFF000000 | (clamp255(r) << 16) | (clamp255(g) << 8) | clamp255(b);
	}

	public static void resetPosition() {
		posX = DEFAULT_POS_X;
		posY = DEFAULT_POS_Y;
	}

	public static void resetAll() {
		layout = Layout.FULL;
		accentColor = DEFAULT_ACCENT;
		rainbow = false;
		scale = DEFAULT_SCALE;
		showKeyboard = true;
		showMouse = true;
		showBackdrop = false;
		resetPosition();
		save();
	}

	public static float clamp01(float value) {
		return Math.max(0.0F, Math.min(1.0F, value));
	}

	public static float clampScale(float value) {
		return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
	}

	public static void load() {
		try {
			if (!Files.exists(PATH)) {
				return;
			}

			JsonElement parsed = JsonParser.parseString(Files.readString(PATH));
			if (!parsed.isJsonObject()) {
				LOGGER.warn("Ignoring keyboard.json: root is not an object.");
				return;
			}

			JsonObject root = parsed.getAsJsonObject();

			String layoutName = readString(root, "layout", layout.name());
			try {
				layout = Layout.valueOf(layoutName.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException exception) {
				layout = Layout.FULL;
			}

			String hex = readString(root, "accentColor", String.format(Locale.ROOT, "#%06X", accentColor & 0xFFFFFF));
			int parsedAccent = parseHexColor(hex);
			if (parsedAccent != 0) {
				accentColor = parsedAccent;
			}

			rainbow = readBoolean(root, "rainbow", rainbow);
			scale = clampScale(readFloat(root, "scale", scale));
			showKeyboard = readBoolean(root, "showKeyboard", showKeyboard);
			showMouse = readBoolean(root, "showMouse", showMouse);
			showBackdrop = readBoolean(root, "showBackdrop", showBackdrop);
			posX = clamp01(readFloat(root, "posX", posX));
			posY = clamp01(readFloat(root, "posY", posY));
			LOGGER.info("Loaded Keyboard config from {}", PATH);
		} catch (Exception exception) {
			LOGGER.warn("Could not load keyboard.json; using defaults.", exception);
		}
	}

	public static void save() {
		try {
			JsonObject root = new JsonObject();
			root.addProperty("layout", layout.name());
			root.addProperty("accentColor", String.format(Locale.ROOT, "#%06X", accentColor & 0xFFFFFF));
			root.addProperty("rainbow", rainbow);
			root.addProperty("scale", Math.round(scale * 1000.0F) / 1000.0F);
			root.addProperty("showKeyboard", showKeyboard);
			root.addProperty("showMouse", showMouse);
			root.addProperty("showBackdrop", showBackdrop);
			root.addProperty("posX", Math.round(posX * 10000.0F) / 10000.0F);
			root.addProperty("posY", Math.round(posY * 10000.0F) / 10000.0F);

			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(root));
		} catch (Exception exception) {
			LOGGER.warn("Could not save keyboard.json.", exception);
		}
	}

	private static int parseHexColor(String value) {
		try {
			String cleaned = value.trim();
			if (cleaned.startsWith("#")) {
				cleaned = cleaned.substring(1);
			} else if (cleaned.startsWith("0x") || cleaned.startsWith("0X")) {
				cleaned = cleaned.substring(2);
			}

			return 0xFF000000 | (Integer.parseInt(cleaned, 16) & 0xFFFFFF);
		} catch (Exception exception) {
			return 0;
		}
	}

	private static int clamp255(int value) {
		return Math.max(0, Math.min(255, value));
	}

	private static String readString(JsonObject root, String key, String fallback) {
		try {
			JsonElement element = root.get(key);
			return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
		} catch (Exception exception) {
			return fallback;
		}
	}

	private static boolean readBoolean(JsonObject root, String key, boolean fallback) {
		try {
			JsonElement element = root.get(key);
			return element != null && element.isJsonPrimitive() ? element.getAsBoolean() : fallback;
		} catch (Exception exception) {
			return fallback;
		}
	}

	private static float readFloat(JsonObject root, String key, float fallback) {
		try {
			JsonElement element = root.get(key);
			return element != null && element.isJsonPrimitive() ? element.getAsFloat() : fallback;
		} catch (Exception exception) {
			return fallback;
		}
	}
}
