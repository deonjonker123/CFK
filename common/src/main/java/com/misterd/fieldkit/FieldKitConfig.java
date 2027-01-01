package com.misterd.fieldkit;

import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;
import net.blay09.mods.balm.api.config.reflection.Synced;

@Config(FieldKit.MOD_ID)
public class FieldKitConfig {

    @Comment("Shows regions and generations in the Pokedex, including on evolutions")
    public boolean pokedexGenerations = true;

    @Comment("Shows evolution trees once you've encountered a Pokemon, instead of once you've caught it")
    public boolean earlyEvolutionTrees = true;

    @Synced
    @Comment("Candles that stop Pokemon from spawning nearby while they're lit. Shinies still spawn. Needs a restart")
    public boolean repelCandle = true;

    @Synced
    @Comment("How far a repel candle reaches in each direction, in blocks. Height doesn't matter")
    public int repelRadius = 64;

    @Synced
    @Comment("A compass that points to the nearest wild berry of your choice. Needs a restart")
    public boolean berryCompass = false;

    @Comment("Shows the berry and how far away it is above the hotbar while you hold a berry compass")
    public boolean compassHud = true;
}