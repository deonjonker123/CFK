package com.misterd.fieldkit.util;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record CrossbredBerry(ResourceLocation id, List<Parents> parents) {

    public record Parents(ResourceLocation first, ResourceLocation second) {
        public static Parents of(ResourceLocation berry, ResourceLocation partner) {
            return berry.compareTo(partner) <= 0 ? new Parents(berry, partner) : new Parents(partner, berry);
        }
    }
}