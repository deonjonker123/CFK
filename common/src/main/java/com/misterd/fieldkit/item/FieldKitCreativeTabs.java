package com.misterd.fieldkit.item;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.block.FieldKitBlocks;
import com.misterd.fieldkit.util.FieldKitFeatures;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class FieldKitCreativeTabs {
    public static final Holder<CreativeModeTab> FIELD_KIT = FieldKit.creativeTabs.register("fieldkit_creativetab",
            builder -> builder.icon(() -> new ItemStack(FieldKitBlocks.REPEL_CANDLE))
                    .title(Component.translatable("creativetab.fieldkit"))
                    .displayItems((parameters, output) -> {
                        addIfEnabled(output, FieldKitBlocks.REPEL_CANDLE);
                        addIfEnabled(output, FieldKitItems.BERRY_COMPASS);
                    })).asHolder();

    private static void addIfEnabled(CreativeModeTab.Output output, ItemLike item) {
        if (FieldKitFeatures.isEnabled(item.asItem())) output.accept(item);
    }

    public static void register() {}
}