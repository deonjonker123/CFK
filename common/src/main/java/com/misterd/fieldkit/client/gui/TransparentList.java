package com.misterd.fieldkit.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

public abstract class TransparentList<E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {
    protected static final int COLOR = 0x7F000000;
    protected static final int SELECTED_COLOR = 0xB8000000;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLLBAR_SPACE = 10;

    protected final BerryCompassScreen screen;

    protected TransparentList(BerryCompassScreen screen, Minecraft minecraft, int x, int y, int width, int height, int rowHeight) {
        super(minecraft, width, height, y, rowHeight);
        this.screen = screen;
        setX(x);
    }

    protected void setRows(List<E> rows, Predicate<E> isSelected) {
        clearEntries();
        setSelected(null);
        setScrollAmount(0.0);
        rows.forEach(this::addEntry);

        for (E row : rows) {
            if (!isSelected.test(row)) continue;
            setSelected(row);
            centerScrollOn(row);
            return;
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return visible && super.isMouseOver(mouseX, mouseY);
    }

    @Override
    public int getRowWidth() {
        return getWidth() - SCROLLBAR_SPACE;
    }

    @Override
    public int getRowLeft() {
        return getX();
    }

    @Override
    protected int getScrollbarPosition() {
        return getRight() - SCROLLBAR_WIDTH;
    }

    @Override
    protected boolean scrollbarVisible() {
        return false;
    }

    @Override
    protected void renderListBackground(GuiGraphics graphics) {}

    @Override
    protected void renderListSeparators(GuiGraphics graphics) {}

    @Override
    protected void renderSelection(GuiGraphics graphics, int top, int width, int height, int outerColor, int innerColor) {}

    @Override
    protected void renderDecorations(GuiGraphics graphics, int mouseX, int mouseY) {
        if (getMaxScroll() <= 0) return;

        int left = getScrollbarPosition();
        int barHeight = Mth.clamp(getHeight() * getHeight() / getMaxPosition(), 32, getHeight() - 8);
        int barTop = getY() + (int) getScrollAmount() * (getHeight() - barHeight) / getMaxScroll();
        graphics.fill(left, getY(), left + SCROLLBAR_WIDTH, getBottom(), COLOR);
        graphics.fill(left, barTop, left + SCROLLBAR_WIDTH, barTop + barHeight, SELECTED_COLOR);
    }

    protected static ItemStack getIcon(ResourceLocation berry) {
        return new ItemStack(BuiltInRegistries.ITEM.get(berry));
    }

    protected static String shorten(Font font, String text, int width) {
        if (font.width(text) <= width) return text;
        return font.plainSubstrByWidth(text, width - font.width("...")) + "...";
    }
}