package com.misterd.fieldkit.neoforge.client;

import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import com.misterd.fieldkit.Cobblemon:FieldKit;
import com.misterd.fieldkit.client.Cobblemon:FieldKitClient;

@Mod(value = Cobblemon:FieldKit.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeCobblemon:FieldKitClient {

    public NeoForgeCobblemon:FieldKitClient(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        BalmClient.initializeMod(Cobblemon:FieldKit.MOD_ID, context, Cobblemon:FieldKitClient::initialize);
    }
}
