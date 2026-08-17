package com.x4yi.lethalweaponry.config;
import com.google.gson.JsonObject;
public class ServerConfig {
    public static float warhammerStunDurationMultiplier = 1.0f;
    public static boolean warhammerEnableAOE = true;
    public static boolean warhammerEnableStun = true;
    public static double serverAoeParticleSyncDistance = 64.0;
    public static float katanaBleedingDamageMultiplier = 1.0f;
    public static float katanaBleedingDurationMultiplier = 1.0f;
    public static float katanaBloodPactRangeMultiplier = 1.0f;
    public static float katanaBloodPactDrainMultiplier = 1.0f;
    public static float katanaBloodPactBaseDurationSeconds = 100.0f;
    public static float katanaBloodPactRepulsionForce = 1.0f;
    public static boolean katanaEnableBleeding = true;
    public static boolean katanaEnableBloodPact = true;
    public static boolean katanaIgnoresAdaptation = true;

    public static boolean scytheEnableExecution = true;
    public static boolean scytheEnableEssence = true;
    public static float scytheKnockbackMultiplier = 1.0f;

    public static boolean chainBladeEnableJumpHit = true;

    public static JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
        JsonObject wh = new JsonObject();
        wh.addProperty("stunDurationMultiplier", warhammerStunDurationMultiplier);
        wh.addProperty("enableAOE", warhammerEnableAOE);
        wh.addProperty("enableStun", warhammerEnableStun);
        wh.addProperty("serverAoeParticleSyncDistance", serverAoeParticleSyncDistance);
        root.add("warhammer", wh);
        JsonObject katana = new JsonObject();
        katana.addProperty("bleedingDamageMultiplier", katanaBleedingDamageMultiplier);
        katana.addProperty("bleedingDurationMultiplier", katanaBleedingDurationMultiplier);
        katana.addProperty("bloodPactRangeMultiplier", katanaBloodPactRangeMultiplier);
        katana.addProperty("bloodPactDrainMultiplier", katanaBloodPactDrainMultiplier);
        katana.addProperty("bloodPactBaseDurationSeconds", katanaBloodPactBaseDurationSeconds);
        katana.addProperty("bloodPactRepulsionForce", katanaBloodPactRepulsionForce);
        katana.addProperty("enableBleeding", katanaEnableBleeding);
        katana.addProperty("enableBloodPact", katanaEnableBloodPact);
        katana.addProperty("ignoresAdaptation", katanaIgnoresAdaptation);
        root.add("katana", katana);
        
        JsonObject scythe = new JsonObject();
        scythe.addProperty("enableExecution", scytheEnableExecution);
        scythe.addProperty("enableEssence", scytheEnableEssence);
        scythe.addProperty("knockbackMultiplier", scytheKnockbackMultiplier);
        root.add("scythe", scythe);

        JsonObject chainblade = new JsonObject();
        chainblade.addProperty("enableJumpHit", chainBladeEnableJumpHit);
        root.add("chainblade", chainblade);
        return root;
    }

    public static void load() {
        parse(ConfigManager.loadServer());
    }
    public static void parse(JsonObject json) {
        if (json == null) return;
        JsonObject warhammer = json.has("warhammer") && json.get("warhammer").isJsonObject() ? json.getAsJsonObject("warhammer") : null;
        if (warhammer != null) {
            if (warhammer.has("stunDurationMultiplier")) warhammerStunDurationMultiplier = warhammer.get("stunDurationMultiplier").getAsFloat();
            if (warhammer.has("enableAOE")) warhammerEnableAOE = warhammer.get("enableAOE").getAsBoolean();
            if (warhammer.has("enableStun")) warhammerEnableStun = warhammer.get("enableStun").getAsBoolean();
            if (warhammer.has("serverAoeParticleSyncDistance")) serverAoeParticleSyncDistance = warhammer.get("serverAoeParticleSyncDistance").getAsDouble();
        }
        JsonObject katana = json.has("katana") && json.get("katana").isJsonObject() ? json.getAsJsonObject("katana") : null;
        if (katana != null) {
            if (katana.has("bleedingDamageMultiplier")) katanaBleedingDamageMultiplier = katana.get("bleedingDamageMultiplier").getAsFloat();
            if (katana.has("bleedingDurationMultiplier")) katanaBleedingDurationMultiplier = katana.get("bleedingDurationMultiplier").getAsFloat();
            if (katana.has("bloodPactRangeMultiplier")) katanaBloodPactRangeMultiplier = katana.get("bloodPactRangeMultiplier").getAsFloat();
            if (katana.has("bloodPactDrainMultiplier")) katanaBloodPactDrainMultiplier = katana.get("bloodPactDrainMultiplier").getAsFloat();
            if (katana.has("bloodPactBaseDurationSeconds")) katanaBloodPactBaseDurationSeconds = katana.get("bloodPactBaseDurationSeconds").getAsFloat();
            if (katana.has("bloodPactRepulsionForce")) katanaBloodPactRepulsionForce = katana.get("bloodPactRepulsionForce").getAsFloat();
            if (katana.has("enableBleeding")) katanaEnableBleeding = katana.get("enableBleeding").getAsBoolean();
            if (katana.has("enableBloodPact")) katanaEnableBloodPact = katana.get("enableBloodPact").getAsBoolean();
            if (katana.has("ignoresAdaptation")) katanaIgnoresAdaptation = katana.get("ignoresAdaptation").getAsBoolean();
        }
        
        JsonObject scythe = json.has("scythe") && json.get("scythe").isJsonObject() ? json.getAsJsonObject("scythe") : null;
        if (scythe != null) {
            if (scythe.has("enableExecution")) scytheEnableExecution = scythe.get("enableExecution").getAsBoolean();
            if (scythe.has("enableEssence")) scytheEnableEssence = scythe.get("enableEssence").getAsBoolean();
            if (scythe.has("knockbackMultiplier")) scytheKnockbackMultiplier = scythe.get("knockbackMultiplier").getAsFloat();
        }

        JsonObject chainblade = json.has("chainblade") && json.get("chainblade").isJsonObject() ? json.getAsJsonObject("chainblade") : null;
        if (chainblade != null) {
            if (chainblade.has("enableJumpHit")) chainBladeEnableJumpHit = chainblade.get("enableJumpHit").getAsBoolean();
        }
    }
}