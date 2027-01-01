package com.misterd.fieldkit.item;

import com.misterd.fieldkit.FieldKit;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;

public class FieldKitDataComponents {
    public static final Holder<DataComponentType<ResourceLocation>> BERRY = FieldKit.dataComponents.register("berry",
            ResourceLocation.CODEC, ResourceLocation.STREAM_CODEC).asHolder();

    public static final Holder<DataComponentType<GlobalPos>> BERRY_TARGET = FieldKit.dataComponents.register("berry_target",
            GlobalPos.CODEC, GlobalPos.STREAM_CODEC).asHolder();

    public static void register() {}
}