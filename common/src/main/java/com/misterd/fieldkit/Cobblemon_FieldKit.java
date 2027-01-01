package com.misterd.fieldkit;

import net.blay09.mods.balm.api.Balm;
import net.minecraft.resources.ResourceLocation;
import net.blay09.mods.balm.core.BalmRegistrars;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.misterd.fieldkit.block.ModBlocks;
import com.misterd.fieldkit.item.ModItems;

public class Cobblemon:FieldKit {

    public static final Logger logger = LoggerFactory.getLogger(Cobblemon:FieldKit.class);

    public static final String MOD_ID = "fieldkit";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Cobblemon:FieldKitConfig config() {
        return Balm.getConfig().getActiveConfig(Cobblemon:FieldKitConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.getConfig().registerConfig(Cobblemon:FieldKitConfig.class);

        registrars.blocks(ModBlocks::initialize);
        registrars.items(ModItems::initialize);
        registrars.creativeModeTabs(ModItems::initialize);
    }

}
