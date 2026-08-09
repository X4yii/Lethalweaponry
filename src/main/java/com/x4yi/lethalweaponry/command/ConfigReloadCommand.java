package com.x4yi.lethalweaponry.command;
import com.x4yi.lethalweaponry.config.ConfigManager;
import com.x4yi.lethalweaponry.config.ServerConfig;
import com.x4yi.lethalweaponry.config.KatanaConfig;
import com.x4yi.lethalweaponry.config.WarHammerConfig;
import com.x4yi.lethalweaponry.network.ModNetworkHandler;
import com.x4yi.lethalweaponry.network.PacketSyncConfig;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
public class ConfigReloadCommand extends CommandBase {
    @Override
    public String getName() {
        return "lethalweaponry";
    }
    @Override
    public String getUsage(ICommandSender sender) {
        return "/lethalweaponry reload";
    }
    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            ConfigManager.reload();
            ServerConfig.load();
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
            ModNetworkHandler.INSTANCE.sendToAll(new PacketSyncConfig(itemsStr, serverStr));
            sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "[LethalWeaponry] Configuration reloaded and synchronized with all clients."));
        } else {
            sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Usage: /lethalweaponry reload"));
        }
    }
    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }
}