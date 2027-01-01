package com.misterd.fieldkit.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class TransparentButton extends Button {
    private static final int COLOR = 0x7F000000;
    private static final int HOVERED_COLOR = 0xD0000000;
    private static final int DISABLED_COLOR = 0x2B000000;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int DISABLED_TEXT_COLOR = 0x808080;

    public TransparentButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), getColor());
        graphics.drawCenteredString(Minecraft.getInstance().font, getMessage(), getX() + getWidth() / 2,
                getY() + (getHeight() - 8) / 2, active ? TEXT_COLOR : DISABLED_TEXT_COLOR);
    }

    private int getColor() {
        if (!active) return DISABLED_COLOR;
        return isHoveredOrFocused() ? HOVERED_COLOR : COLOR;
    }
}