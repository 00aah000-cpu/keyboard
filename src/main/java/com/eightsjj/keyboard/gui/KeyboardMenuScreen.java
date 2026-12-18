package com.eightsjj.keyboard.gui;

import com.eightsjj.keyboard.KeyboardMod;
import com.eightsjj.keyboard.config.KeyboardConfig;
import com.eightsjj.keyboard.config.KeyboardConfig.Layout;
import com.eightsjj.keyboard.keystrokes.KeystrokesRenderer;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

/**
 * Keyboard settings and placement menu. The overlay preview is drawn on top of
 * the panel at its real in-game position and can be dragged anywhere on screen.
 */
public class KeyboardMenuScreen extends Screen {
	private static final int HEADER_H = 28;
	private static final int FOOTER_H = 30;

	private int panelX;
	private int panelY;
	private int panelW;
	private int panelH;
	private int headerLineY;
	private int footerY;
	private int contentX;
	private int contentY;
	private int contentW;
	private int contentH;
	private int leftX;
	private int leftW;
	private int rightX;
	private int rightW;

	// Left column controls
	private int segX;
	private int segY;
	private int segW;
	private int segH;
	private int segHalf;
	private int colorHeadingY;
	private final int[] swatchX = new int[KeyboardConfig.SWATCHES.length];
	private int swatchY;
	private int swatchSize;
	private int rgbX;
	private int rgbW;
	private int rgbH;
	private final int[] rgbY = new int[3];
	private int sizeLabelY;
	private int sizeSliderX;
	private int sizeSliderY;
	private int sizeSliderW;
	private int sizeSliderH;
	private final int[] toggleX = new int[4];
	private final int[] toggleY = new int[4];
	private int toggleW;
	private int toggleH;

	// Right column controls
	private int rightHeadingY;
	private int hintY;
	private List<FormattedCharSequence> hintLines = List.of();
	private int cornerLabelY;
	private final int[] cornerX = new int[4];
	private final int[] cornerY = new int[4];
	private int cornerW;
	private int cornerH;
	private int resetPosX;
	private int resetPosY;
	private int resetPosW;
	private int resetPosH;
	private int infoBoxX;
	private int infoBoxY;
	private int infoBoxW;
	private int infoBoxH;

	// Footer buttons
	private int resetAllX;
	private int resetAllY;
	private int resetAllW;
	private int resetAllH;
	private int doneX;
	private int doneY;
	private int doneW;
	private int doneH;

	// Interaction state
	private boolean draggingPreview;
	private float dragOffsetX;
	private float dragOffsetY;
	private int activeSlider = -1;

	public KeyboardMenuScreen() {
		super(Component.literal("Keyboard"));
	}

