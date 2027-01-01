package com.misterd.fieldkit.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import com.misterd.fieldkit.Cobblemon:FieldKit;

@Mod(Cobblemon:FieldKit.MOD_ID)
public class NeoForgeCobblemon:FieldKit {

    public NeoForgeCobblemon:FieldKit(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(Cobblemon:FieldKit.MOD_ID, context, Cobblemon:FieldKit::initialize);
    }
}
