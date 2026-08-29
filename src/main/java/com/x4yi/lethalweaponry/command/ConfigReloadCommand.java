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
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.Style;
import net.minecraft.entity.player.EntityPlayerMP;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
public class ConfigReloadCommand extends CommandBase {
    private static Set<UUID> pendingApprovals = new HashSet<>();
    private static boolean resetVoteActive = false;
    @Override
    public String getName() {
        return "lethalweaponry";
    }
    @Override
    public String getUsage(ICommandSender sender) {
        return "/lethalweaponry <reload|reset|confirm_reset>";
    }
    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length > 0) {
            String sub = args[0].toLowerCase();
            if (sub.equals("reload")) {
                ConfigManager.reload();
                syncConfigs(sender);
                sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "[LethalWeaponry] Configuration reloaded and synchronized with all clients."));
            } else if (sub.equals("reset")) {
                if (!sender.canUseCommand(4, "")) {
                    sender.sendMessage(new TextComponentString(TextFormatting.RED + "You must be OP level 4 to initiate a config reset."));
                    return;
                }
                resetVoteActive = true;
                pendingApprovals.clear();
                int op4Count = 0;
                for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
                    if (p.canUseCommand(4, "")) {
                        pendingApprovals.add(p.getUniqueID());
                        op4Count++;
                        TextComponentString msg = new TextComponentString(TextFormatting.YELLOW + "[LethalWeaponry] " + sender.getName() + " requested a full config reset. ");
                        TextComponentString accept = new TextComponentString(TextFormatting.GREEN + "[ACCEPT]");
                        accept.setStyle(new Style().setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/lethalweaponry confirm_reset")));
                        msg.appendSibling(accept);
                        p.sendMessage(msg);
                    }
                }
                if (op4Count == 0) {
                    executeReset(server);
                }
            } else if (sub.equals("confirm_reset")) {
                if (!sender.canUseCommand(4, "")) {
                    sender.sendMessage(new TextComponentString(TextFormatting.RED + "You must be OP level 4 to vote."));
                    return;
                }
                if (!resetVoteActive) {
                    sender.sendMessage(new TextComponentString(TextFormatting.RED + "No reset vote is currently active."));
                    return;
                }
                if (sender instanceof EntityPlayerMP) {
                    UUID uuid = ((EntityPlayerMP) sender).getUniqueID();
                    if (pendingApprovals.remove(uuid)) {
                        sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "You have accepted the reset request."));
                        if (pendingApprovals.isEmpty()) {
                            executeReset(server);
                        }
                    } else {
                        sender.sendMessage(new TextComponentString(TextFormatting.RED + "You have already voted or are not eligible."));
                    }
                } else {
                    executeReset(server);
                }
            } else {
                sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Usage: /lethalweaponry <reload|reset|confirm_reset>"));
            }
        } else {
            sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Usage: /lethalweaponry <reload|reset|confirm_reset>"));
        }
    }
    private void executeReset(MinecraftServer server) {
        resetVoteActive = false;
        pendingApprovals.clear();
        ConfigManager.resetAll();
        syncConfigs(server);
        server.getPlayerList().sendMessage(new TextComponentString(TextFormatting.GOLD + "[LethalWeaponry] " + TextFormatting.WHITE + "Server configuration has been restored to defaults."));
    }
    private void syncConfigs(ICommandSender sender) {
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
        JsonObject scytheMats = new JsonObject();
        for (java.util.Map.Entry<String, com.x4yi.lethalweaponry.config.ScytheConfig.ScytheMaterialEntry> entry : com.x4yi.lethalweaponry.config.ScytheConfig.getAllMaterials().entrySet()) {
            scytheMats.add(entry.getKey(), entry.getValue().toJson());
        }
        JsonObject scytheJson = new JsonObject();
        scytheJson.add("materials", scytheMats);
        itemsJson.add("scythe", scytheJson);
        JsonObject cbMats = new JsonObject();
        for (java.util.Map.Entry<String, com.x4yi.lethalweaponry.config.ChainBladeConfig.ChainBladeMaterialEntry> entry : com.x4yi.lethalweaponry.config.ChainBladeConfig.getAllMaterials().entrySet()) {
            cbMats.add(entry.getKey(), entry.getValue().toJson());
        }
        JsonObject cbJson = new JsonObject();
        cbJson.add("materials", cbMats);
        itemsJson.add("chainblade", cbJson);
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
        ModNetworkHandler.INSTANCE.sendToAll(new PacketSyncConfig(itemsStr, serverStr, enchantsStr, compatStr));
    }
    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }
}