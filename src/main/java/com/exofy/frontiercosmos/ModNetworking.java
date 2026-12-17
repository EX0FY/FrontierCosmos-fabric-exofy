package com.exofy.frontiercosmos;

import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.util.Identifier;

public final class ModNetworking {
    public static final Identifier OPEN_TELESCOPE = FrontierCosmos.id("open_telescope");

    private ModNetworking() {}

    public static PacketByteBuf createOpenPayload(int tier) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(tier);
        return buf;
    }
}