	@Override
	protected void init() {
		this.panelW = Math.min(452, Math.max(280, this.width - 12));
		this.panelH = Math.min(248, Math.max(200, this.height - 8));
		this.panelX = (this.width - this.panelW) / 2;
		this.panelY = (this.height - this.panelH) / 2;
		this.headerLineY = this.panelY + HEADER_H;
		this.footerY = this.panelY + this.panelH - FOOTER_H;
		this.contentX = this.panelX + 14;
		this.contentY = this.panelY + HEADER_H + 10;
		this.contentW = this.panelW - 28;
		this.contentH = Math.max(0, this.footerY - 6 - this.contentY);
		int columnGap = 12;
		this.leftW = (int)((this.contentW - columnGap) * 0.57F);
		this.leftX = this.contentX;
		this.rightX = this.contentX + this.leftW + columnGap;
		int rightWLocal = this.contentW - this.leftW - columnGap;

		// ----- Left column -----
		int y = this.contentY;
		this.segH = 16;
		this.segW = Math.min(108, this.leftW);
		this.segHalf = this.segW / 2;
		this.segX = this.leftX + this.leftW - this.segW;
		this.segY = y;
		y += this.segH + 8;

		this.colorHeadingY = y;
		y += 12;

		int swatchCount = KeyboardConfig.SWATCHES.length;
		int swatchGap = 3;
		this.swatchSize = Math.max(8, Math.min(11, (this.leftW - (swatchCount - 1) * swatchGap) / swatchCount));
		int swatchTotal = swatchCount * this.swatchSize + (swatchCount - 1) * swatchGap;
		int swatchStart = this.leftX + Math.max(0, (this.leftW - swatchTotal) / 2);
		this.swatchY = y;
		for (int i = 0; i < swatchCount; i++) {
			this.swatchX[i] = swatchStart + i * (this.swatchSize + swatchGap);
		}
		y += this.swatchSize + 8;

		this.rgbH = 10;
		this.rgbX = this.leftX + 12;
		this.rgbW = Math.max(20, this.leftW - 12 - 26);
		for (int c = 0; c < 3; c++) {
			this.rgbY[c] = y + c * 12;
		}
		y += 3 * 12 + 7;

		this.sizeLabelY = y;
		this.sizeSliderX = this.leftX;
		this.sizeSliderY = y + 13;
		this.sizeSliderW = this.leftW;
		this.sizeSliderH = 10;
		y += 13 + this.sizeSliderH + 8;

		int cellGap = 6;
		this.toggleW = (this.leftW - cellGap) / 2;
		this.toggleH = 17;
		for (int i = 0; i < 4; i++) {
			this.toggleX[i] = this.leftX + (i % 2) * (this.toggleW + cellGap);
			this.toggleY[i] = y + (i / 2) * (this.toggleH + 4);
		}

		// ----- Right column -----
		y = this.contentY;
		this.rightHeadingY = y;
		y += 12;
		this.hintY = y;
		this.hintLines = this.font.split(
			Component.literal("Drag the preview anywhere on the screen to place the overlay where you want it."),
			rightWLocal
		);
		y += Math.min(3, this.hintLines.size()) * 9 + 6;
		this.cornerLabelY = y;
		y += 11;
		this.cornerW = (rightWLocal - 4) / 2;
		this.cornerH = 16;
		for (int i = 0; i < 4; i++) {
			this.cornerX[i] = this.rightX + (i % 2) * (this.cornerW + 4);
			this.cornerY[i] = y + (i / 2) * (this.cornerH + 4);
		}
		y += 2 * this.cornerH + 4 + 6;
		this.resetPosX = this.rightX;
		this.resetPosY = y;
		this.resetPosW = rightWLocal;
		this.resetPosH = 16;
		y += this.resetPosH + 8;
		this.infoBoxX = this.rightX;
		this.infoBoxY = y;
		this.infoBoxW = rightWLocal;
		this.infoBoxH = Math.max(40, this.footerY - 6 - y);

		// ----- Footer -----
		this.resetAllW = 60;
		this.resetAllH = 18;
		this.doneW = 48;
		this.doneH = 18;
		int buttonY = this.footerY + (FOOTER_H - 18) / 2;
		this.doneX = this.panelX + this.panelW - 14 - this.doneW;
		this.doneY = buttonY;
		this.resetAllX = this.doneX - 6 - this.resetAllW;
		this.resetAllY = buttonY;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		int accent = KeyboardConfig.accent();
		drawBackdrop(graphics, accent);
		drawPanel(graphics, accent);
		drawHeader(graphics, accent);
		drawLeftColumn(graphics, accent, mouseX, mouseY);
		drawRightColumn(graphics, accent, mouseX, mouseY);
		drawFooter(graphics, accent, mouseX, mouseY);
		drawPreview(graphics, accent, mouseX, mouseY);
	}

	private void drawBackdrop(GuiGraphics graphics, int accent) {
		graphics.fillGradient(0, 0, this.width, this.height, 0xF0060810, 0xF00B0F18);
		graphics.fillGradient(0, 0, this.width, 90, Ui.withAlpha(accent, 22), 0x00000000);
		graphics.fillGradient(0, this.height - 90, this.width, this.height, 0x00000000, Ui.withAlpha(accent, 14));

		for (int x = 0; x < this.width; x += 48) {
			graphics.fill(x, 0, x + 1, this.height, 0x08FFFFFF);
		}

		for (int y = 0; y < this.height; y += 48) {
			graphics.fill(0, y, this.width, y + 1, 0x08FFFFFF);
		}
	}

