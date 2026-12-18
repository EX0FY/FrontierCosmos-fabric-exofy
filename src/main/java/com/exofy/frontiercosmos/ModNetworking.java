package com.exofy.frontiercosmos;

import com.exofy.frontiercosmos.astronomy.CelestialCatalog;
import com.exofy.frontiercosmos.astronomy.ResearchManager;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ModNetworking {
    public static final Identifier OPEN_TELESCOPE = FrontierCosmos.id("open_telescope");
    public static final Identifier RESEARCH_OBJECT = FrontierCosmos.id("research_object");
    public static final Identifier RESEARCH_STATE = FrontierCosmos.id("research_state");
    public static final Identifier OPEN_JOURNAL = FrontierCosmos.id("open_journal");
    private static final Map<UUID, Map<String, Long>> LAST_RESEARCH = new HashMap<>();
    private ModNetworking() {}
    public static PacketByteBuf createOpenPayload(int tier, BlockPos pos) {
        PacketByteBuf buf=PacketByteBufs.create(); buf.writeVarInt(tier); buf.writeBlockPos(pos); return buf;
    }
    public static PacketByteBuf createResearchPayload(String objectId, BlockPos telescopePos) {
        PacketByteBuf buf=PacketByteBufs.create(); buf.writeString(objectId,64); buf.writeBlockPos(telescopePos); return buf;
    }
    public static PacketByteBuf createResearchStatePayload(ServerPlayerEntity player) {
        Map<String,Integer> progress=ResearchManager.getAllProgress(player);
        PacketByteBuf buf=PacketByteBufs.create(); buf.writeVarInt(progress.size());
        for(Map.Entry<String,Integer> entry:progress.entrySet()){buf.writeString(entry.getKey(),64);buf.writeVarInt(entry.getValue());}
        buf.writeVarInt(ResearchManager.getExperience(player));
        buf.writeVarInt(ResearchManager.getLevel(player));
        return buf;
    }
    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(RESEARCH_OBJECT,(server,player,handler,buf,responseSender)->{
            String objectId=buf.readString(64); BlockPos pos=buf.readBlockPos();
            server.execute(()->processResearch(player,objectId,pos));
        });
    }
    private static void processResearch(ServerPlayerEntity player,String objectId,BlockPos telescopePos) {
        var object=CelestialCatalog.get(objectId);
        if(object==null||!player.getWorld().isChunkLoaded(telescopePos))return;
        if(player.squaredDistanceTo(telescopePos.getX()+0.5,telescopePos.getY()+0.5,telescopePos.getZ()+0.5)>64.0){
            player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.research.too_far"),true);return;}
        var block=player.getWorld().getBlockState(telescopePos).getBlock();
        if(!(block instanceof TelescopeBlock telescope)){player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.research.no_telescope"),true);return;}
        long time=player.getWorld().getTimeOfDay()%24000L;
        if(time<13000L||time>23000L){player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.telescope.daytime"),true);return;}
        if(telescope.getTier()<object.requiredTier()){player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.research.tier_required"),true);return;}
        long now=player.getWorld().getTime();
        Map<String,Long> cooldowns=LAST_RESEARCH.computeIfAbsent(player.getUuid(),ignored->new HashMap<>());
        long previous=cooldowns.getOrDefault(objectId,Long.MIN_VALUE/2); if(now-previous<40L)return; cooldowns.put(objectId,now);
        int previousProgress=ResearchManager.getProgress(player,objectId);
        int amount=switch(object.category()){case "constellation"->100;case "star"->20;case "planet","satellite","comet"->10;default->5;};
        String quality;
        if (player.getWorld().isThundering()) {
            amount = Math.max(1, amount / 3);
            quality = "§cнизкое";
        } else if (player.getWorld().isRaining()) {
            amount = Math.max(1, amount * 2 / 3);
            quality = "§eсреднее";
        } else {
            quality = "§aвысокое";
        }
        int tierBonus = Math.max(0, telescope.getTier() - object.requiredTier());
        amount += amount * tierBonus / 10;
        int updated=ResearchManager.addResearch(player,objectId,telescope.getTier(),amount);
        player.sendMessage(net.minecraft.text.Text.literal("§7Качество наблюдения: " + quality
                + " §8| §b+" + amount + " опыта астронома"), true);
        ServerPlayNetworking.send(player,RESEARCH_STATE,createResearchStatePayload(player));
        if(previousProgress<100&&updated>=100){net.minecraft.item.ItemStack reward=new net.minecraft.item.ItemStack(ModItems.STARDUST);
            if(!player.getInventory().insertStack(reward))player.dropItem(reward,false);
            player.sendMessage(net.minecraft.text.Text.literal("Полное открытие: "+object.name()+" — получена звёздная пыль."),true);}
    }
}