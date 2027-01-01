package com.misterd.fieldkit.compat.cobblemon;

import com.cobblemon.mod.common.api.berry.Berries;
import com.cobblemon.mod.common.api.berry.Berry;
import com.misterd.fieldkit.util.CrossbredBerry;
import com.misterd.fieldkit.util.CrossbredBerry.Parents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BerryBreeding {
    public static List<CrossbredBerry> getAll() {
        Map<ResourceLocation, Set<Parents>> crosses = new HashMap<>();
        for (Berry berry : Berries.all()) {
            berry.getMutations().forEach((partner, result) -> crosses
                    .computeIfAbsent(result, id -> new LinkedHashSet<>())
                    .add(Parents.of(berry.getIdentifier(), partner)));
        }
        return crosses.entrySet().stream()
                .filter(cross -> BuiltInRegistries.BLOCK.containsKey(cross.getKey()))
                .map(cross -> new CrossbredBerry(cross.getKey(), List.copyOf(cross.getValue())))
                .toList();
    }
}