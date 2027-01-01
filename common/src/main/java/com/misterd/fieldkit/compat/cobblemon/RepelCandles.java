package com.misterd.fieldkit.compat.cobblemon;

import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.entity.SpawnEvent;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;
import com.cobblemon.mod.common.api.spawning.spawner.PlayerSpawner;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.block.FieldKitBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;

public class RepelCandles {
    public static void register() {
        CobblemonEvents.ENTITY_SPAWN.subscribe(RepelCandles::onSpawn);
    }

    private static void onSpawn(SpawnEvent<?> event) {
        if (!FieldKit.config().repelCandle) return;
        if (!(event.getEntity() instanceof PokemonEntity pokemon) || pokemon.getPokemon().getShiny()) return;

        SpawnablePosition position = event.getSpawnablePosition();
        if (!(position.getSpawner() instanceof PlayerSpawner)) return;
        if (isRepelled(position.getWorld(), position.getPosition())) event.cancel();
    }

    private static boolean isRepelled(ServerLevel level, BlockPos pos) {
        return level.getPoiManager()
                .getInSquare(type -> type.is(FieldKitBlocks.REPEL_CANDLE_POI), pos, FieldKit.config().repelRadius, PoiManager.Occupancy.ANY)
                .findAny()
                .isPresent();
    }
}