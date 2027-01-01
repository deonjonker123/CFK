package com.misterd.fieldkit.util;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.block.custom.RepelCandleBlock;
import com.misterd.fieldkit.item.custom.BerryCompassItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class FieldKitFeatures {
    public static boolean isEnabled(Item item) {
        if (item instanceof BerryCompassItem) return FieldKit.config().berryCompass;
        if (Block.byItem(item) instanceof RepelCandleBlock) return FieldKit.config().repelCandle;
        return true;
    }
}