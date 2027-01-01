package com.misterd.fieldkit.client.gui;

import com.misterd.fieldkit.network.SelectBerryPacket;
import com.misterd.fieldkit.util.WildBerry;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class BerryCompassScreen extends Screen {
    private static final int MARGIN = 10;
    private static final int BUTTON_WIDTH = 110;
    private static final int BUTTON_HEIGHT = 20;
    private static final int LIST_LEFT = 130;
    private static final int LIST_TOP = 40;
    private static final int SEARCH_WIDTH = 140;
    private static final int SEARCH_COLOR = 0x7F000000;
    private static final int TITLE_COLOR = 0xFFFFFF;

    private final boolean mainHand;
    private final List<WildBerry> berries;

    @Nullable
    private ResourceLocation selected;
    private String search = "";
    private boolean sortByBiome;
    private Button trackButton;
    private BerryList list;

    public BerryCompassScreen(boolean mainHand, List<WildBerry> berries, @Nullable ResourceLocation selected) {
        super(Component.translatable("gui.fieldkit.berry_compass.title"));
        this.mainHand = mainHand;
        this.berries = berries;
        this.selected = selected;
    }

    @Override
    protected void init() {
        trackButton = addRenderableWidget(new TransparentButton(MARGIN, LIST_TOP, BUTTON_WIDTH, BUTTON_HEIGHT,
                Component.translatable("gui.fieldkit.berry_compass.track"), button -> trackSelected()));
        addRenderableWidget(new TransparentButton(MARGIN, LIST_TOP + 25, BUTTON_WIDTH, BUTTON_HEIGHT, getSortText(), this::changeSorting));
        addRenderableWidget(new TransparentButton(MARGIN, height - 30, BUTTON_WIDTH, BUTTON_HEIGHT,
                CommonComponents.GUI_CANCEL, button -> onClose()));

        Component searchText = Component.translatable("gui.fieldkit.berry_compass.search");
        EditBox searchBox = new EditBox(font, LIST_LEFT + 4, MARGIN + 6, SEARCH_WIDTH - 8, 12, searchText);
        searchBox.setBordered(false);
        searchBox.setHint(searchText);
        searchBox.setValue(search);
        searchBox.setResponder(value -> {
            search = value;
            refreshList();
        });
        addRenderableWidget(searchBox);

        list = addRenderableWidget(new BerryList(this, minecraft, LIST_LEFT, LIST_TOP, width - LIST_LEFT - MARGIN, height - LIST_TOP - MARGIN));
        refreshList();
        setInitialFocus(searchBox);
    }

    private void changeSorting(Button button) {
        sortByBiome = !sortByBiome;
        button.setMessage(getSortText());
        refreshList();
    }

    private Component getSortText() {
        return Component.translatable(sortByBiome ? "gui.fieldkit.berry_compass.sort_biome" : "gui.fieldkit.berry_compass.sort_name");
    }

    private void refreshList() {
        list.refresh(getVisibleBerries(), selected);
        trackButton.active = list.getSelected() != null;
    }

    private List<WildBerry> getVisibleBerries() {
        String query = search.trim().toLowerCase(Locale.ROOT);
        Comparator<WildBerry> byName = Comparator.comparing(WildBerry::getName);
        Comparator<WildBerry> byBiome = Comparator.comparing(WildBerry::getBiomeNames);
        return berries.stream()
                .filter(berry -> matches(berry.getName(), query) || matches(berry.getBiomeNames(), query))
                .sorted(sortByBiome ? byBiome.thenComparing(byName) : byName)
                .toList();
    }

    private static boolean matches(String text, String query) {
        return text.toLowerCase(Locale.ROOT).contains(query);
    }

    public void onSelected(ResourceLocation berry) {
        selected = berry;
        trackButton.active = true;
    }

    public void trackSelected() {
        if (selected == null || list.getSelected() == null) return;
        Balm.networking().sendToServer(new SelectBerryPacket(mainHand, selected));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, MARGIN + BUTTON_WIDTH / 2, 15, TITLE_COLOR);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(LIST_LEFT, MARGIN, LIST_LEFT + SEARCH_WIDTH, MARGIN + BUTTON_HEIGHT, SEARCH_COLOR);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}