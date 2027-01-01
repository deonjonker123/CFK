package com.misterd.fieldkit.client.gui;

import com.misterd.fieldkit.compat.cobblemon.BerryBreeding;
import com.misterd.fieldkit.network.SelectBerryPacket;
import com.misterd.fieldkit.util.CrossbredBerry;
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
    private static final int BUTTON_SPACING = 25;
    private static final int LIST_LEFT = 130;
    private static final int LIST_TOP = 40;
    private static final int SEARCH_WIDTH = 140;
    private static final int SEARCH_COLOR = 0x7F000000;
    private static final int TITLE_COLOR = 0xFFFFFF;

    private final boolean mainHand;
    private final List<WildBerry> wildBerries;
    private final List<CrossbredBerry> crossbredBerries;

    @Nullable
    private ResourceLocation selectedWild;
    @Nullable
    private ResourceLocation selectedCrossbred;
    private String search = "";
    private boolean sortByBiome;
    private boolean breeding;
    private Button trackButton;
    private Button sortButton;
    private Button modeButton;
    private EditBox searchBox;
    private BerryList berryList;
    private BreedingList breedingList;

    public BerryCompassScreen(boolean mainHand, List<WildBerry> wildBerries, @Nullable ResourceLocation selected) {
        super(Component.translatable("gui.fieldkit.berry_compass.title"));
        this.mainHand = mainHand;
        this.wildBerries = wildBerries;
        this.crossbredBerries = BerryBreeding.getAll();
        this.selectedWild = selected;
    }

    @Override
    protected void init() {
        trackButton = addRenderableWidget(new TransparentButton(MARGIN, LIST_TOP, BUTTON_WIDTH, BUTTON_HEIGHT,
                Component.translatable("gui.fieldkit.berry_compass.track"), button -> trackSelected()));
        sortButton = addRenderableWidget(new TransparentButton(MARGIN, LIST_TOP + BUTTON_SPACING, BUTTON_WIDTH, BUTTON_HEIGHT,
                getSortText(), button -> changeSorting()));
        modeButton = addRenderableWidget(new TransparentButton(MARGIN, LIST_TOP, BUTTON_WIDTH, BUTTON_HEIGHT,
                Component.empty(), button -> setBreeding(!breeding)));
        addRenderableWidget(new TransparentButton(MARGIN, height - 30, BUTTON_WIDTH, BUTTON_HEIGHT,
                CommonComponents.GUI_CANCEL, button -> onClose()));

        Component searchText = Component.translatable("gui.fieldkit.berry_compass.search");
        searchBox = new EditBox(font, LIST_LEFT + 4, MARGIN + 6, SEARCH_WIDTH - 8, 12, searchText);
        searchBox.setBordered(false);
        searchBox.setHint(searchText);
        searchBox.setValue(search);
        searchBox.setResponder(value -> {
            search = value;
            refreshList();
        });
        addRenderableWidget(searchBox);

        int listWidth = width - LIST_LEFT - MARGIN;
        int listHeight = height - LIST_TOP - MARGIN;
        berryList = addRenderableWidget(new BerryList(this, minecraft, LIST_LEFT, LIST_TOP, listWidth, listHeight));
        breedingList = addRenderableWidget(new BreedingList(this, minecraft, LIST_LEFT, LIST_TOP + BreedingList.TITLE_HEIGHT,
                listWidth, listHeight - BreedingList.TITLE_HEIGHT));
        setBreeding(breeding);
        setInitialFocus(searchBox);
    }

    private void setBreeding(boolean breeding) {
        this.breeding = breeding;
        trackButton.visible = !breeding;
        sortButton.visible = !breeding;
        berryList.visible = !breeding;
        breedingList.visible = breeding;
        modeButton.setY(breeding ? LIST_TOP : LIST_TOP + BUTTON_SPACING * 2);
        modeButton.setMessage(Component.translatable(breeding ? "gui.fieldkit.berry_compass.wild" : "gui.fieldkit.berry_compass.breeding"));
        refreshList();
    }

    private void changeSorting() {
        sortByBiome = !sortByBiome;
        sortButton.setMessage(getSortText());
        refreshList();
    }

    private Component getSortText() {
        return Component.translatable(sortByBiome ? "gui.fieldkit.berry_compass.sort_biome" : "gui.fieldkit.berry_compass.sort_name");
    }

    private void refreshList() {
        if (breeding) {
            breedingList.refresh(getVisibleCrossbredBerries(), selectedCrossbred);
            return;
        }
        berryList.refresh(getVisibleWildBerries(), selectedWild);
        trackButton.active = berryList.getSelected() != null;
    }

    private List<WildBerry> getVisibleWildBerries() {
        Comparator<WildBerry> byName = Comparator.comparing(WildBerry::getName);
        Comparator<WildBerry> byBiome = Comparator.comparing(WildBerry::getBiomeNames);
        return wildBerries.stream()
                .filter(berry -> matchesSearch(berry.getName()) || matchesSearch(berry.getBiomeNames()))
                .sorted(sortByBiome ? byBiome.thenComparing(byName) : byName)
                .toList();
    }

    private List<CrossbredBerry> getVisibleCrossbredBerries() {
        Comparator<CrossbredBerry> byName = Comparator.comparing(berry -> WildBerry.getName(berry.id()));
        return crossbredBerries.stream()
                .filter(berry -> matchesSearch(WildBerry.getName(berry.id())) || berry.parents().stream().anyMatch(this::matchesParent))
                .sorted(byName)
                .toList();
    }

    private boolean matchesParent(CrossbredBerry.Parents parents) {
        return matchesSearch(WildBerry.getName(parents.first())) || matchesSearch(WildBerry.getName(parents.second()));
    }

    private boolean matchesSearch(String text) {
        return text.toLowerCase(Locale.ROOT).contains(search.trim().toLowerCase(Locale.ROOT));
    }

    public void showBerry(ResourceLocation berry) {
        boolean wild = wildBerries.stream().anyMatch(wildBerry -> wildBerry.id().equals(berry));
        searchBox.setValue("");
        if (wild) {
            selectedWild = berry;
        } else {
            selectedCrossbred = berry;
        }
        setBreeding(!wild);
    }

    public void onSelected(ResourceLocation berry) {
        if (breeding) {
            selectedCrossbred = berry;
        } else {
            selectedWild = berry;
            trackButton.active = true;
        }
    }

    public void trackSelected() {
        if (selectedWild == null || berryList.getSelected() == null) return;
        Balm.networking().sendToServer(new SelectBerryPacket(mainHand, selectedWild));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Component heading = breeding ? Component.translatable("gui.fieldkit.berry_compass.breeding") : title;
        graphics.drawCenteredString(font, heading, MARGIN + BUTTON_WIDTH / 2, 15, TITLE_COLOR);
        if (breeding) breedingList.renderTitles(graphics);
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