	private void drawPanel(GuiGraphics graphics, int accent) {
		Ui.roundedFill(graphics, this.panelX + 4, this.panelY + 5, this.panelW, this.panelH, 6, 0x50000000);
		Ui.roundedPanel(graphics, this.panelX, this.panelY, this.panelW, this.panelH, 6, Ui.PANEL, Ui.PANEL_BORDER);
		graphics.fillGradient(
			this.panelX + 2,
			this.panelY + 2,
			this.panelX + this.panelW - 2,
			this.headerLineY,
			Ui.withAlpha(accent, 18),
			0x00000000
		);
		graphics.fill(this.panelX + 3, this.panelY + 1, this.panelX + this.panelW - 3, this.panelY + 2, accent);
		graphics.fill(this.panelX + 14, this.headerLineY, this.panelX + this.panelW - 14, this.headerLineY + 1, Ui.LINE);
		graphics.fill(this.panelX + 14, this.headerLineY, this.panelX + 14 + 40, this.headerLineY + 1, accent);
		graphics.fill(this.panelX + 14, this.footerY, this.panelX + this.panelW - 14, this.footerY + 1, Ui.LINE);
	}

	private void drawHeader(GuiGraphics graphics, int accent) {
		int logoSize = 16;
		int logoX = this.panelX + 14;
		int logoY = this.panelY + 6;
		Ui.roundedPanel(graphics, logoX, logoY, logoSize, logoSize, 3, 0xFF0A0E16, Ui.withAlpha(accent, 170));
		graphics.drawCenteredString(
			this.font,
			Component.literal("K").withStyle(ChatFormatting.BOLD),
			logoX + logoSize / 2,
			logoY + 4,
			accent
		);

		int titleX = logoX + logoSize + 8;
		graphics.drawString(
			this.font,
			Component.literal("KEYBOARD").withStyle(ChatFormatting.BOLD),
			titleX,
			this.panelY + 5,
			Ui.TEXT,
			true
		);
		graphics.drawString(this.font, "made by " + KeyboardMod.AUTHOR, titleX, this.panelY + 15, Ui.MUTED, false);

		String version = "v" + KeyboardMod.VERSION;
		int versionW = Math.max(34, this.font.width(version) + 12);
		int versionX = this.panelX + this.panelW - 14 - versionW;
		int versionY = this.panelY + 7;
		Ui.roundedBorder(graphics, versionX, versionY, versionW, 14, 4, Ui.withAlpha(accent, 110));
		graphics.drawCenteredString(this.font, version, versionX + versionW / 2, versionY + 3, accent);
	}

