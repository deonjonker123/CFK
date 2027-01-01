package com.misterd.fieldkit.network;

import net.blay09.mods.balm.api.Balm;

public class FieldKitNetwork {
    public static void register() {
        Balm.networking().registerClientboundPacket(OpenBerryCompassPacket.TYPE, OpenBerryCompassPacket.class,
                OpenBerryCompassPacket.STREAM_CODEC, OpenBerryCompassPacket::handle);
        Balm.networking().registerServerboundPacket(SelectBerryPacket.TYPE, SelectBerryPacket.class,
                SelectBerryPacket.STREAM_CODEC, SelectBerryPacket::handle);
    }
}