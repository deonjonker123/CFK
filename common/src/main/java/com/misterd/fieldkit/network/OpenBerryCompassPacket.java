package com.misterd.fieldkit.network;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.client.FieldKitClient;
import com.misterd.fieldkit.util.WildBerry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public record OpenBerryCompassPacket(boolean mainHand, List<WildBerry> berries) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenBerryCompassPacket> TYPE =
            new CustomPacketPayload.Type<>(FieldKit.id("open_berry_compass"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBerryCompassPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, OpenBerryCompassPacket::mainHand,
            WildBerry.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenBerryCompassPacket::berries,
            OpenBerryCompassPacket::new);

    @Override
    public CustomPacketPayload.Type<OpenBerryCompassPacket> type() {
        return TYPE;
    }

    public static void handle(Player player, OpenBerryCompassPacket packet) {
        FieldKitClient.openBerryCompass(packet.mainHand(), packet.berries());
    }
}