	private void drawLeftColumn(GuiGraphics graphics, int accent, int mouseX, int mouseY) {
		// Layout selector
		graphics.drawString(this.font, "Layout", this.leftX, this.segY + 4, Ui.TEXT, false);
		Ui.roundedPanel(graphics, this.segX, this.segY, this.segW, this.segH, 4, 0xFF0C1119, Ui.LINE);
		boolean full = KeyboardConfig.layout == Layout.FULL;
		int rightHalfW = this.segW - this.segHalf;
		boolean hoverFull = isInside(mouseX, mouseY, this.segX, this.segY, this.segHalf, this.segH);
		boolean hoverSmall = isInside(mouseX, mouseY, this.segX + this.segHalf, this.segY, rightHalfW, this.segH);
		drawSegment(graphics, this.segX + 1, this.segY + 1, this.segHalf - 1, this.segH - 2, Layout.FULL.label(), full, hoverFull, accent);
		drawSegment(
			graphics,
			this.segX + this.segHalf,
			this.segY + 1,
			rightHalfW - 1,
			this.segH - 2,
			Layout.SMALL.label(),
			!full,
			hoverSmall,
			accent
		);

		// Click color
		graphics.drawString(this.font, "Click color", this.leftX, this.colorHeadingY, Ui.TEXT, false);
		String colorLabel = KeyboardConfig.rainbow
			? "RAINBOW"
			: String.format(Locale.ROOT, "#%06X", KeyboardConfig.accentColor & 0xFFFFFF);
		graphics.drawString(
			this.font,
			colorLabel,
			this.leftX + this.leftW - this.font.width(colorLabel),
			this.colorHeadingY + 1,
			KeyboardConfig.rainbow ? accent : Ui.MUTED,
			false
		);

		for (int i = 0; i < KeyboardConfig.SWATCHES.length; i++) {
			int sx = this.swatchX[i];
			int sy = this.swatchY;
			int sw = this.swatchSize;
			boolean selected = !KeyboardConfig.rainbow
				&& (KeyboardConfig.accentColor & 0xFFFFFF) == (KeyboardConfig.SWATCHES[i] & 0xFFFFFF);
			boolean hovered = isInside(mouseX, mouseY, sx - 1, sy - 1, sw + 2, sw + 2);
			if (selected) {
				Ui.roundedBorder(graphics, sx - 2, sy - 2, sw + 4, sw + 4, 4, 0xFFFFFFFF);
			} else if (hovered) {
				Ui.roundedBorder(graphics, sx - 1, sy - 1, sw + 2, sw + 2, 3, 0xAAFFFFFF);
			}

			Ui.roundedFill(graphics, sx, sy, sw, sw, 2, KeyboardConfig.SWATCHES[i]);
		}

		int[] channels = {KeyboardConfig.red(), KeyboardConfig.green(), KeyboardConfig.blue()};
		String[] channelLabels = {"R", "G", "B"};
		int[] channelColors = {0xFFFF7A85, 0xFF5EE08A, 0xFF6AA8FF};
		for (int c = 0; c < 3; c++) {
			int ry = this.rgbY[c];
			graphics.drawString(this.font, channelLabels[c], this.leftX, ry + 1, channelColors[c], false);
			boolean active = this.activeSlider == c + 1
				|| isInside(mouseX, mouseY, this.rgbX, ry - 3, this.rgbW, this.rgbH + 6);
			drawSlider(graphics, this.rgbX, ry, this.rgbW, this.rgbH, channels[c] / 255.0F, channelColors[c], active);
			String value = Integer.toString(channels[c]);
			graphics.drawString(
				this.font,
				value,
				this.leftX + this.leftW - this.font.width(value),
				ry + 1,
				Ui.MUTED,
				false
			);
		}

		// Size slider
		graphics.drawString(this.font, "Size", this.leftX, this.sizeLabelY, Ui.TEXT, false);
		String scaleText = String.format(Locale.ROOT, "%.2fx", KeyboardConfig.scale);
		graphics.drawString(
			this.font,
			scaleText,
			this.leftX + this.leftW - this.font.width(scaleText),
			this.sizeLabelY,
			accent,
			false
		);
		float scaleFraction = (KeyboardConfig.scale - KeyboardConfig.MIN_SCALE) / (KeyboardConfig.MAX_SCALE - KeyboardConfig.MIN_SCALE);
		boolean sizeActive = this.activeSlider == 0
			|| isInside(mouseX, mouseY, this.sizeSliderX, this.sizeSliderY - 3, this.sizeSliderW, this.sizeSliderH + 6);
		drawSlider(graphics, this.sizeSliderX, this.sizeSliderY, this.sizeSliderW, this.sizeSliderH, scaleFraction, accent, sizeActive);

		// Toggle cells
		String[] toggleLabels = {"Show keyboard", "Show mouse", "Backdrop", "Rainbow"};
		boolean[] toggleValues = {
			KeyboardConfig.showKeyboard, KeyboardConfig.showMouse, KeyboardConfig.showBackdrop, KeyboardConfig.rainbow
		};
		for (int i = 0; i < 4; i++) {
			int tx = this.toggleX[i];
			int ty = this.toggleY[i];
			boolean hovered = isInside(mouseX, mouseY, tx, ty, this.toggleW, this.toggleH);
			Ui.roundedPanel(
				graphics,
				tx,
				ty,
				this.toggleW,
				this.toggleH,
				3,
				hovered ? Ui.CARD_HOVER : Ui.CARD,
				hovered ? Ui.withAlpha(accent, 110) : Ui.LINE
			);
			int switchW = 22;
			int switchH = 11;
			int switchX = tx + this.toggleW - 6 - switchW;
			int switchY = ty + (this.toggleH - switchH) / 2;
			int labelWidth = Math.max(8, switchX - tx - 11);
			graphics.drawString(
				this.font,
				this.font.plainSubstrByWidth(toggleLabels[i], labelWidth),
				tx + 6,
				ty + (this.toggleH - 8) / 2,
				toggleValues[i] ? Ui.TEXT : 0xFFC3CBD8,
				false
			);
			Ui.switchControl(graphics, switchX, switchY, switchW, switchH, toggleValues[i], accent);
		}
	}

