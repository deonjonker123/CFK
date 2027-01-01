package com.misterd.fieldkit.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import com.misterd.fieldkit.Cobblemon:FieldKit;

public class FabricCobblemon:FieldKit implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(Cobblemon:FieldKit.MOD_ID, EmptyLoadContext.INSTANCE, Cobblemon:FieldKit::initialize);
    }
}
