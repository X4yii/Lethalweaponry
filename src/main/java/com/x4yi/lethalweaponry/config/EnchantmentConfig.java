package com.x4yi.lethalweaponry.config;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
public class EnchantmentConfig {
        public static int devolutionMaxLevel = 4;
    public static double devolutionChance = 0.10;
    public static Map<Integer, Integer> devolutionPointsPerLevel = new HashMap<>();
    public static int hemophiliaMaxLevel = 2;
    public static Map<Integer, Float> hemophiliaDamagePercentPerLevel = new HashMap<>();
    public static float hemophiliaBossModifier = 0.6f;
    public static int soulHarvestMaxLevel = 3;
    public static Map<Integer, Float> soulHarvestChancePerLevel = new HashMap<>();
    public static float soulHarvestMinHeal = 0.10f;
    public static float soulHarvestMaxHeal = 0.25f;
    public static int severanceMaxLevel = 3;
    public static Map<Integer, Float> severanceDurationPerLevel = new HashMap<>();
    static {
        devolutionPointsPerLevel.put(1, 5);
        devolutionPointsPerLevel.put(2, 7);
        devolutionPointsPerLevel.put(3, 10);
        devolutionPointsPerLevel.put(4, 15);
        hemophiliaDamagePercentPerLevel.put(1, 0.05f);
        hemophiliaDamagePercentPerLevel.put(2, 0.10f);
        soulHarvestChancePerLevel.put(1, 0.15f);
        soulHarvestChancePerLevel.put(2, 0.25f);
        soulHarvestChancePerLevel.put(3, 0.35f);
        severanceDurationPerLevel.put(1, 3.0f);
        severanceDurationPerLevel.put(2, 4.0f);
        severanceDurationPerLevel.put(3, 5.0f);
    }
        public static JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
        JsonObject devolution = new JsonObject();
        devolution.addProperty("maxLevel", devolutionMaxLevel);
        devolution.addProperty("chance", devolutionChance);
        JsonObject pointsMap = new JsonObject();
        for (int i = 1; i <= devolutionMaxLevel; i++) {
            pointsMap.addProperty(String.valueOf(i), getDevolutionPointsForLevel(i));
        }
        devolution.add("pointsPerLevel", pointsMap);
        root.add("devolution", devolution);
        JsonObject hemophilia = new JsonObject();
        hemophilia.addProperty("maxLevel", hemophiliaMaxLevel);
                JsonObject hemoDmgMap = new JsonObject();
        for (int i = 1; i <= hemophiliaMaxLevel; i++) {
            hemoDmgMap.addProperty(String.valueOf(i), getHemophiliaDamagePercentForLevel(i));
        }
        hemophilia.add("damagePercentPerLevel", hemoDmgMap);
        hemophilia.addProperty("bossModifier", hemophiliaBossModifier);
        root.add("hemophilia", hemophilia);
        JsonObject soulHarvest = new JsonObject();
        soulHarvest.addProperty("maxLevel", soulHarvestMaxLevel);
                JsonObject soulChanceMap = new JsonObject();
        for (int i = 1; i <= soulHarvestMaxLevel; i++) {
            soulChanceMap.addProperty(String.valueOf(i), getSoulHarvestChanceForLevel(i));
        }
        soulHarvest.add("chancePerLevel", soulChanceMap);
        soulHarvest.addProperty("minHeal", soulHarvestMinHeal);
        soulHarvest.addProperty("maxHeal", soulHarvestMaxHeal);
        root.add("soulHarvest", soulHarvest);
        JsonObject severance = new JsonObject();
        severance.addProperty("maxLevel", severanceMaxLevel);
                JsonObject sevDurMap = new JsonObject();
        for (int i = 1; i <= severanceMaxLevel; i++) {
            sevDurMap.addProperty(String.valueOf(i), getSeveranceDurationForLevel(i));
        }
        severance.add("durationPerLevel", sevDurMap);
        root.add("severance", severance);
        return root;
    }
    public static void load() {
        parse(ConfigManager.loadEnchants());
    }
        public static void parse(JsonObject json) {
        if (json == null) return;
        JsonObject devolution = json.has("devolution") && json.get("devolution").isJsonObject() ? json.getAsJsonObject("devolution") : null;
        if (devolution != null) {
            if (devolution.has("maxLevel")) devolutionMaxLevel = devolution.get("maxLevel").getAsInt();
            if (devolution.has("chance")) devolutionChance = devolution.get("chance").getAsDouble();
            if (devolution.has("pointsPerLevel") && devolution.get("pointsPerLevel").isJsonObject()) {
                JsonObject pointsMap = devolution.getAsJsonObject("pointsPerLevel");
                devolutionPointsPerLevel.clear();
                for (Map.Entry<String, com.google.gson.JsonElement> entry : pointsMap.entrySet()) {
                    try {
                        int level = Integer.parseInt(entry.getKey());
                        int points = entry.getValue().getAsInt();
                        devolutionPointsPerLevel.put(level, points);
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        JsonObject hemophilia = json.has("hemophilia") && json.get("hemophilia").isJsonObject() ? json.getAsJsonObject("hemophilia") : null;
        if (hemophilia != null) {
            if (hemophilia.has("maxLevel")) hemophiliaMaxLevel = hemophilia.get("maxLevel").getAsInt();
                        if (hemophilia.has("damagePercentPerLevel") && hemophilia.get("damagePercentPerLevel").isJsonObject()) {
                JsonObject map = hemophilia.getAsJsonObject("damagePercentPerLevel");
                hemophiliaDamagePercentPerLevel.clear();
                for (Map.Entry<String, com.google.gson.JsonElement> entry : map.entrySet()) {
                    try { hemophiliaDamagePercentPerLevel.put(Integer.parseInt(entry.getKey()), entry.getValue().getAsFloat()); } catch (NumberFormatException ignored) {}
                }
            }
            if (hemophilia.has("bossModifier")) hemophiliaBossModifier = hemophilia.get("bossModifier").getAsFloat();
        }
        JsonObject soulHarvest = json.has("soulHarvest") && json.get("soulHarvest").isJsonObject() ? json.getAsJsonObject("soulHarvest") : null;
        if (soulHarvest != null) {
            if (soulHarvest.has("maxLevel")) soulHarvestMaxLevel = soulHarvest.get("maxLevel").getAsInt();
                        if (soulHarvest.has("chancePerLevel") && soulHarvest.get("chancePerLevel").isJsonObject()) {
                JsonObject map = soulHarvest.getAsJsonObject("chancePerLevel");
                soulHarvestChancePerLevel.clear();
                for (Map.Entry<String, com.google.gson.JsonElement> entry : map.entrySet()) {
                    try { soulHarvestChancePerLevel.put(Integer.parseInt(entry.getKey()), entry.getValue().getAsFloat()); } catch (NumberFormatException ignored) {}
                }
            }
            if (soulHarvest.has("minHeal")) soulHarvestMinHeal = soulHarvest.get("minHeal").getAsFloat();
            if (soulHarvest.has("maxHeal")) soulHarvestMaxHeal = soulHarvest.get("maxHeal").getAsFloat();
        }
        JsonObject severance = json.has("severance") && json.get("severance").isJsonObject() ? json.getAsJsonObject("severance") : null;
        if (severance != null) {
            if (severance.has("maxLevel")) severanceMaxLevel = severance.get("maxLevel").getAsInt();
                        if (severance.has("durationPerLevel") && severance.get("durationPerLevel").isJsonObject()) {
                JsonObject map = severance.getAsJsonObject("durationPerLevel");
                severanceDurationPerLevel.clear();
                for (Map.Entry<String, com.google.gson.JsonElement> entry : map.entrySet()) {
                    try { severanceDurationPerLevel.put(Integer.parseInt(entry.getKey()), entry.getValue().getAsFloat()); } catch (NumberFormatException ignored) {}
                }
            }
        }
    }
    public static int getDevolutionPointsForLevel(int level) {
        if (devolutionPointsPerLevel.containsKey(level)) return devolutionPointsPerLevel.get(level);
        int maxKey = -1; int maxVal = 15;
        for (Map.Entry<Integer, Integer> entry : devolutionPointsPerLevel.entrySet()) {
            if (entry.getKey() > maxKey) { maxKey = entry.getKey(); maxVal = entry.getValue(); }
        }
        return maxVal;
    }
    public static float getHemophiliaDamagePercentForLevel(int level) {
        if (hemophiliaDamagePercentPerLevel.containsKey(level)) return hemophiliaDamagePercentPerLevel.get(level);
        float maxVal = 0.05f; int maxKey = -1;
        for (Map.Entry<Integer, Float> entry : hemophiliaDamagePercentPerLevel.entrySet()) {
            if (entry.getKey() > maxKey) { maxKey = entry.getKey(); maxVal = entry.getValue(); }
        }
        return maxVal;
    }
    public static float getSoulHarvestChanceForLevel(int level) {
        if (soulHarvestChancePerLevel.containsKey(level)) return soulHarvestChancePerLevel.get(level);
        float maxVal = 0.15f; int maxKey = -1;
        for (Map.Entry<Integer, Float> entry : soulHarvestChancePerLevel.entrySet()) {
            if (entry.getKey() > maxKey) { maxKey = entry.getKey(); maxVal = entry.getValue(); }
        }
        return maxVal;
    }
    public static float getSeveranceDurationForLevel(int level) {
        if (severanceDurationPerLevel.containsKey(level)) return severanceDurationPerLevel.get(level);
        float maxVal = 3.0f; int maxKey = -1;
        for (Map.Entry<Integer, Float> entry : severanceDurationPerLevel.entrySet()) {
            if (entry.getKey() > maxKey) { maxKey = entry.getKey(); maxVal = entry.getValue(); }
        }
        return maxVal;
    }
    public static int getDefaultDevolutionPointsForLevel(int level) {
        if (level == 1) return 5;
        if (level == 2) return 7;
        if (level == 3) return 10;
        if (level == 4) return 15;
        return 15;
    }
    public static float getDefaultHemophiliaDamagePercentForLevel(int level) {
        if (level == 1) return 0.05f;
        if (level == 2) return 0.10f;
        return 0.10f;
    }
    public static float getDefaultSoulHarvestChanceForLevel(int level) {
        if (level == 1) return 0.15f;
        if (level == 2) return 0.25f;
        if (level == 3) return 0.35f;
        return 0.35f;
    }
    public static float getDefaultSeveranceDurationForLevel(int level) {
        if (level == 1) return 3.0f;
        if (level == 2) return 4.0f;
        return 4.0f;
    }
}