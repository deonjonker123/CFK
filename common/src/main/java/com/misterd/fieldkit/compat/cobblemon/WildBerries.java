package com.misterd.fieldkit.compat.cobblemon;

import com.cobblemon.mod.common.api.berry.Berries;
import com.cobblemon.mod.common.api.berry.Berry;
import com.cobblemon.mod.common.api.berry.spawncondition.AllBiomeCondition;
import com.cobblemon.mod.common.api.berry.spawncondition.BerrySpawnCondition;
import com.cobblemon.mod.common.api.berry.spawncondition.SpecificBiomeCondition;
import com.cobblemon.mod.common.block.BerryBlock;
import com.misterd.fieldkit.util.WildBerry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class WildBerries {
    public static List<WildBerry> getAll() {
        return Berries.all().stream()
                .filter(berry -> !berry.getSpawnConditions().isEmpty())
                .filter(berry -> BuiltInRegistries.BLOCK.containsKey(berry.getIdentifier()))
                .map(berry -> new WildBerry(berry.getIdentifier(), getBiomes(berry)))
                .toList();
    }

    public static boolean contains(ResourceLocation id) {
        return getAll().stream().anyMatch(berry -> berry.id().equals(id));
    }

    private static List<ResourceLocation> getBiomes(Berry berry) {
        Set<ResourceLocation> biomes = new LinkedHashSet<>();
        for (BerrySpawnCondition condition : berry.getSpawnConditions()) {
            if (condition instanceof AllBiomeCondition) return List.of();

            if (condition instanceof SpecificBiomeCondition specific) {
                biomes.add(specific.getBiome().location());
            } else {
                berry.getPreferredBiomeTags().forEach(tag -> biomes.add(tag.location()));
            }
        }
        return List.copyOf(biomes);
    }

    public static boolean isWild(BlockState state) {
        return state.getOptionalValue(BerryBlock.Companion.getWAS_GENERATED()).orElse(false);
    }
}