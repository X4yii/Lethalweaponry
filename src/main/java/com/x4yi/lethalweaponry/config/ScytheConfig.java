package com.x4yi.lethalweaponry.config;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
public class ScytheConfig {
    private static final Map<String, ScytheMaterialEntry> materials = new HashMap<>();
    public static void load() {
        parse(ConfigManager.loadItems());
    }
    public static void parse(JsonObject json) {
        materials.clear();
        loadFromAssets();
        if (json == null) {
            return;
        }
        JsonObject scythe = json.getAsJsonObject("scythe");
        if (scythe == null) {
            JsonObject mats = json.getAsJsonObject("materials");
            if (mats != null) {
                parseMaterials(json);
            }
            return;
        }
        parseMaterials(scythe);
    }
    private static void loadFromAssets() {
        JsonObject json = ConfigLoader.loadConfig("assets/lethalweaponry/config/scythe_stats.json");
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
            ScytheSpecificConfig scythe = ScytheSpecificConfig.fromJson(matJson.getAsJsonObject("scythe"));
            materials.put(name, new ScytheMaterialEntry(data, scythe));
        }
    }
    public static ScytheMaterialEntry getMaterial(String name) {
        if (materials.isEmpty()) loadFromAssets();
        return materials.get(name);
    }
    public static Map<String, ScytheMaterialEntry> getAllMaterials() {
        if (materials.isEmpty()) loadFromAssets();
        return materials;
    }
    public static class ScytheSpecificConfig {
        public int maxEssence;
        public int essencePerKill;
        public int essencePerHit;
        public float executeThreshold;
        public int slownessDurationTicks;
        public int slownessLevel;
        public float knockbackMultiplier;
        public float eDashDamageMultiplier;
        public int eDashBleedLevel;
        public int eDashInvulnerabilityTicks;
        public ScytheSpecificConfig(int maxEssence, int essencePerKill, int essencePerHit, float executeThreshold, int slownessDurationTicks, int slownessLevel, float knockbackMultiplier, float eDashDamageMultiplier, int eDashBleedLevel, int eDashInvulnerabilityTicks) {
            this.maxEssence = maxEssence;
            this.essencePerKill = essencePerKill;
            this.essencePerHit = essencePerHit;
            this.executeThreshold = executeThreshold;
            this.slownessDurationTicks = slownessDurationTicks;
            this.slownessLevel = slownessLevel;
            this.knockbackMultiplier = knockbackMultiplier;
            this.eDashDamageMultiplier = eDashDamageMultiplier;
            this.eDashBleedLevel = eDashBleedLevel;
            this.eDashInvulnerabilityTicks = eDashInvulnerabilityTicks;
        }
        public static ScytheSpecificConfig fromJson(JsonObject json) {
            if (json == null) return new ScytheSpecificConfig(100, 20, 5, 0.35f, 20, 0, 0.0f, 2.0f, 3, 40);
            return new ScytheSpecificConfig(
                    json.has("maxEssence") ? json.get("maxEssence").getAsInt() : 100,
                    json.has("essencePerKill") ? json.get("essencePerKill").getAsInt() : 20,
                    json.has("essencePerHit") ? json.get("essencePerHit").getAsInt() : 5,
                    json.has("executeThreshold") ? json.get("executeThreshold").getAsFloat() : 0.35f,
                    json.has("slownessDurationTicks") ? json.get("slownessDurationTicks").getAsInt() : 20,
                    json.has("slownessLevel") ? json.get("slownessLevel").getAsInt() : 0,
                    json.has("knockbackMultiplier") ? json.get("knockbackMultiplier").getAsFloat() : 0.0f,
                    json.has("eDashDamageMultiplier") ? json.get("eDashDamageMultiplier").getAsFloat() : 2.0f,
                    json.has("eDashBleedLevel") ? json.get("eDashBleedLevel").getAsInt() : 3,
                    json.has("eDashInvulnerabilityTicks") ? json.get("eDashInvulnerabilityTicks").getAsInt() : 40
            );
        }
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("maxEssence", maxEssence);
            json.addProperty("essencePerKill", essencePerKill);
            json.addProperty("essencePerHit", essencePerHit);
            json.addProperty("executeThreshold", executeThreshold);
            json.addProperty("slownessDurationTicks", slownessDurationTicks);
            json.addProperty("slownessLevel", slownessLevel);
            json.addProperty("knockbackMultiplier", knockbackMultiplier);
            json.addProperty("eDashDamageMultiplier", eDashDamageMultiplier);
            json.addProperty("eDashBleedLevel", eDashBleedLevel);
            json.addProperty("eDashInvulnerabilityTicks", eDashInvulnerabilityTicks);
            return json;
        }
    }
    public static class ScytheMaterialEntry {
        public HammerMaterialData data;
        public ScytheSpecificConfig scythe;
        public ScytheMaterialEntry(HammerMaterialData data, ScytheSpecificConfig scythe) {
            this.data = data;
            this.scythe = scythe;
        }
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("baseDamage", data.baseDamage);
            json.addProperty("attackSpeed", HammerMaterialData.toConfigAttackSpeed(data.attackSpeed));
            json.addProperty("durability", data.durability);
            json.addProperty("skillCooldownSeconds", HammerMaterialData.ticksToSeconds(data.skillCooldown));
            json.add("scythe", scythe.toJson());
            return json;
        }
    }
}