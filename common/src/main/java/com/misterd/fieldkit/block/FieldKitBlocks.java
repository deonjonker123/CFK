package com.misterd.fieldkit.block;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.block.custom.RepelCandleBlock;
import net.blay09.mods.balm.world.entity.ai.village.poi.BalmPoiTypeRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class FieldKitBlocks {
    public static final String REPEL_CANDLE_NAME = "repel_candle";
    public static final ResourceKey<PoiType> REPEL_CANDLE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, FieldKit.id(REPEL_CANDLE_NAME));

    public static final DeferredBlock REPEL_CANDLE = registerBlock(REPEL_CANDLE_NAME,
            p -> new RepelCandleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RED_CANDLE)));

    private static DeferredBlock registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
        return FieldKit.blocks.register(name, function, p -> p).withDefaultItem().asDeferredBlock();
    }

    public static void registerPoiTypes(BalmPoiTypeRegistrar registrar) {
        registrar.register(REPEL_CANDLE_NAME, () -> new PoiType(getLitStates(), 0, 1));
    }

    private static Set<BlockState> getLitStates() {
        return REPEL_CANDLE.asBlock().getStateDefinition().getPossibleStates().stream()
                .filter(state -> state.getValue(CandleBlock.LIT))
                .collect(Collectors.toSet());
    }

    public static void register() {}
}