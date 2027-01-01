package com.misterd.fieldkit.neoforge.client;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.client.FieldKitClient;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = FieldKit.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeFieldKitClient {

    public NeoForgeFieldKitClient(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        BalmClient.initializeMod(FieldKit.MOD_ID, context, FieldKitClient::initialize);
    }
}