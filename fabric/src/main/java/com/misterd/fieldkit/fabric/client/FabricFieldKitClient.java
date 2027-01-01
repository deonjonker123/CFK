package com.misterd.fieldkit.fabric.client;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.client.FieldKitClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.client.BalmClient;
import net.fabricmc.api.ClientModInitializer;

public class FabricFieldKitClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(FieldKit.MOD_ID, EmptyLoadContext.INSTANCE, FieldKitClient::initialize);
    }
}