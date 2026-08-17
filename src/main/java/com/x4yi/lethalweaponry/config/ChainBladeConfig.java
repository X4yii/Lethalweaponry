package com.x4yi.lethalweaponry.config;

import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;

public class ChainBladeConfig {
    private static final Map<String, ChainBladeMaterialEntry> materials = new HashMap<>();

    public static void load() {
        parse(ConfigManager.loadItems());
    }

    public static void parse(JsonObject json) {
        materials.clear();
        if (json == null) {
            loadFromAssets();
            return;
        }

        JsonObject chainblade = json.getAsJsonObject("chainblade");
        if (chainblade == null) {
            JsonObject mats = json.getAsJsonObject("materials");
            if (mats != null) {
                parseMaterials(json);
            } else {
                loadFromAssets();
            }
            return;
        }
        parseMaterials(chainblade);
    }

    private static void loadFromAssets() {
        JsonObject json = ConfigLoader.loadConfig("assets/lethalweaponry/config/chainblade_stats.json");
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
            ChainBladeSpecificConfig chainblade = ChainBladeSpecificConfig.fromJson(matJson.getAsJsonObject("chainblade"));
            materials.put(name, new ChainBladeMaterialEntry(data, chainblade));
        }
    }

    public static ChainBladeMaterialEntry getMaterial(String name) {
        if (materials.isEmpty()) loadFromAssets();
        return materials.get(name);
    }

    public static Map<String, ChainBladeMaterialEntry> getAllMaterials() {
        if (materials.isEmpty()) loadFromAssets();
        return materials;
    }

    public static ChainBladeSpecificConfig getBestDualWieldStats(net.minecraft.entity.player.EntityPlayer player) {
        net.minecraft.item.ItemStack main = player.getHeldItemMainhand();
        net.minecraft.item.ItemStack off = player.getHeldItemOffhand();
        
        if (!(main.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) || 
            !(off.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem)) {
            return null;
        }

        ChainBladeMaterialEntry e1 = getMaterial(((com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem)main.getItem()).getMaterialName());
        ChainBladeMaterialEntry e2 = getMaterial(((com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem)off.getItem()).getMaterialName());

        if (e1 == null && e2 == null) return null;
        if (e1 == null) return e2.chainblade;
        if (e2 == null) return e1.chainblade;

        return new ChainBladeSpecificConfig(
            Math.max(e1.chainblade.reach, e2.chainblade.reach),
            Math.max(e1.chainblade.pullForce, e2.chainblade.pullForce),
            Math.max(e1.chainblade.jumpHeightBonus, e2.chainblade.jumpHeightBonus),
            Math.max(e1.chainblade.stunDurationTicks, e2.chainblade.stunDurationTicks),
            Math.max(e1.chainblade.damageMultiplier, e2.chainblade.damageMultiplier),
            Math.max(e1.chainblade.lateralSpeedBonus, e2.chainblade.lateralSpeedBonus)
        );
    }

    public static class ChainBladeSpecificConfig {
        public float reach;
        public float pullForce;
        public float jumpHeightBonus;
        public int stunDurationTicks;
        public float damageMultiplier;
        public float lateralSpeedBonus;

        public ChainBladeSpecificConfig(float reach, float pullForce, float jumpHeightBonus, int stunDurationTicks, float damageMultiplier, float lateralSpeedBonus) {
            this.reach = reach;
            this.pullForce = pullForce;
            this.jumpHeightBonus = jumpHeightBonus;
            this.stunDurationTicks = stunDurationTicks;
            this.damageMultiplier = damageMultiplier;
            this.lateralSpeedBonus = lateralSpeedBonus;
        }

        public static ChainBladeSpecificConfig fromJson(JsonObject json) {
            if (json == null) return new ChainBladeSpecificConfig(6.0f, 0.5f, 2.0f, 20, 2.0f, 1.4f);
            return new ChainBladeSpecificConfig(
                    json.has("reach") ? json.get("reach").getAsFloat() : 6.0f,
                    json.has("pullForce") ? json.get("pullForce").getAsFloat() : 0.5f,
                    json.has("jumpHeightBonus") ? json.get("jumpHeightBonus").getAsFloat() : 2.0f,
                    json.has("stunDurationTicks") ? json.get("stunDurationTicks").getAsInt() : 20,
                    json.has("damageMultiplier") ? json.get("damageMultiplier").getAsFloat() : 2.0f,
                    json.has("lateralSpeedBonus") ? json.get("lateralSpeedBonus").getAsFloat() : 1.4f
            );
        }

        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("reach", reach);
            json.addProperty("pullForce", pullForce);
            json.addProperty("jumpHeightBonus", jumpHeightBonus);
            json.addProperty("stunDurationTicks", stunDurationTicks);
            json.addProperty("damageMultiplier", damageMultiplier);
            json.addProperty("lateralSpeedBonus", lateralSpeedBonus);
            return json;
        }
    }

    public static class ChainBladeMaterialEntry {
        public HammerMaterialData data;
        public ChainBladeSpecificConfig chainblade;

        public ChainBladeMaterialEntry(HammerMaterialData data, ChainBladeSpecificConfig chainblade) {
            this.data = data;
            this.chainblade = chainblade;
        }

        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("baseDamage", data.baseDamage);
            json.addProperty("attackSpeed", HammerMaterialData.toConfigAttackSpeed(data.attackSpeed));
            json.addProperty("durability", data.durability);
            json.addProperty("skillCooldownSeconds", HammerMaterialData.ticksToSeconds(data.skillCooldown));
            json.add("chainblade", chainblade.toJson());
            return json;
        }
    }
}
