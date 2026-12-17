package com.exofy.frontiercosmos.client;

import com.exofy.frontiercosmos.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class FrontierCosmosClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_TELESCOPE,
                (client, handler, buf, responseSender) -> {
                    int tier = buf.readVarInt();
                    net.minecraft.util.math.BlockPos telescopePos = buf.readBlockPos();
                    client.execute(() -> client.setScreen(new TelescopeScreen(tier, telescopePos)));
                });
    }
}
