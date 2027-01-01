package com.misterd.fieldkit;

import com.misterd.fieldkit.block.FieldKitBlocks;
import com.misterd.fieldkit.compat.cobblemon.RepelCandles;
import com.misterd.fieldkit.item.FieldKitCreativeTabs;
import com.misterd.fieldkit.item.FieldKitDataComponents;
import com.misterd.fieldkit.item.FieldKitItems;
import com.misterd.fieldkit.network.FieldKitNetwork;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.blay09.mods.balm.core.component.BalmDataComponentTypeRegistrar;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.minecraft.resources.ResourceLocation;

public class FieldKit {
    public static final String MOD_ID = "fieldkit";
    public static final String COBBLEMON = "cobblemon";

    public static BalmBlockRegistrar blocks;
    public static BalmDataComponentTypeRegistrar dataComponents;
    public static BalmItemRegistrar items;
    public static BalmCreativeModeTabRegistrar creativeTabs;

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static FieldKitConfig config() {
        return Balm.getConfig().getActiveConfig(FieldKitConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.getConfig().registerConfig(FieldKitConfig.class);
        FieldKitNetwork.register();

        registrars.blocks(registrar -> {
            blocks = registrar;
            FieldKitBlocks.register();
        });
        registrars.poiTypes(FieldKitBlocks::registerPoiTypes);
        registrars.dataComponentTypes(registrar -> {
            dataComponents = registrar;
            FieldKitDataComponents.register();
        });
        registrars.items(registrar -> {
            items = registrar;
            FieldKitItems.register();
        });
        registrars.creativeModeTabs(registrar -> {
            creativeTabs = registrar;
            FieldKitCreativeTabs.register();
        });

        if (Balm.isModLoaded(COBBLEMON)) RepelCandles.register();
    }
}