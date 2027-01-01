package com.misterd.fieldkit.fabric.client;

import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ClientModInitializer;
import com.misterd.fieldkit.Cobblemon:FieldKit;
import com.misterd.fieldkit.client.Cobblemon:FieldKitClient;

public class FabricCobblemon:FieldKitClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Cobblemon:FieldKit.MOD_ID, EmptyLoadContext.INSTANCE, Cobblemon:FieldKitClient::initialize);
    }
}
