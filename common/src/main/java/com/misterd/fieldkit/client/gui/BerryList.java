package com.misterd.fieldkit.client.gui;

import com.misterd.fieldkit.util.WildBerry;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BerryList extends TransparentList<BerryList.Row> {
    private static final int ROW_HEIGHT = 36;
    private static final int ICON_SIZE = 24;
    private static final int ICON_LEFT = 6;
    private static final int TEXT_LEFT = 38;
    private static final int TEXT_MARGIN = 6;
    private static final int NAME_COLOR = 0xFFFFFF;
    private static final int BIOME_COLOR = 0x808080;
    private static final long DOUBLE_CLICK_TIME = 250L;

    public BerryList(BerryCompassScreen screen, Minecraft minecraft, int x, int y, int width, int height) {
        super(screen, minecraft, x, y, width, height, ROW_HEIGHT);
    }

    public void refresh(List<WildBerry> berries, @Nullable ResourceLocation selected) {
        setRows(berries.stream().map(berry -> new Row(berry)).toList(), row -> row.berry.id().equals(selected));
    }

    @Override
    public void setSelected(@Nullable Row row) {
        super.setSelected(row);
        if (row != null) screen.onSelected(row.berry.id());
    }

    public class Row extends ObjectSelectionList.Entry<Row> {
        private final WildBerry berry;
        private final ItemStack icon;
        private final String name;
        private final String biomes;
        private long lastClick;

        private Row(WildBerry berry) {
            this.berry = berry;
            this.icon = getIcon(berry.id());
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