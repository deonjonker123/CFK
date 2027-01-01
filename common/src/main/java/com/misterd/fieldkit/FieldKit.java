package com.misterd.fieldkit;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.resources.ResourceLocation;

public class FieldKit {
    public static final String MOD_ID = "fieldkit";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static FieldKitConfig config() {
        return Balm.getConfig().getActiveConfig(FieldKitConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.getConfig().registerConfig(FieldKitConfig.class);
    }
}