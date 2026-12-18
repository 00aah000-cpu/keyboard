package com.eightsjj.keyboard;

import com.eightsjj.keyboard.config.KeyboardConfig;
import com.eightsjj.keyboard.gui.KeyboardMenuScreen;
import com.eightsjj.keyboard.keystrokes.KeystrokesRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class KeyboardMod implements ClientModInitializer {
	public static final String MOD_ID = "keyboard";
	public static final String NAME = "Keyboard";
	public static final String VERSION = "1.0.0";
	public static final String AUTHOR = "eightsjj";

	private static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		KeyboardConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "keyboard"));
		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.keyboard.open_menu",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_K,
			category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.consumeClick()) {
				if (client.screen == null) {
					client.setScreen(new KeyboardMenuScreen());
				}
			}
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> KeyboardConfig.save());

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "keystrokes"), (graphics, tickCounter) -> {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.player == null || minecraft.options.hideGui) {
				return;
			}

			KeystrokesRenderer.renderHud(graphics, minecraft);
		});
	}

	public static String getMenuKeyName() {
		if (openMenuKey == null) {
			return "K";
		}

		return openMenuKey.getTranslatedKeyMessage().getString();
	}
}