	private void drawSegment(GuiGraphics graphics, int x, int y, int w, int h, String label, boolean active, boolean hovered, int accent) {
		if (active) {
			Ui.roundedFill(graphics, x, y, w, h, 3, accent);
		} else if (hovered) {
			Ui.roundedFill(graphics, x, y, w, h, 3, Ui.CARD_HOVER);
		}

		int color = active ? 0xFF06101C : (hovered ? Ui.TEXT : Ui.MUTED);
		graphics.drawCenteredString(this.font, label, x + w / 2, y + (h - 8) / 2, color);
	}

	private static void drawSlider(GuiGraphics graphics, int x, int y, int width, int height, float fraction, int accent, boolean active) {
		float f = Math.max(0.0F, Math.min(1.0F, fraction));
		int trackH = 4;
		int trackY = y + (height - trackH) / 2;
		Ui.roundedFill(graphics, x, trackY, width, trackH, 2, Ui.TRACK);
		int knobW = 5;
		int knobX = Math.round(x + (width - knobW) * f);
		int fillW = knobX + knobW / 2 - x;
		if (fillW > 0) {
			Ui.roundedFill(graphics, x, trackY, Math.min(width, fillW), trackH, 2, accent);
		}

		int knobY = y + (height - 10) / 2;
		Ui.roundedPanel(graphics, knobX, knobY, knobW, 10, 2, 0xFFF5F7FA, active ? accent : 0xFF9AA4B5);
	}

	private void drawRightColumn(GuiGraphics graphics, int accent, int mouseX, int mouseY) {
		graphics.drawString(this.font, "POSITION", this.rightX, this.rightHeadingY, accent, false);
		int shownLines = Math.min(3, this.hintLines.size());
		for (int i = 0; i < shownLines; i++) {
			graphics.drawString(this.font, this.hintLines.get(i), this.rightX, this.hintY + i * 9, Ui.MUTED, false);
		}

		graphics.drawString(this.font, "Snap to corner", this.rightX, this.cornerLabelY, Ui.MUTED, false);
		String[] cornerLabels = {"Top left", "Top right", "Bottom left", "Bottom right"};
		for (int i = 0; i < 4; i++) {
			boolean hovered = isInside(mouseX, mouseY, this.cornerX[i], this.cornerY[i], this.cornerW, this.cornerH);
			drawSmallButton(graphics, this.cornerX[i], this.cornerY[i], this.cornerW, this.cornerH, cornerLabels[i], accent, hovered);
		}

		boolean resetHovered = isInside(mouseX, mouseY, this.resetPosX, this.resetPosY, this.resetPosW, this.resetPosH);
		drawSmallButton(graphics, this.resetPosX, this.resetPosY, this.resetPosW, this.resetPosH, "Reset position", accent, resetHovered);

		// Keybind info card
		Ui.roundedPanel(graphics, this.infoBoxX, this.infoBoxY, this.infoBoxW, this.infoBoxH, 4, 0xFF0F141E, Ui.LINE);
		int ix = this.infoBoxX + 8;
		int iy = this.infoBoxY + 7;
		int innerBottom = this.infoBoxY + this.infoBoxH - 3;
		graphics.enableScissor(this.infoBoxX + 2, this.infoBoxY + 2, this.infoBoxX + this.infoBoxW - 2, this.infoBoxY + this.infoBoxH - 2);
		graphics.drawString(this.font, "MENU KEY", ix, iy, Ui.MUTED, false);
		iy += 10;
		graphics.drawString(this.font, KeyboardMod.getMenuKeyName(), ix, iy, accent, true);
		iy += 11;
		List<FormattedCharSequence> keyHelp = this.font.split(
			Component.literal("Change it in Options > Controls > Key Binds > Keyboard."),
			Math.max(40, this.infoBoxW - 16)
		);
		for (int i = 0; i < keyHelp.size() && iy + 8 <= innerBottom; i++) {
			graphics.drawString(this.font, keyHelp.get(i), ix, iy, Ui.MUTED, false);
			iy += 9;
		}
		graphics.disableScissor();
	}

