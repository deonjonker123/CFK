package com.misterd.fieldkit.client.gui;

import com.misterd.fieldkit.util.CrossbredBerry;
import com.misterd.fieldkit.util.CrossbredBerry.Parents;
import com.misterd.fieldkit.util.WildBerry;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BreedingList extends TransparentList<BreedingList.Row> {
    public static final int TITLE_HEIGHT = 18;

    private static final int ROW_HEIGHT = 24;
    private static final int LIST_PADDING = 4;
    private static final int PLUS_WIDTH = 16;
    private static final int ICON_LEFT = 4;
    private static final int TEXT_LEFT = 23;
    private static final int TEXT_MARGIN = 5;
    private static final int COUNTER_SPACE = 4;
    private static final int GRID_COLOR = 0x50FFFFFF;
    private static final int TITLE_COLOR = 0xFFFFFF;
    private static final int RESULT_COLOR = 0xFFFFFF;
    private static final int PARENT_COLOR = 0xC0C0C0;
    private static final int HOVERED_PARENT_COLOR = 0xFFFF55;
    private static final int DETAIL_COLOR = 0x808080;
    private static final long ROTATION_TIME = 2000L;

    public BreedingList(BerryCompassScreen screen, Minecraft minecraft, int x, int y, int width, int height) {
        super(screen, minecraft, x, y, width, height, ROW_HEIGHT);
        setRenderHeader(true, -LIST_PADDING);
    }

    public void refresh(List<CrossbredBerry> berries, @Nullable ResourceLocation selected) {
        setRows(berries.stream().map(berry -> new Row(berry)).toList(), row -> row.berry.id().equals(selected));
    }

    @Override
    public void setSelected(@Nullable Row row) {
        super.setSelected(row);
        if (row != null) screen.onSelected(row.berry.id());
    }

    public void renderTitles(GuiGraphics graphics) {
        Font font = Minecraft.getInstance().font;
        int top = getY() - TITLE_HEIGHT;
        int textTop = top + 5;
        graphics.fill(getX(), top, getX() + getRowWidth(), getY(), SELECTED_COLOR);
        graphics.fill(getX(), top, getX() + getRowWidth(), top + 1, GRID_COLOR);
        renderGrid(graphics, top, TITLE_HEIGHT);

        graphics.drawString(font, Component.translatable("gui.fieldkit.berry_compass.result"), getX() + TEXT_MARGIN, textTop, TITLE_COLOR);
        graphics.drawString(font, Component.translatable("gui.fieldkit.berry_compass.first"), getFirstLeft() + TEXT_MARGIN, textTop, TITLE_COLOR);
        graphics.drawCenteredString(font, "+", getPlusCenter(), textTop, TITLE_COLOR);
        graphics.drawString(font, Component.translatable("gui.fieldkit.berry_compass.second"), getSecondLeft() + TEXT_MARGIN, textTop, TITLE_COLOR);
    }

    private void renderGrid(GuiGraphics graphics, int top, int height) {
        int left = getX();
        int right = left + getRowWidth();
        int bottom = top + height;
        graphics.fill(left, bottom - 1, right, bottom, GRID_COLOR);
        graphics.fill(left, top, left + 1, bottom - 1, GRID_COLOR);
        graphics.fill(getFirstLeft(), top, getFirstLeft() + 1, bottom - 1, GRID_COLOR);
        graphics.fill(right - 1, top, right, bottom - 1, GRID_COLOR);
    }

    private int getCellWidth() {
        return (getRowWidth() - PLUS_WIDTH) / 3;
    }

    private int getFirstLeft() {
        return getX() + getCellWidth();
    }

    private int getPlusCenter() {
        return getFirstLeft() + getCellWidth() + PLUS_WIDTH / 2;
    }

    private int getSecondLeft() {
        return getFirstLeft() + getCellWidth() + PLUS_WIDTH;
    }

    public class Row extends ObjectSelectionList.Entry<Row> {
        private final CrossbredBerry berry;
        private int current;
        private long lastRotation = Util.getMillis();
        @Nullable
        private ResourceLocation hoveredParent;

        private Row(CrossbredBerry berry) {
            this.berry = berry;
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
            rotate(hovered);
            Parents parents = berry.parents().get(current);
            boolean firstHovered = hovered && isInCell(mouseX, getFirstLeft());
            boolean secondHovered = hovered && isInCell(mouseX, getSecondLeft());
            hoveredParent = firstHovered ? parents.first() : secondHovered ? parents.second() : null;

            graphics.fill(left, top, left + width, top + ROW_HEIGHT, getSelected() == this ? SELECTED_COLOR : COLOR);
            renderGrid(graphics, top, ROW_HEIGHT);

            int counterWidth = renderCounter(graphics, left, top);
            renderBerry(graphics, berry.id(), left, top, getCellWidth() - counterWidth, RESULT_COLOR, hovered && isInCell(mouseX, left));
            renderBerry(graphics, parents.first(), getFirstLeft(), top, getCellWidth(), firstHovered ? HOVERED_PARENT_COLOR : PARENT_COLOR, firstHovered);
            graphics.drawCenteredString(Minecraft.getInstance().font, "+", getPlusCenter(), top + 8, DETAIL_COLOR);
            renderBerry(graphics, parents.second(), getSecondLeft(), top, getCellWidth(), secondHovered ? HOVERED_PARENT_COLOR : PARENT_COLOR, secondHovered);
        }

        private void rotate(boolean hovered) {
            long time = Util.getMillis();
            if (!hovered && time - lastRotation < ROTATION_TIME) return;
            if (!hovered) current = (current + 1) % berry.parents().size();
            lastRotation = time;
        }

        private boolean isInCell(int mouseX, int cellLeft) {
            return mouseX >= cellLeft && mouseX < cellLeft + getCellWidth();
        }

        private int renderCounter(GuiGraphics graphics, int left, int top) {
            if (berry.parents().size() < 2) return 0;

            Font font = Minecraft.getInstance().font;
            String counter = (current + 1) + "/" + berry.parents().size();
            int width = font.width(counter);
            graphics.drawString(font, counter, left + getCellWidth() - TEXT_MARGIN - width, top + 8, DETAIL_COLOR);
            return width + COUNTER_SPACE;
        }

        private void renderBerry(GuiGraphics graphics, ResourceLocation id, int left, int top, int width, int color, boolean hovered) {
            Font font = Minecraft.getInstance().font;
            String name = WildBerry.getName(id);
            String text = shorten(font, name, width - TEXT_LEFT - TEXT_MARGIN);
            graphics.renderItem(getIcon(id), left + ICON_LEFT, top + 4);
            graphics.drawString(font, text, left + TEXT_LEFT, top + 8, color);
            if (hovered && !text.equals(name)) screen.setTooltipForNextRenderPass(Component.literal(name));
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (hoveredParent != null) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                screen.showBerry(hoveredParent);
            }
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.literal(WildBerry.getName(berry.id()));
        }
    }
}