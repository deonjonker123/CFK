package com.misterd.fieldkit.client;

import com.misterd.fieldkit.client.gui.BerryCompassScreen;
import com.misterd.fieldkit.item.FieldKitDataComponents;
import com.misterd.fieldkit.item.FieldKitItems;
import com.misterd.fieldkit.item.custom.BerryCompassItem;
import com.misterd.fieldkit.util.WildBerry;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class FieldKitClient {

    public static void initialize(BalmClientRegistrars registrars) {
        BerryCompassItem.setViewer(() -> Minecraft.getInstance().player);

        registrars.itemProperties(registrar -> registrar.register(FieldKitItems.BERRY_COMPASS,
                ResourceLocation.withDefaultNamespace("angle"), new CompassItemPropertyFunction(
                        (level, stack, entity) -> stack.get(FieldKitDataComponents.BERRY_TARGET.value()))));
    }

    public static void openBerryCompass(boolean mainHand, List<WildBerry> berries) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        ItemStack compass = minecraft.player.getItemInHand(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        minecraft.setScreen(new BerryCompassScreen(mainHand, berries, compass.get(FieldKitDataComponents.BERRY.value())));
    }
}