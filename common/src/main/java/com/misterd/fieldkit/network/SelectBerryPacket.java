package com.misterd.fieldkit.network;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.compat.cobblemon.WildBerries;
import com.misterd.fieldkit.item.custom.BerryCompassItem;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public record SelectBerryPacket(boolean mainHand, ResourceLocation berry) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SelectBerryPacket> TYPE =
            new CustomPacketPayload.Type<>(FieldKit.id("select_berry"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectBerryPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SelectBerryPacket::mainHand,
            ResourceLocation.STREAM_CODEC, SelectBerryPacket::berry,
            SelectBerryPacket::new);

    @Override
    public CustomPacketPayload.Type<SelectBerryPacket> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, SelectBerryPacket packet) {
        if (!FieldKit.config().berryCompass || !Balm.isModLoaded(FieldKit.COBBLEMON)) return;

        ItemStack stack = player.getItemInHand(packet.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        if (!(stack.getItem() instanceof BerryCompassItem) || !WildBerries.contains(packet.berry())) return;

        BerryCompassItem.selectBerry(stack, player, packet.berry());
    }
}