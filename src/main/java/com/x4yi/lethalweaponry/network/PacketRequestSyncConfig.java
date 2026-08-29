package com.x4yi.lethalweaponry.network;
import com.x4yi.lethalweaponry.config.ServerConfig;
import com.x4yi.lethalweaponry.config.KatanaConfig;
import com.x4yi.lethalweaponry.config.WarHammerConfig;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
public class PacketRequestSyncConfig implements IMessage {
    public PacketRequestSyncConfig() {}
    @Override
    public void fromBytes(ByteBuf buf) {}
    @Override
    public void toBytes(ByteBuf buf) {}
    public static class Handler implements IMessageHandler<PacketRequestSyncConfig, IMessage> {
        @Override
        public IMessage onMessage(PacketRequestSyncConfig message, MessageContext ctx) {
            if (ctx.side != Side.SERVER) return null;
            EntityPlayerMP player = ctx.getServerHandler().player;
            if (player == null) return null;
            player.getServerWorld().addScheduledTask(() -> {
                JsonObject itemsJson = new JsonObject();
                JsonObject whMats = new JsonObject();
                for (java.util.Map.Entry<String, WarHammerConfig.WarHammerMaterialEntry> entry : WarHammerConfig.getAllMaterials().entrySet()) {
                    whMats.add(entry.getKey(), entry.getValue().toJson());
                }
                JsonObject warhammerJson = new JsonObject();
                warhammerJson.add("materials", whMats);
                itemsJson.add("warhammer", warhammerJson);
                JsonObject shMats = new JsonObject();
                for (java.util.Map.Entry<String, KatanaConfig.KatanaMaterialEntry> entry : KatanaConfig.getAllMaterials().entrySet()) {
                    shMats.add(entry.getKey(), entry.getValue().toJson());
                }
                JsonObject katanaJson = new JsonObject();
                katanaJson.add("materials", shMats);
                itemsJson.add("katana", katanaJson);
                JsonObject serverJson = new JsonObject();
                serverJson.addProperty("configVersion", com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
                JsonObject whServer = new JsonObject();
                whServer.addProperty("stunDurationMultiplier", ServerConfig.warhammerStunDurationMultiplier);
                whServer.addProperty("enableAOE", ServerConfig.warhammerEnableAOE);
                whServer.addProperty("enableStun", ServerConfig.warhammerEnableStun);
                serverJson.add("warhammer", whServer);
                JsonObject shServer = new JsonObject();
                shServer.addProperty("bleedingDamageMultiplier", ServerConfig.katanaBleedingDamageMultiplier);
                shServer.addProperty("bleedingDurationMultiplier", ServerConfig.katanaBleedingDurationMultiplier);
                shServer.addProperty("bloodPactRangeMultiplier", ServerConfig.katanaBloodPactRangeMultiplier);
                shServer.addProperty("bloodPactDrainMultiplier", ServerConfig.katanaBloodPactDrainMultiplier);
                shServer.addProperty("enableBleeding", ServerConfig.katanaEnableBleeding);
                shServer.addProperty("enableBloodPact", ServerConfig.katanaEnableBloodPact);
                serverJson.add("katana", shServer);
                Gson gson = new Gson();
                String itemsStr = gson.toJson(itemsJson);
                String serverStr = gson.toJson(serverJson);
                String enchantsStr = com.x4yi.lethalweaponry.config.EnchantmentConfig.toJson().toString();
                String compatStr = com.x4yi.lethalweaponry.config.CompatConfig.toJson().toString();
                ModNetworkHandler.INSTANCE.sendTo(new PacketSyncConfig(itemsStr, serverStr, enchantsStr, compatStr), player);
            });
            return null;
        }
    }
}