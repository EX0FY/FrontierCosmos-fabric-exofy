package com.exofy.frontiercosmos.client;

import com.exofy.frontiercosmos.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import java.util.HashMap;
import java.util.Map;

public final class FrontierCosmosClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        TelescopeHud.initialize();
        CelestialSkyRenderer.initialize();
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.RESEARCH_STATE,(client,handler,buf,responseSender)->{
            Map<String,Integer> progress=readProgress(buf);
            int experience=buf.readVarInt();
            int level=buf.readVarInt();
            client.execute(()->TelescopeHud.replaceResearchProgress(progress, experience, level));
        });
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_JOURNAL,(client,handler,buf,responseSender)->{
            Map<String,Integer> progress=readProgress(buf);
            client.execute(()->client.setScreen(new AstronomyJournalScreen(progress)));
        });
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_TELESCOPE,(client,handler,buf,responseSender)->{
            int tier=buf.readVarInt(); net.minecraft.util.math.BlockPos pos=buf.readBlockPos();
            client.execute(()->TelescopeHud.open(client,tier,pos));
        });
    }
    private static Map<String,Integer> readProgress(net.minecraft.network.PacketByteBuf buf){
        int size=buf.readVarInt(); Map<String,Integer> progress=new HashMap<>();
        for(int i=0;i<size;i++)progress.put(buf.readString(64),buf.readVarInt()); return progress;
    }
}