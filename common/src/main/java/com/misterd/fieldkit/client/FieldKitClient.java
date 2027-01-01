package com.misterd.fieldkit.client;

import com.misterd.fieldkit.item.FieldKitDataComponents;
import com.misterd.fieldkit.item.FieldKitItems;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;

public class FieldKitClient {

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.itemProperties(registrar -> registrar.register(FieldKitItems.BERRY_COMPASS,
                ResourceLocation.withDefaultNamespace("angle"), new CompassItemPropertyFunction(
                        (level, stack, entity) -> stack.get(FieldKitDataComponents.BERRY_TARGET.value()))));
    }
}