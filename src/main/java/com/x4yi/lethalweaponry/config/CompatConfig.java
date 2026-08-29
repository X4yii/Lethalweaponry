package com.x4yi.lethalweaponry.config;

import com.google.gson.JsonObject;

public class CompatConfig {
    public static boolean enableBetterCombat = true;

    public static void loadFromJson(JsonObject json) {
        if (json == null) return;
        if (json.has("enableBetterCombat")) {
            enableBetterCombat = json.get("enableBetterCombat").getAsBoolean();
        }
    }

    public static JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("enableBetterCombat", enableBetterCombat);
        return json;
    }
}
