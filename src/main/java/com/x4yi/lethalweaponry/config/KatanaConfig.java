package com.x4yi.lethalweaponry.config;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
public class KatanaConfig {
    private static final Map<String, KatanaMaterialEntry> materials = new HashMap<>();
    public static void load() {
        parse(ConfigManager.loadItems());
    }
    public static void parse(JsonObject json) {
        materials.clear();
        if (json == null) {
            loadFromAssets();
            return;
        }
        JsonObject katana = json.getAsJsonObject("katana");
        if (katana == null) {
            JsonObject mats = json.getAsJsonObject("materials");
            if (mats != null) {
                parseMaterials(json);
            } else {
                loadFromAssets();
            }
            return;
        }
        parseMaterials(katana);
    }
    private static void loadFromAssets() {
        JsonObject json = ConfigLoader.loadConfig("assets/lethalweaponry/config/katana_stats.json");
        if (json == null) return;
        parseMaterials(json);
    }
    private static void parseMaterials(JsonObject json) {
        JsonObject mats = json.getAsJsonObject("materials");
        if (mats == null) return;
        for (Map.Entry<String, com.google.gson.JsonElement> entry : mats.entrySet()) {
            String name = entry.getKey();
            JsonObject matJson = entry.getValue().getAsJsonObject();
            HammerMaterialData data = HammerMaterialData.fromJson(name, matJson);
            BleedingConfig bleeding = BleedingConfig.fromJson(matJson.getAsJsonObject("bleeding"));
            BloodPactConfig bloodPact = BloodPactConfig.fromJson(matJson.getAsJsonObject("bloodPact"));
            materials.put(name, new KatanaMaterialEntry(data, bleeding, bloodPact));
        }
    }
    public static KatanaMaterialEntry getMaterial(String name) {
        if (materials.isEmpty()) loadFromAssets();
        return materials.get(name);
    }
    public static Map<String, KatanaMaterialEntry> getAllMaterials() {
        if (materials.isEmpty()) loadFromAssets();
        return materials;
    }
    public static class KatanaMaterialEntry {
        public HammerMaterialData data;
        public BleedingConfig bleeding;
        public BloodPactConfig bloodPact;
        public KatanaMaterialEntry(HammerMaterialData data, BleedingConfig bleeding, BloodPactConfig bloodPact) {
            this.data = data;
            this.bleeding = bleeding;
            this.bloodPact = bloodPact;
        }
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("baseDamage", data.baseDamage);
            json.addProperty("attackSpeed", HammerMaterialData.toConfigAttackSpeed(data.attackSpeed));
            json.addProperty("durability", data.durability);
            json.addProperty("skillCooldownSeconds", HammerMaterialData.ticksToSeconds(data.skillCooldown));
            json.add("bleeding", bleeding.toJson());
            json.add("bloodPact", bloodPact.toJson());
            return json;
        }
    }
}