	private void drawSmallButton(GuiGraphics graphics, int x, int y, int w, int h, String label, int accent, boolean hovered) {
		Ui.roundedPanel(
			graphics,
			x,
			y,
			w,
			h,
			3,
			hovered ? Ui.withAlpha(accent, 34) : Ui.CARD,
			hovered ? Ui.withAlpha(accent, 160) : Ui.LINE
		);
		graphics.drawCenteredString(this.font, label, x + w / 2, y + (h - 8) / 2, hovered ? Ui.TEXT : 0xFFD5DCE8);
	}

	private void drawFooter(GuiGraphics graphics, int accent, int mouseX, int mouseY) {
		int hintX = this.panelX + 14;
		int hintMax = this.resetAllX - hintX - 10;
		if (hintMax > 30) {
			String hint = "Changes save automatically  |  made by " + KeyboardMod.AUTHOR;
			graphics.drawString(
				this.font,
				this.font.plainSubstrByWidth(hint, hintMax),
				hintX,
				this.resetAllY + 5,
				Ui.MUTED,
				false
			);
		}

		boolean resetHovered = isInside(mouseX, mouseY, this.resetAllX, this.resetAllY, this.resetAllW, this.resetAllH);
		Ui.roundedPanel(
			graphics,
			this.resetAllX,
			this.resetAllY,
			this.resetAllW,
			this.resetAllH,
			4,
			resetHovered ? Ui.withAlpha(Ui.ROSE, 34) : Ui.CARD,
			Ui.withAlpha(Ui.ROSE, resetHovered ? 200 : 110)
		);
		graphics.drawCenteredString(this.font, "Reset all", this.resetAllX + this.resetAllW / 2, this.resetAllY + 5, Ui.ROSE);

		boolean doneHovered = isInside(mouseX, mouseY, this.doneX, this.doneY, this.doneW, this.doneH);
		int doneFill = doneHovered ? Ui.mix(accent, 0xFFFFFFFF, 0.2F) : accent;
		Ui.roundedPanel(
			graphics,
			this.doneX,
			this.doneY,
			this.doneW,
			this.doneH,
			4,
			doneFill,
			Ui.mix(accent, 0xFFFFFFFF, 0.45F)
		);
		graphics.drawCenteredString(
			this.font,
			Component.literal("Done").withStyle(ChatFormatting.BOLD),
			this.doneX + this.doneW / 2,
			this.doneY + 5,
			0xFF06101C
		);
	}

