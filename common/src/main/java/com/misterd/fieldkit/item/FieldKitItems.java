package com.misterd.fieldkit.item;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.item.custom.BerryCompassItem;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class FieldKitItems {
    public static final String BERRY_COMPASS_NAME = "berry_compass";

    public static final DeferredItem BERRY_COMPASS = registerItem(BERRY_COMPASS_NAME, p -> new BerryCompassItem(p.stacksTo(1)));

    private static DeferredItem registerItem(String name, Function<Item.Properties, Item> function) {
        return FieldKit.items.register(name, function).asDeferredItem();
    }

    public static void register() {}
}