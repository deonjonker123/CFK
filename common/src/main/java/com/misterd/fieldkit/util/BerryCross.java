package com.misterd.fieldkit.util;

import net.minecraft.resources.ResourceLocation;

public record BerryCross(ResourceLocation result, ResourceLocation first, ResourceLocation second) {
    public static BerryCross of(ResourceLocation result, ResourceLocation berry, ResourceLocation partner) {
        return berry.compareTo(partner) <= 0 ? new BerryCross(result, berry, partner) : new BerryCross(result, partner, berry);
    }
}