	private void drawPreview(GuiGraphics graphics, int accent, int mouseX, int mouseY) {
		float[] bounds = KeystrokesRenderer.bounds(this.width, this.height);
		if (bounds[2] <= 0.0F || bounds[3] <= 0.0F) {
			return;
		}

		boolean hovered = isInside(mouseX, mouseY, bounds[0], bounds[1], bounds[2], bounds[3]);
		if (hovered || this.draggingPreview) {
			int pad = 4;
			int bx = Math.round(bounds[0]) - pad;
			int by = Math.round(bounds[1]) - pad;
			int bw = Math.round(bounds[2]) + pad * 2;
			int bh = Math.round(bounds[3]) + pad * 2;
			Ui.roundedBorder(graphics, bx, by, bw, bh, 4, accent);

			String tag = this.draggingPreview ? "Moving" : "Drag to move";
			int tagWidth = this.font.width(tag);
			int tagX = Math.round(bounds[0] + bounds[2] / 2.0F) - tagWidth / 2;
			int tagY = by - 15;
			if (tagY < 3) {
				tagY = by + bh + 4;
			}

			Ui.roundedFill(graphics, tagX - 5, tagY, tagWidth + 10, 12, 3, accent);
			graphics.drawString(this.font, tag, tagX, tagY + 2, 0xFF06101C, false);
		}

		KeystrokesRenderer.renderAt(graphics, bounds[0], bounds[1], Minecraft.getInstance());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		int button = event.button();

		if (button == 0) {
			// The preview is drawn on top of everything, so it gets first pick.
			float[] bounds = KeystrokesRenderer.bounds(this.width, this.height);
			if (bounds[2] > 0.0F && bounds[3] > 0.0F && isInside(mx, my, bounds[0], bounds[1], bounds[2], bounds[3])) {
				this.draggingPreview = true;
				this.dragOffsetX = (float)(mx - bounds[0]);
				this.dragOffsetY = (float)(my - bounds[1]);
				this.activeSlider = -1;
				return true;
			}

			if (isInside(mx, my, this.segX, this.segY, this.segHalf, this.segH)) {
				KeyboardConfig.layout = Layout.FULL;
				playClick();
				KeyboardConfig.save();
				return true;
			}

			if (isInside(mx, my, this.segX + this.segHalf, this.segY, this.segW - this.segHalf, this.segH)) {
				KeyboardConfig.layout = Layout.SMALL;
				playClick();
				KeyboardConfig.save();
				return true;
			}

			for (int i = 0; i < KeyboardConfig.SWATCHES.length; i++) {
				if (isInside(mx, my, this.swatchX[i], this.swatchY, this.swatchSize, this.swatchSize)) {
					KeyboardConfig.accentColor = KeyboardConfig.SWATCHES[i];
					KeyboardConfig.rainbow = false;
					playClick();
					KeyboardConfig.save();
					return true;
				}
			}

			for (int c = 0; c < 3; c++) {
				if (isInside(mx, my, this.rgbX, this.rgbY[c] - 3, this.rgbW, this.rgbH + 6)) {
					this.activeSlider = c + 1;
					updateSlider(mx);
					return true;
				}
			}

			if (isInside(mx, my, this.sizeSliderX, this.sizeSliderY - 3, this.sizeSliderW, this.sizeSliderH + 6)) {
				this.activeSlider = 0;
				updateSlider(mx);
				return true;
			}

			for (int i = 0; i < 4; i++) {
				if (isInside(mx, my, this.toggleX[i], this.toggleY[i], this.toggleW, this.toggleH)) {
					toggleSetting(i);
					playClick();
					KeyboardConfig.save();
					return true;
				}
			}

			for (int i = 0; i < 4; i++) {
				if (isInside(mx, my, this.cornerX[i], this.cornerY[i], this.cornerW, this.cornerH)) {
					snapCorner(i % 2 == 1, i / 2 == 1);
					playClick();
					KeyboardConfig.save();
					return true;
				}
			}

			if (isInside(mx, my, this.resetPosX, this.resetPosY, this.resetPosW, this.resetPosH)) {
				KeyboardConfig.resetPosition();
				playClick();
				KeyboardConfig.save();
				return true;
			}

			if (isInside(mx, my, this.resetAllX, this.resetAllY, this.resetAllW, this.resetAllH)) {
				KeyboardConfig.resetAll();
				playClick();
				return true;
			}

			if (isInside(mx, my, this.doneX, this.doneY, this.doneW, this.doneH)) {
				playClick();
				this.onClose();
				return true;
			}
		} else if (button == 1) {
			// Right-click resets a slider to its default value.
			if (isInside(mx, my, this.sizeSliderX, this.sizeSliderY - 3, this.sizeSliderW, this.sizeSliderH + 6)) {
				KeyboardConfig.scale = KeyboardConfig.DEFAULT_SCALE;
				playClick();
				KeyboardConfig.save();
				return true;
			}

			for (int c = 0; c < 3; c++) {
				if (isInside(mx, my, this.rgbX, this.rgbY[c] - 3, this.rgbW, this.rgbH + 6)) {
					int r = KeyboardConfig.red();
					int g = KeyboardConfig.green();
					int b = KeyboardConfig.blue();
					int defaultR = (KeyboardConfig.DEFAULT_ACCENT >> 16) & 0xFF;
					int defaultG = (KeyboardConfig.DEFAULT_ACCENT >> 8) & 0xFF;
					int defaultB = KeyboardConfig.DEFAULT_ACCENT & 0xFF;
					if (c == 0) {
						r = defaultR;
					} else if (c == 1) {
						g = defaultG;
					} else {
						b = defaultB;
					}

					KeyboardConfig.rainbow = false;
					KeyboardConfig.setRgb(r, g, b);
					playClick();
					KeyboardConfig.save();
					return true;
				}
			}
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (event.button() != 0) {
			return super.mouseDragged(event, dragX, dragY);
		}

		if (this.draggingPreview) {
			float width = KeystrokesRenderer.scaledWidth();
			float height = KeystrokesRenderer.scaledHeight();
			float maxLeft = Math.max(0.0F, this.width - width);
			float maxTop = Math.max(0.0F, this.height - height);
			float newLeft = (float)event.x() - this.dragOffsetX;
			float newTop = (float)event.y() - this.dragOffsetY;
			KeyboardConfig.posX = maxLeft <= 0.0F ? 0.0F : KeyboardConfig.clamp01(newLeft / maxLeft);
			KeyboardConfig.posY = maxTop <= 0.0F ? 0.0F : KeyboardConfig.clamp01(newTop / maxTop);
			return true;
		}

		if (this.activeSlider >= 0) {
			updateSlider(event.x());
			return true;
		}

		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.draggingPreview || this.activeSlider >= 0) {
			this.draggingPreview = false;
			this.activeSlider = -1;
			KeyboardConfig.save();
			return true;
		}

		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
			this.onClose();
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		this.draggingPreview = false;
		this.activeSlider = -1;
		KeyboardConfig.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void updateSlider(double mouseX) {
		if (this.activeSlider == 0) {
			float fraction = KeyboardConfig.clamp01((float)((mouseX - this.sizeSliderX) / (double)Math.max(1, this.sizeSliderW)));
			float value = KeyboardConfig.MIN_SCALE + fraction * (KeyboardConfig.MAX_SCALE - KeyboardConfig.MIN_SCALE);
			KeyboardConfig.scale = Math.round(value * 100.0F) / 100.0F;
		} else if (this.activeSlider >= 1 && this.activeSlider <= 3) {
			int channel = this.activeSlider - 1;
			float fraction = KeyboardConfig.clamp01((float)((mouseX - this.rgbX) / (double)Math.max(1, this.rgbW)));
			int value = Math.round(fraction * 255.0F);
			int r = KeyboardConfig.red();
			int g = KeyboardConfig.green();
			int b = KeyboardConfig.blue();
			if (channel == 0) {
				r = value;
			} else if (channel == 1) {
				g = value;
			} else {
				b = value;
			}

			KeyboardConfig.rainbow = false;
			KeyboardConfig.setRgb(r, g, b);
		}
	}

	private void snapCorner(boolean right, boolean bottom) {
		float width = KeystrokesRenderer.scaledWidth();
		float height = KeystrokesRenderer.scaledHeight();
		float maxLeft = Math.max(0.0F, this.width - width);
		float maxTop = Math.max(0.0F, this.height - height);
		float margin = 4.0F;
		KeyboardConfig.posX = maxLeft <= 0.0F ? 0.0F : KeyboardConfig.clamp01((right ? maxLeft - margin : margin) / maxLeft);
		KeyboardConfig.posY = maxTop <= 0.0F ? 0.0F : KeyboardConfig.clamp01((bottom ? maxTop - margin : margin) / maxTop);
	}

	private static void toggleSetting(int index) {
		switch (index) {
			case 0 -> KeyboardConfig.showKeyboard = !KeyboardConfig.showKeyboard;
			case 1 -> KeyboardConfig.showMouse = !KeyboardConfig.showMouse;
			case 2 -> KeyboardConfig.showBackdrop = !KeyboardConfig.showBackdrop;
			case 3 -> KeyboardConfig.rainbow = !KeyboardConfig.rainbow;
			default -> {
			}
		}
	}

	private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	private static boolean isInside(double mouseX, double mouseY, float x, float y, float width, float height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	private static void playClick() {
		AbstractWidget.playButtonClickSound(Minecraft.getInstance().getSoundManager());
	}
}
