package com.misterd.fieldkit.fabric;

import com.misterd.fieldkit.FieldKit;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;

public class FabricFieldKit implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(FieldKit.MOD_ID, EmptyLoadContext.INSTANCE, FieldKit::initialize);
    }
}