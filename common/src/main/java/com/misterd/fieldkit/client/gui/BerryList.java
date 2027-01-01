package com.misterd.fieldkit.client.gui;

import com.misterd.fieldkit.util.WildBerry;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BerryList extends ObjectSelectionList<BerryList.BerryEntry> {
    private static final int ROW_HEIGHT = 36;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLLBAR_SPACE = 10;
    private static final int COLOR = 0x7F000000;
    private static final int SELECTED_COLOR = 0xB8000000;

    private final BerryCompassScreen screen;

    public BerryList(BerryCompassScreen screen, Minecraft minecraft, int x, int y, int width, int height) {
        super(minecraft, width, height, y, ROW_HEIGHT);
        this.screen = screen;
        setX(x);
    }

    public void refresh(List<WildBerry> berries, @Nullable ResourceLocation selected) {
        clearEntries();
        setSelected(null);
        setScrollAmount(0.0);
        berries.forEach(berry -> addEntry(new BerryEntry(berry)));

        for (BerryEntry entry : children()) {
            if (!entry.berry.id().equals(selected)) continue;
            setSelected(entry);
            centerScrollOn(entry);
            return;
        }
    }

    @Override
    public void setSelected(@Nullable BerryEntry entry) {
        super.setSelected(entry);
        if (entry != null) screen.onSelected(entry.berry.id());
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

    public class BerryEntry extends ObjectSelectionList.Entry<BerryEntry> {
        private static final int ICON_SIZE = 24;
        private static final int ICON_LEFT = 6;
        private static final int TEXT_LEFT = 38;
        private static final int TEXT_MARGIN = 6;
        private static final int NAME_COLOR = 0xFFFFFF;
        private static final int BIOME_COLOR = 0x808080;
        private static final long DOUBLE_CLICK_TIME = 250L;

        private final WildBerry berry;
        private final ItemStack icon;
        private final String name;
        private final String biomes;
        private long lastClick;

        private BerryEntry(WildBerry berry) {
            this.berry = berry;
            this.icon = new ItemStack(BuiltInRegistries.ITEM.get(berry.id()));
            this.name = berry.getName();
            this.biomes = Component.translatable("gui.fieldkit.berry_compass.biomes", berry.getBiomeNames()).getString();
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
            graphics.fill(left, top, left + width, top + ROW_HEIGHT, getSelected() == this ? SELECTED_COLOR : COLOR);

            graphics.pose().pushPose();
            graphics.pose().translate(left + ICON_LEFT, top + (ROW_HEIGHT - ICON_SIZE) / 2.0F, 0.0F);
            graphics.pose().scale(ICON_SIZE / 16.0F, ICON_SIZE / 16.0F, 1.0F);
            graphics.renderItem(icon, 0, 0);
            graphics.pose().popPose();

            Font font = Minecraft.getInstance().font;
            int textWidth = width - TEXT_LEFT - TEXT_MARGIN;
            graphics.drawString(font, shorten(font, name, textWidth), left + TEXT_LEFT, top + 8, NAME_COLOR);
            graphics.drawString(font, shorten(font, biomes, textWidth), left + TEXT_LEFT, top + 20, BIOME_COLOR);
        }

        private String shorten(Font font, String text, int width) {
            if (font.width(text) <= width) return text;
            return font.plainSubstrByWidth(text, width - font.width("...")) + "...";
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            long time = Util.getMillis();
            if (time - lastClick < DOUBLE_CLICK_TIME) screen.trackSelected();
            lastClick = time;
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.literal(name);
        }
    }
}