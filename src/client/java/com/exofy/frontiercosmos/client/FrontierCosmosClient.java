package com.exofy.frontiercosmos.client;

import com.exofy.frontiercosmos.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class FrontierCosmosClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.RESEARCH_STATE,
                (client, handler, buf, responseSender) -> {
                    int size = buf.readVarInt();
                    java.util.Map<String, Integer> progress = new java.util.HashMap<>();
                    for (int i = 0; i < size; i++) {
                        progress.put(buf.readString(64), buf.readVarInt());
                    }
                    client.execute(() -> progress.forEach(TelescopeScreen::updateResearchProgress));
                });

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_TELESCOPE,
                (client, handler, buf, responseSender) -> {
                    int tier = buf.readVarInt();
                    net.minecraft.util.math.BlockPos telescopePos = buf.readBlockPos();
                    client.execute(() -> client.setScreen(new TelescopeScreen(tier, telescopePos)));
                });
    }
}
