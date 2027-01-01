package com.misterd.fieldkit.fabric.datagen;

import com.misterd.fieldkit.block.FieldKitBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;

import java.util.concurrent.CompletableFuture;

public class FieldKitBlockTagsProvider extends FabricTagProvider.BlockTagProvider {
    public FieldKitBlockTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        getOrCreateTagBuilder(BlockTags.CANDLES).add(FieldKitBlocks.REPEL_CANDLE.asBlock());
    }
}