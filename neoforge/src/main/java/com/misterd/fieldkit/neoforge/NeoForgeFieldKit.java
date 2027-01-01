package com.misterd.fieldkit.neoforge;

import com.misterd.fieldkit.FieldKit;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(FieldKit.MOD_ID)
public class NeoForgeFieldKit {

    public NeoForgeFieldKit(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(FieldKit.MOD_ID, context, FieldKit::initialize);
    }
}