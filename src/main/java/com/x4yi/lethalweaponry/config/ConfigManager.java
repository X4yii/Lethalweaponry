package com.x4yi.lethalweaponry.config;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import java.io.*;
public class ConfigManager {
    private static final String CONFIG_DIR = "lethalweaponry";
    public static final String ITEMS_CFG = "items.json";
    public static final String SERVER_CFG = "server.json";
    public static final String CLIENT_CFG = "client.json";
    public static final String ENCHANTS_CFG = "enchants.json";
    public static final String COMPAT_CFG = "compat.json";
    private static File configDir;
    private static File itemsFile;
    private static File serverFile;
    private static File clientFile;
    private static File enchantsFile;
    private static File compatFile;
    public static void init(FMLPreInitializationEvent event) {
        configDir = new File(event.getModConfigurationDirectory(), CONFIG_DIR);
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        itemsFile = new File(configDir, ITEMS_CFG);
        serverFile = new File(configDir, SERVER_CFG);
        clientFile = new File(configDir, CLIENT_CFG);
        enchantsFile = new File(configDir, ENCHANTS_CFG);
        compatFile = new File(configDir, COMPAT_CFG);
        copyDefaultsIfMissing();
        ConfigUpdater.updateConfigs(configDir, com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
        WarHammerConfig.load();
        KatanaConfig.load();
        ScytheConfig.load();
        ChainBladeConfig.load();
        ServerConfig.load();
        ClientConfig.load();
        EnchantmentConfig.load();
        CompatConfig.loadFromJson(loadCompat());
    }
    private static void copyDefaultsIfMissing() {
        if (!itemsFile.exists()) {
            createDefaultItems();
        }
        createDefaultServer();
        createDefaultClient();
        createDefaultEnchants();
        createDefaultCompat();
    }
    private static void createDefaultItems() {
        JsonObject items = new JsonObject();
        JsonObject warhammer = ConfigLoader.loadConfig("assets/lethalweaponry/config/warhammer_stats.json");
        if (warhammer != null) {
            items.add("warhammer", warhammer);
        }
        JsonObject katana = ConfigLoader.loadConfig("assets/lethalweaponry/config/katana_stats.json");
        if (katana != null) {
            items.add("katana", katana);
        }
        JsonObject scythe = ConfigLoader.loadConfig("assets/lethalweaponry/config/scythe_stats.json");
        if (scythe != null) {
            items.add("scythe", scythe);
        }
        JsonObject chainblade = ConfigLoader.loadConfig("assets/lethalweaponry/config/chainblade_stats.json");
        if (chainblade != null) {
            items.add("chainblade", chainblade);
        }
        saveJson(itemsFile, items);
    }
    private static void createDefaultServer() {
        if (!serverFile.exists()) {
            JsonObject server = new JsonObject();
            server.addProperty("configVersion", com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
            JsonObject warhammer = new JsonObject();
            warhammer.addProperty("stunDurationMultiplier", 1.0);
            warhammer.addProperty("enableAOE", true);
            warhammer.addProperty("enableStun", true);
            warhammer.addProperty("serverAoeParticleSyncDistance", 64.0);
            server.add("warhammer", warhammer);
            JsonObject katana = new JsonObject();
            katana.addProperty("bleedingDamageMultiplier", 1.0);
            katana.addProperty("bleedingDurationMultiplier", 1.0);
            katana.addProperty("bloodPactRangeMultiplier", 1.0);
            katana.addProperty("bloodPactDrainMultiplier", 1.0);
            katana.addProperty("enableBleeding", true);
            katana.addProperty("enableBloodPact", true);
            server.add("katana", katana);
            saveJson(serverFile, server);
        }
    }
    private static void createDefaultClient() {
        if (!clientFile.exists()) {
            JsonObject client = new JsonObject();
            client.addProperty("configVersion", com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
            JsonObject aoeParticles = new JsonObject();
            aoeParticles.addProperty("aoeEnabled", true);
            aoeParticles.addProperty("aoeParticleCountMultiplier", 1.0);
            aoeParticles.addProperty("aoeParticleDensityMultiplier", 2.0);
            aoeParticles.addProperty("aoeParticleHeightMultiplier", 1.0);
            client.add("aoeParticles", aoeParticles);
            JsonObject combatVisuals = new JsonObject();
            combatVisuals.addProperty("bloodPactEnabled", true);
            combatVisuals.addProperty("bloodPactParticleCount", 5);
            combatVisuals.addProperty("bleedingParticleEnabled", true);
            client.add("combatVisuals", combatVisuals);
            JsonObject ui = new JsonObject();
            ui.addProperty("uiOverlayPosition", 0);
            ui.addProperty("showDevWarning", true);
            ui.addProperty("showGuideButton", true);
            ui.addProperty("language", "es");
            client.add("ui", ui);
            saveJson(clientFile, client);
        }
    }
    private static void createDefaultEnchants() {
        if (!enchantsFile.exists()) {
            saveJson(enchantsFile, EnchantmentConfig.toJson());
        }
    }
    private static void createDefaultCompat() {
        if (!compatFile.exists()) {
            saveJson(compatFile, CompatConfig.toJson());
        }
    }
    public static void reload() {
        WarHammerConfig.load();
        KatanaConfig.load();
        ScytheConfig.load();
        ChainBladeConfig.load();
        ServerConfig.load();
        ClientConfig.load();
        EnchantmentConfig.load();
        CompatConfig.loadFromJson(loadCompat());
    }
    public static void resetAll() {
        if (serverFile != null && serverFile.exists()) {
            serverFile.delete();
        }
        if (clientFile != null && clientFile.exists()) {
            clientFile.delete();
        }
        if (itemsFile != null && itemsFile.exists()) {
            itemsFile.delete();
        }
        if (enchantsFile != null && enchantsFile.exists()) {
            enchantsFile.delete();
        }
        if (compatFile != null && compatFile.exists()) {
            compatFile.delete();
        }
        reload();
    }
    public static JsonObject loadItems() {
        if (itemsFile != null && !itemsFile.exists()) {
            createDefaultItems();
        }
        return loadJson(itemsFile);
    }
    public static JsonObject loadServer() {
        if (serverFile != null && !serverFile.exists()) {
            createDefaultServer();
        }
        return loadJson(serverFile);
    }
    public static JsonObject loadClient() {
        if (clientFile != null && !clientFile.exists()) {
            createDefaultClient();
        }
        return loadJson(clientFile);
    }
    public static JsonObject loadEnchants() {
        if (enchantsFile != null && !enchantsFile.exists()) {
            createDefaultEnchants();
        }
        return loadJson(enchantsFile);
    }
    public static JsonObject loadCompat() {
        if (compatFile != null && !compatFile.exists()) {
            createDefaultCompat();
        }
        return loadJson(compatFile);
    }
    private static JsonObject loadJson(File file) {
        if (file == null || !file.exists())
            return null;
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), java.nio.charset.StandardCharsets.UTF_8)) {
            Gson gson = new Gson();
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            if (json == null) {
                throw new IOException("JSON structure is empty");
            }
            return json;
        } catch (Exception e) {
            System.err.println("[LethalWeaponry] Failed to load config file: " + file.getAbsolutePath());
            e.printStackTrace();
            try {
                File corruptFile = new File(file.getParentFile(), file.getName() + ".corrupt");
                if (corruptFile.exists()) {
                    corruptFile.delete();
                }
                if (file.renameTo(corruptFile)) {
                    System.err.println("[LethalWeaponry] Renamed corrupt file to: " + corruptFile.getName());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            return null;
        }
    }
    private static void saveJson(File file, JsonObject json) {
        try {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8)) {
                writer.write(gson.toJson(json));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void save() {
        if (configDir == null || itemsFile == null || serverFile == null || clientFile == null || enchantsFile == null || compatFile == null) {
            File baseDir = new File("config");
            configDir = new File(baseDir, CONFIG_DIR);
            if (!configDir.exists()) {
                configDir.mkdirs();
            }
            itemsFile = new File(configDir, ITEMS_CFG);
            serverFile = new File(configDir, SERVER_CFG);
            clientFile = new File(configDir, CLIENT_CFG);
            enchantsFile = new File(configDir, ENCHANTS_CFG);
            compatFile = new File(configDir, COMPAT_CFG);
        }
        JsonObject items = new JsonObject();
        items.addProperty("configVersion", com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
        JsonObject warhammerJson = new JsonObject();
        JsonObject whMats = new JsonObject();
        for (java.util.Map.Entry<String, WarHammerConfig.WarHammerMaterialEntry> entry : WarHammerConfig.getAllMaterials().entrySet()) {
            whMats.add(entry.getKey(), entry.getValue().toJson());
        }
        warhammerJson.add("materials", whMats);
        items.add("warhammer", warhammerJson);
        JsonObject katanaJson = new JsonObject();
        JsonObject katanaMats = new JsonObject();
        for (java.util.Map.Entry<String, KatanaConfig.KatanaMaterialEntry> entry : KatanaConfig.getAllMaterials().entrySet()) {
            katanaMats.add(entry.getKey(), entry.getValue().toJson());
        }
        katanaJson.add("materials", katanaMats);
        items.add("katana", katanaJson);
        JsonObject scytheJson = new JsonObject();
        JsonObject scytheMats = new JsonObject();
        for (java.util.Map.Entry<String, ScytheConfig.ScytheMaterialEntry> entry : ScytheConfig.getAllMaterials().entrySet()) {
            scytheMats.add(entry.getKey(), entry.getValue().toJson());
        }
        scytheJson.add("materials", scytheMats);
        items.add("scythe", scytheJson);
        JsonObject cbJson = new JsonObject();
        JsonObject cbMats = new JsonObject();
        for (java.util.Map.Entry<String, ChainBladeConfig.ChainBladeMaterialEntry> entry : ChainBladeConfig.getAllMaterials().entrySet()) {
            cbMats.add(entry.getKey(), entry.getValue().toJson());
        }
        cbJson.add("materials", cbMats);
        items.add("chainblade", cbJson);
        saveJson(itemsFile, items);
        saveJson(serverFile, ServerConfig.toJson());
        saveJson(clientFile, ClientConfig.toJson());
        saveJson(enchantsFile, EnchantmentConfig.toJson());
        saveJson(compatFile, CompatConfig.toJson());
    }
    public static File getConfigDir() {
        return configDir;
    }
    public static File getItemsFile() {
        return itemsFile;
    }
    public static File getServerFile() {
        return serverFile;
    }
    public static File getClientFile() {
        return clientFile;
    }
    public static File getCompatFile() {
        return compatFile;
    }
}