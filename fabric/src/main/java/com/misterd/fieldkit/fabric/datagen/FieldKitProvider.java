package com.misterd.fieldkit.fabric.datagen;

import com.google.gson.JsonParser;
import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.block.FieldKitBlocks;
import com.misterd.fieldkit.item.FieldKitItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class FieldKitProvider implements DataProvider {
    private static final String BERRY_COMPASS = FieldKitItems.BERRY_COMPASS_NAME;
    private static final int COMPASS_FRAMES = 32;
    private static final int FIRST_COMPASS_FRAME = 16;

    private static final String COMPASS_MODEL = """
            {
              "parent": "minecraft:item/generated",
              "textures": {"layer0": "fieldkit:item/$texture"},
              "overrides": [$overrides]
            }
            """;

    private static final String COMPASS_OVERRIDE = """
            {"predicate": {"angle": $angle}, "model": "fieldkit:item/$model"}
            """;

    private static final String COMPASS_FRAME_MODEL = """
            {
              "parent": "minecraft:item/generated",
              "textures": {"layer0": "fieldkit:item/$texture"}
            }
            """;

    private static final String COMPASS_CRAFTING = """
            {
              "type": "minecraft:crafting_shaped",
              "category": "equipment",
              "key": {
                "B": {"tag": "cobblemon:berries"},
                "C": {"item": "minecraft:compass"}
              },
              "pattern": [" B ", "BCB", " B "],
              "result": {"count": 1, "id": "fieldkit:berry_compass"}
            }
            """;

    private static final String COMPASS_ADVANCEMENT = """
            {
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_berry": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "#cobblemon:berries"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "fieldkit:berry_compass"}
                }
              },
              "requirements": [["has_the_recipe", "has_berry"]],
              "rewards": {"recipes": ["fieldkit:berry_compass"]}
            }
            """;

    private static final String REPEL_CANDLE = FieldKitBlocks.REPEL_CANDLE_NAME;

    private static final Map<String, String> CANDLE_TEMPLATES = Map.of(
            "one_candle", "template_candle",
            "two_candles", "template_two_candles",
            "three_candles", "template_three_candles",
            "four_candles", "template_four_candles");

    private static final String CANDLE_BLOCKSTATE = """
            {
              "variants": {
                "candles=1,lit=false": {"model": "fieldkit:block/repel_candle_one_candle"},
                "candles=1,lit=true": {"model": "fieldkit:block/repel_candle_one_candle_lit"},
                "candles=2,lit=false": {"model": "fieldkit:block/repel_candle_two_candles"},
                "candles=2,lit=true": {"model": "fieldkit:block/repel_candle_two_candles_lit"},
                "candles=3,lit=false": {"model": "fieldkit:block/repel_candle_three_candles"},
                "candles=3,lit=true": {"model": "fieldkit:block/repel_candle_three_candles_lit"},
                "candles=4,lit=false": {"model": "fieldkit:block/repel_candle_four_candles"},
                "candles=4,lit=true": {"model": "fieldkit:block/repel_candle_four_candles_lit"}
              }
            }
            """;

    private static final String CANDLE_MODEL = """
            {
              "parent": "minecraft:block/$parent",
              "textures": {
                "all": "fieldkit:block/$texture",
                "particle": "fieldkit:block/$texture"
              }
            }
            """;

    private static final String CANDLE_ITEM_MODEL = """
            {
              "parent": "minecraft:item/generated",
              "textures": {"layer0": "fieldkit:item/repel_candle"}
            }
            """;

    private static final String CANDLE_COUNT = """
            {
              "function": "minecraft:set_count",
              "add": false,
              "count": $count,
              "conditions": [{
                "condition": "minecraft:block_state_property",
                "block": "fieldkit:repel_candle",
                "properties": {"candles": "$count"}
              }]
            }
            """;

    private static final String CANDLE_LOOT_TABLE = """
            {
              "type": "minecraft:block",
              "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                  "type": "minecraft:item",
                  "name": "fieldkit:repel_candle",
                  "functions": [$counts, {"function": "minecraft:explosion_decay"}]
                }]
              }]
            }
            """;

    private static final String CANDLE_CRAFTING = """
            {
              "type": "minecraft:crafting_shapeless",
              "category": "misc",
              "ingredients": [{"tag": "minecraft:candles"}, {"item": "minecraft:fermented_spider_eye"}],
              "result": {"count": 1, "id": "fieldkit:repel_candle"}
            }
            """;

    private static final String CANDLE_ADVANCEMENT = """
            {
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_candle": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "#minecraft:candles"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "fieldkit:repel_candle"}
                }
              },
              "requirements": [["has_the_recipe", "has_candle"]],
              "rewards": {"recipes": ["fieldkit:repel_candle"]}
            }
            """;

    private final FabricDataOutput output;

    public FieldKitProvider(FabricDataOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> files = new ArrayList<>();
        berryCompass(cache, files);
        repelCandle(cache, files);
        return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
    }

    private void repelCandle(CachedOutput cache, List<CompletableFuture<?>> files) {
        PackOutput.Target assets = PackOutput.Target.RESOURCE_PACK;
        PackOutput.Target data = PackOutput.Target.DATA_PACK;

        List<String> counts = new ArrayList<>();
        for (int count = 2; count <= 4; count++) {
            counts.add(CANDLE_COUNT.replace("$count", String.valueOf(count)));
        }

        CANDLE_TEMPLATES.forEach((suffix, parent) -> {
            String model = CANDLE_MODEL.replace("$parent", parent);
            String name = REPEL_CANDLE + "_" + suffix;
            files.add(save(cache, assets, "models/block", name, model.replace("$texture", REPEL_CANDLE)));
            files.add(save(cache, assets, "models/block", name + "_lit", model.replace("$texture", REPEL_CANDLE + "_lit")));
        });

        files.add(save(cache, assets, "blockstates", REPEL_CANDLE, CANDLE_BLOCKSTATE));
        files.add(save(cache, assets, "models/item", REPEL_CANDLE, CANDLE_ITEM_MODEL));
        files.add(save(cache, data, "loot_table/blocks", REPEL_CANDLE, CANDLE_LOOT_TABLE.replace("$counts", String.join(",", counts))));
        files.add(save(cache, data, "recipe", REPEL_CANDLE, CANDLE_CRAFTING));
        files.add(save(cache, data, "advancement/recipes/misc", REPEL_CANDLE, CANDLE_ADVANCEMENT));
    }

    private void berryCompass(CachedOutput cache, List<CompletableFuture<?>> files) {
        PackOutput.Target assets = PackOutput.Target.RESOURCE_PACK;
        PackOutput.Target data = PackOutput.Target.DATA_PACK;

        List<String> overrides = new ArrayList<>();
        for (int i = 0; i <= COMPASS_FRAMES; i++) {
            int frame = (FIRST_COMPASS_FRAME + i) % COMPASS_FRAMES;
            float angle = i == 0 ? 0.0F : (2 * i - 1) / (2.0F * COMPASS_FRAMES);
            String model = frame == FIRST_COMPASS_FRAME ? BERRY_COMPASS : frameName(frame);
            overrides.add(COMPASS_OVERRIDE.replace("$angle", String.valueOf(angle)).replace("$model", model));
        }
        files.add(save(cache, assets, "models/item", BERRY_COMPASS, COMPASS_MODEL
                .replace("$texture", frameName(FIRST_COMPASS_FRAME))
                .replace("$overrides", String.join(",", overrides))));

        for (int frame = 0; frame < COMPASS_FRAMES; frame++) {
            if (frame == FIRST_COMPASS_FRAME) continue;
            files.add(save(cache, assets, "models/item", frameName(frame), COMPASS_FRAME_MODEL.replace("$texture", frameName(frame))));
        }

        files.add(save(cache, data, "recipe", BERRY_COMPASS, COMPASS_CRAFTING));
        files.add(save(cache, data, "advancement/recipes/tools", BERRY_COMPASS, COMPASS_ADVANCEMENT));
    }

    private static String frameName(int frame) {
        return String.format(Locale.ROOT, "%s_%02d", BERRY_COMPASS, frame);
    }

    private CompletableFuture<?> save(CachedOutput cache, PackOutput.Target target, String folder, String name, String json) {
        return DataProvider.saveStable(cache, JsonParser.parseString(json), output.createPathProvider(target, folder).json(FieldKit.id(name)));
    }

    @Override
    public String getName() {
        return "Field Kit";
    }
}