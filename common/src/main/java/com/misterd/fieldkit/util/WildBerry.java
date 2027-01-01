package com.misterd.fieldkit.util;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public record WildBerry(ResourceLocation id, List<ResourceLocation> biomes) {
    private static final String BIOME_PREFIX = "is_";

    public static final StreamCodec<ByteBuf, WildBerry> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, WildBerry::id,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), WildBerry::biomes,
            WildBerry::new);

    public String getName() {
        return getName(id);
    }

    public static String getName(ResourceLocation berry) {
        return Component.translatable(berry.toLanguageKey("item")).getString();
    }

    public String getBiomeNames() {
        if (biomes.isEmpty()) return Component.translatable("gui.fieldkit.berry_compass.any_biome").getString();
        return biomes.stream().map(WildBerry::getBiomeName).collect(Collectors.joining(", "));
    }

    private static String getBiomeName(ResourceLocation biome) {
        String path = biome.getPath().substring(biome.getPath().lastIndexOf('/') + 1);
        String name = path.startsWith(BIOME_PREFIX) ? path.substring(BIOME_PREFIX.length()) : path;
        return Arrays.stream(name.split("_"))
                .filter(word -> !word.isEmpty())
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}