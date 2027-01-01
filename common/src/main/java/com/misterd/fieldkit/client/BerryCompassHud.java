package com.misterd.fieldkit.client;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.item.custom.BerryCompassItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.OptionalInt;

public class BerryCompassHud {
    private static final int BOTTOM_OFFSET = 44;
    private static final int ICON_SIZE = 16;
    private static final int GAP = 4;
    private static final int TEXT_COLOR = 0xFFFFFF;

    public static void draw(GuiGraphics graphics) {
        if (!FieldKit.config().berryCompass || !FieldKit.config().compassHud) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        for (InteractionHand hand : InteractionHand.values()) {
            if (drawCompass(graphics, player, player.getItemInHand(hand))) return;
        }
    }

    private static boolean drawCompass(GuiGraphics graphics, LocalPlayer player, ItemStack compass) {
        if (!(compass.getItem() instanceof BerryCompassItem)) return false;

        Block berry = BerryCompassItem.getBerry(compass);
        OptionalInt distance = BerryCompassItem.getDistance(compass, player);
        if (berry == null || distance.isEmpty()) return false;

        Font font = Minecraft.getInstance().font;
        Component text = Component.translatable("gui.fieldkit.berry_compass", BerryCompassItem.getBerryName(berry), distance.getAsInt());
        ItemStack icon = new ItemStack(BuiltInRegistries.ITEM.get(BuiltInRegistries.BLOCK.getKey(berry)));

        int left = (graphics.guiWidth() - ICON_SIZE - GAP - font.width(text)) / 2;
        int top = graphics.guiHeight() - BOTTOM_OFFSET;
        graphics.renderItem(icon, left, top);
        graphics.drawString(font, text, left + ICON_SIZE + GAP, top + (ICON_SIZE - font.lineHeight) / 2 + 1, TEXT_COLOR, true);
        return true;
    }
}