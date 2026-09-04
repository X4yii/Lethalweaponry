package com.x4yi.lethalweaponry.config;
import com.google.gson.JsonObject;
public class ClientConfig {
    public static boolean aoeEnabled = true;
    public static float aoeParticleCountMultiplier = 1.0f;
    public static float aoeParticleDensityMultiplier = 2.0f;
    public static float aoeParticleHeightMultiplier = 1.0f;
    public static boolean bloodPactEnabled = true;
    public static int bloodPactParticleCount = 5;
    public static boolean bleedingParticleEnabled = true;
    public static boolean scytheEnableSkullIndicator = true;
    public static int uiOverlayPosition = 0;
    public static boolean showDevWarning = true;
    public static boolean showCompatWarning = true;
    public static boolean showGuideButton = true;
    public static boolean debugModeEnabled = false;
    public static String language = "es";
    public static int hudChainBladeX = 14;
    public static int hudChainBladeY = 5;
    public static int hudBloodPactX = -151;
    public static int hudBloodPactY = 108;
    public static int hudWarHammerX = 208;
    public static int hudWarHammerY = 119;
    public static int hudScytheX = -4;
    public static int hudScytheY = 80;
    public static JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", com.x4yi.lethalweaponry.LethalWeaponry.VERSION);
        JsonObject aoeParticles = new JsonObject();
        aoeParticles.addProperty("aoeEnabled", aoeEnabled);
        aoeParticles.addProperty("aoeParticleCountMultiplier", aoeParticleCountMultiplier);
        aoeParticles.addProperty("aoeParticleDensityMultiplier", aoeParticleDensityMultiplier);
        aoeParticles.addProperty("aoeParticleHeightMultiplier", aoeParticleHeightMultiplier);
        root.add("aoeParticles", aoeParticles);
        JsonObject combatVisuals = new JsonObject();
        combatVisuals.addProperty("bloodPactEnabled", bloodPactEnabled);
        combatVisuals.addProperty("bloodPactParticleCount", bloodPactParticleCount);
        combatVisuals.addProperty("bleedingParticleEnabled", bleedingParticleEnabled);
        combatVisuals.addProperty("scytheEnableSkullIndicator", scytheEnableSkullIndicator);
        root.add("combatVisuals", combatVisuals);
        JsonObject ui = new JsonObject();
        ui.addProperty("uiOverlayPosition", uiOverlayPosition);
        ui.addProperty("showDevWarning", showDevWarning);
        ui.addProperty("showCompatWarning", showCompatWarning);
        ui.addProperty("showGuideButton", showGuideButton);
        ui.addProperty("language", language);
        ui.addProperty("hudChainBladeX", hudChainBladeX);
        ui.addProperty("hudChainBladeY", hudChainBladeY);
        ui.addProperty("hudBloodPactX", hudBloodPactX);
        ui.addProperty("hudBloodPactY", hudBloodPactY);
        ui.addProperty("hudWarHammerX", hudWarHammerX);
        ui.addProperty("hudWarHammerY", hudWarHammerY);
        ui.addProperty("hudScytheX", hudScytheX);
        ui.addProperty("hudScytheY", hudScytheY);
        root.add("ui", ui);
        return root;
    }
    public static void load() {
        JsonObject json = ConfigManager.loadClient();
        if (json == null) return;
        JsonObject particles = json.getAsJsonObject("particles");
        if (particles != null) {
            readAoeParticles(particles);
            readCombatVisuals(particles);
            if (particles.has("uiOverlayPosition")) uiOverlayPosition = particles.get("uiOverlayPosition").getAsInt();
        }
        JsonObject aoeParticles = json.getAsJsonObject("aoeParticles");
        if (aoeParticles != null) {
            readAoeParticles(aoeParticles);
        }
        JsonObject combatVisuals = json.getAsJsonObject("combatVisuals");
        if (combatVisuals != null) {
            readCombatVisuals(combatVisuals);
        }
        JsonObject ui = json.getAsJsonObject("ui");
        if (ui != null) {
            if (ui.has("uiOverlayPosition")) {
                uiOverlayPosition = ui.get("uiOverlayPosition").getAsInt();
            }
            if (ui.has("showDevWarning")) {
                showDevWarning = ui.get("showDevWarning").getAsBoolean();
            }
            if (ui.has("showCompatWarning")) {
                showCompatWarning = ui.get("showCompatWarning").getAsBoolean();
            }
            if (ui.has("showGuideButton")) {
                showGuideButton = ui.get("showGuideButton").getAsBoolean();
            } else if (ui.has("showChangelogButton")) {
                showGuideButton = ui.get("showChangelogButton").getAsBoolean();
            }
            if (ui.has("language")) {
                language = ui.get("language").getAsString();
            }
            if (ui.has("hudChainBladeX")) hudChainBladeX = ui.get("hudChainBladeX").getAsInt();
            if (ui.has("hudChainBladeY")) hudChainBladeY = ui.get("hudChainBladeY").getAsInt();
            if (ui.has("hudBloodPactX")) hudBloodPactX = ui.get("hudBloodPactX").getAsInt();
            if (ui.has("hudBloodPactY")) hudBloodPactY = ui.get("hudBloodPactY").getAsInt();
            if (ui.has("hudWarHammerX")) hudWarHammerX = ui.get("hudWarHammerX").getAsInt();
            if (ui.has("hudWarHammerY")) hudWarHammerY = ui.get("hudWarHammerY").getAsInt();
            if (ui.has("hudScytheX")) hudScytheX = ui.get("hudScytheX").getAsInt();
            if (ui.has("hudScytheY")) hudScytheY = ui.get("hudScytheY").getAsInt();
        }
    }
    private static void readAoeParticles(JsonObject json) {
        if (json.has("aoeEnabled")) aoeEnabled = json.get("aoeEnabled").getAsBoolean();
        if (json.has("aoeParticleCountMultiplier")) {
            aoeParticleCountMultiplier = json.get("aoeParticleCountMultiplier").getAsFloat();
        } else if (json.has("aoeParticleCount")) {
            aoeParticleCountMultiplier = json.get("aoeParticleCount").getAsFloat() / 15.0f;
        }
        if (json.has("aoeParticleDensityMultiplier")) {
            aoeParticleDensityMultiplier = json.get("aoeParticleDensityMultiplier").getAsFloat();
        } else if (json.has("aoeParticleDensity")) {
            aoeParticleDensityMultiplier = json.get("aoeParticleDensity").getAsFloat();
        }
        if (json.has("aoeParticleHeightMultiplier")) {
            aoeParticleHeightMultiplier = json.get("aoeParticleHeightMultiplier").getAsFloat();
        } else if (json.has("aoeMaxHeight")) {
            aoeParticleHeightMultiplier = json.get("aoeMaxHeight").getAsFloat() / 3.0f;
        } else if (json.has("aoeVerticalVelocityMultiplier")) {
            aoeParticleHeightMultiplier = (float) json.get("aoeVerticalVelocityMultiplier").getAsDouble();
        }
    }
    private static void readCombatVisuals(JsonObject json) {
        if (json.has("bloodPactEnabled")) bloodPactEnabled = json.get("bloodPactEnabled").getAsBoolean();
        if (json.has("bloodPactParticleCount")) bloodPactParticleCount = json.get("bloodPactParticleCount").getAsInt();
        if (json.has("bleedingParticleEnabled")) bleedingParticleEnabled = json.get("bleedingParticleEnabled").getAsBoolean();
        if (json.has("scytheEnableSkullIndicator")) scytheEnableSkullIndicator = json.get("scytheEnableSkullIndicator").getAsBoolean();
    }
}