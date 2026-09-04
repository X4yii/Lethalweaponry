package com.x4yi.lethalweaponry.client.gui;
import com.x4yi.lethalweaponry.config.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
public class ConfigSection {
    public enum Section {
        ITEMS("Items"),
        SERVER("Server"),
        CLIENT("Client"),
        ENCHANTS("Enchants");
        private final String displayName;
        Section(String displayName) {
            this.displayName = displayName;
        }
        public String getDisplayName() {
            return displayName;
        }
    }
    public static class SubSection {
        private final String id;
        private final String displayName;
        private final Section parentSection;
        private final List<ConfigGroup> groups;
        public SubSection(String id, String displayName, Section parentSection, List<ConfigGroup> groups) {
            this.id = id;
            this.displayName = displayName;
            this.parentSection = parentSection;
            this.groups = groups;
        }
        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public Section getParentSection() { return parentSection; }
        public List<ConfigGroup> getGroups() { return groups; }
    }
    public static class ConfigGroup {
        private final String title;
        private final List<ConfigField> fields;
        public ConfigGroup(String title, List<ConfigField> fields) {
            this.title = title;
            this.fields = fields;
        }
        public String getTitle() { return title; }
        public List<ConfigField> getFields() { return fields; }
    }
    public static class ConfigField {
        public enum Type { FLOAT, INT, BOOLEAN }
        private final String key;
        private final String label;
        private final Type type;
        private final float minValue;
        private final float maxValue;
                public enum RequiresRestart {
            NONE(""),
            GAME("gui.lethalweaponry.restart.game"),
            WORLD("gui.lethalweaponry.restart.world"),
            SERVER("gui.lethalweaponry.restart.server");
            private final String langKey;
            RequiresRestart(String langKey) { this.langKey = langKey; }
            public String getLangKey() { return langKey; }
        }
        private RequiresRestart restartReq = RequiresRestart.NONE;
        public RequiresRestart getRestartReq() { return restartReq; }
        public ConfigField requiresRestart(RequiresRestart req) { this.restartReq = req; return this; }
        private String tooltip = "";
        private String actionLabel = null;
        private Runnable action = null;
        private Supplier<Float> floatGetter;
        private Consumer<Float> floatSetter;
        private Supplier<Integer> intGetter;
        private Consumer<Integer> intSetter;
        private Supplier<Boolean> boolGetter;
        private Consumer<Boolean> boolSetter;
        private Runnable resetter;
        private ConfigField(String key, String label, Type type, float minValue, float maxValue) {
            this.key = key;
            this.label = label;
            this.type = type;
            this.minValue = minValue;
            this.maxValue = maxValue;
        }
        public String getTooltip() { return tooltip; }
        public ConfigField withTooltip(String tooltip) { this.tooltip = tooltip; return this; }
        public String getActionLabel() { return actionLabel; }
        public Runnable getAction() { return action; }
        public ConfigField withAction(String label, Runnable action) {
            this.actionLabel = label;
            this.action = action;
            return this;
        }
        public static ConfigField floatField(String key, String label, float min, float max, Supplier<Float> getter, Consumer<Float> setter, Runnable resetter) {
            ConfigField f = new ConfigField(key, label, Type.FLOAT, min, max);
            f.floatGetter = getter;
            f.floatSetter = setter;
            f.resetter = resetter;
            return f;
        }
        public static ConfigField intField(String key, String label, int min, int max, Supplier<Integer> getter, Consumer<Integer> setter, Runnable resetter) {
            ConfigField f = new ConfigField(key, label, Type.INT, min, max);
            f.intGetter = getter;
            f.intSetter = setter;
            f.resetter = resetter;
            return f;
        }
        public static ConfigField boolField(String key, String label, Supplier<Boolean> getter, Consumer<Boolean> setter, Runnable resetter) {
            ConfigField f = new ConfigField(key, label, Type.BOOLEAN, 0, 1);
            f.boolGetter = getter;
            f.boolSetter = setter;
            f.resetter = resetter;
            return f;
        }
        public String getKey() { return key; }
        public String getLabel() { return label; }
        public Type getType() { return type; }
        public float getMinValue() { return minValue; }
        public float getMaxValue() { return maxValue; }
        public float getFloatValue() {
            if (type == Type.INT) return getIntValue();
            return floatGetter != null ? floatGetter.get() : 0f;
        }
        public void setFloatValue(float value) {
            if (type == Type.INT) {
                setIntValue(Math.round(value));
            } else if (floatSetter != null) {
                floatSetter.accept(value);
            }
        }
        public int getIntValue() { return intGetter != null ? intGetter.get() : 0; }
        public void setIntValue(int value) { if (intSetter != null) intSetter.accept(value); }
        public boolean getBoolValue() { return boolGetter != null ? boolGetter.get() : false; }
        public void setBoolValue(boolean value) { if (boolSetter != null) boolSetter.accept(value); }
        public void resetToDefault() { if (resetter != null) resetter.run(); }
    }
    private static final Map<Section, List<SubSection>> sections = new LinkedHashMap<>();
    public static Runnable onStructureChanged = null;
    public static void buildSections() {
        sections.clear();
        com.google.gson.JsonObject defaultWh = ConfigLoader.loadConfig("assets/lethalweaponry/config/warhammer_stats.json");
        com.google.gson.JsonObject defaultSh = ConfigLoader.loadConfig("assets/lethalweaponry/config/katana_stats.json");
        com.google.gson.JsonObject defaultSc = ConfigLoader.loadConfig("assets/lethalweaponry/config/scythe_stats.json");
        com.google.gson.JsonObject defaultCb = ConfigLoader.loadConfig("assets/lethalweaponry/config/chainblade_stats.json");
        List<SubSection> itemSubs = new ArrayList<>();
        String[] orderedMaterials = {"wood", "stone", "iron", "gold", "diamond"};
        for (String material : orderedMaterials) {
            WarHammerConfig.WarHammerMaterialEntry entry = WarHammerConfig.getMaterial(material);
            if (entry == null) continue;
            com.google.gson.JsonObject matJson = defaultWh != null ? defaultWh.getAsJsonObject("materials").getAsJsonObject(material) : null;
            HammerMaterialData defData = matJson != null ? HammerMaterialData.fromJson(material, matJson) : entry.data;
            WarHammerAbilities defAbilities = matJson != null ? WarHammerAbilities.fromJson(matJson.getAsJsonObject("abilities")) : entry.abilities;
            List<ConfigField> fields = new ArrayList<>();
            fields.add(ConfigField.floatField("damage", "Damage", 0, 100, () -> entry.data.baseDamage, v -> entry.data.baseDamage = v, () -> entry.data.baseDamage = defData.baseDamage).withTooltip("gui.lethalweaponry.tooltip.damage"));
            fields.add(ConfigField.floatField("speed", "Attack Speed", 0.1f, 4.0f, () -> HammerMaterialData.toConfigAttackSpeed(entry.data.attackSpeed), v -> entry.data.attackSpeed = HammerMaterialData.fromConfigAttackSpeed(v), () -> entry.data.attackSpeed = defData.attackSpeed).withTooltip("gui.lethalweaponry.tooltip.speed"));
            fields.add(ConfigField.intField("durability", "Durability", 1, 10000, () -> entry.data.durability, v -> entry.data.durability = v, () -> entry.data.durability = defData.durability).withTooltip("gui.lethalweaponry.tooltip.durability"));
            fields.add(ConfigField.floatField("skillCooldown", "Skill Cooldown (s)", 0, 60, () -> HammerMaterialData.ticksToSeconds(entry.data.skillCooldown), v -> entry.data.skillCooldown = HammerMaterialData.secondsToTicks(v), () -> entry.data.skillCooldown = defData.skillCooldown).withTooltip("gui.lethalweaponry.tooltip.skill_cooldown"));
            fields.add(ConfigField.floatField("aoeRadius", "AOE Radius", 0.5f, 10, () -> entry.abilities.aoeRadius, v -> entry.abilities.aoeRadius = v, () -> entry.abilities.aoeRadius = defAbilities.aoeRadius).withTooltip("gui.lethalweaponry.tooltip.aoe_radius"));
            fields.add(ConfigField.floatField("aoeDamage", "AOE Damage", 0, 50, () -> entry.abilities.aoeDamage, v -> entry.abilities.aoeDamage = v, () -> entry.abilities.aoeDamage = defAbilities.aoeDamage).withTooltip("gui.lethalweaponry.tooltip.aoe_damage"));
            fields.add(ConfigField.floatField("stunDuration", "Stun Duration (s)", 0, 20, () -> HammerMaterialData.ticksToSeconds(entry.abilities.stunDuration), v -> entry.abilities.stunDuration = HammerMaterialData.secondsToTicks(v), () -> entry.abilities.stunDuration = defAbilities.stunDuration).withTooltip("gui.lethalweaponry.tooltip.stun_duration"));
            fields.add(ConfigField.floatField("aoeStunDuration", "AOE Stun Duration (s)", 0, 20, () -> HammerMaterialData.ticksToSeconds(entry.abilities.aoeStunDuration), v -> entry.abilities.aoeStunDuration = HammerMaterialData.secondsToTicks(v), () -> entry.abilities.aoeStunDuration = defAbilities.aoeStunDuration).withTooltip("gui.lethalweaponry.tooltip.aoe_stun_duration"));
            itemSubs.add(new SubSection("warhammer_" + material, "WarHammer " + capitalize(material), Section.ITEMS, java.util.Collections.singletonList(new ConfigGroup("General", fields))));
        }
        for (String material : orderedMaterials) {
            KatanaConfig.KatanaMaterialEntry entry = KatanaConfig.getMaterial(material);
            if (entry == null) continue;
            com.google.gson.JsonObject matJson = defaultSh != null ? defaultSh.getAsJsonObject("materials").getAsJsonObject(material) : null;
            HammerMaterialData defData = matJson != null ? HammerMaterialData.fromJson(material, matJson) : entry.data;
            com.x4yi.lethalweaponry.config.BleedingConfig defBleed = matJson != null ? com.x4yi.lethalweaponry.config.BleedingConfig.fromJson(matJson.getAsJsonObject("bleeding")) : entry.bleeding;
            com.x4yi.lethalweaponry.config.BloodPactConfig defPact = matJson != null ? com.x4yi.lethalweaponry.config.BloodPactConfig.fromJson(matJson.getAsJsonObject("bloodPact")) : entry.bloodPact;
            List<ConfigField> fields = new ArrayList<>();
            fields.add(ConfigField.floatField("damage", "Damage", 0, 100, () -> entry.data.baseDamage, v -> entry.data.baseDamage = v, () -> entry.data.baseDamage = defData.baseDamage).withTooltip("gui.lethalweaponry.tooltip.damage"));
            fields.add(ConfigField.floatField("speed", "Attack Speed", 0.1f, 4.0f, () -> HammerMaterialData.toConfigAttackSpeed(entry.data.attackSpeed), v -> entry.data.attackSpeed = HammerMaterialData.fromConfigAttackSpeed(v), () -> entry.data.attackSpeed = defData.attackSpeed).withTooltip("gui.lethalweaponry.tooltip.speed"));
            fields.add(ConfigField.intField("durability", "Durability", 1, 10000, () -> entry.data.durability, v -> entry.data.durability = v, () -> entry.data.durability = defData.durability).withTooltip("gui.lethalweaponry.tooltip.durability"));
            fields.add(ConfigField.floatField("skillCooldown", "Skill Cooldown (s)", 0, 60, () -> HammerMaterialData.ticksToSeconds(entry.data.skillCooldown), v -> entry.data.skillCooldown = HammerMaterialData.secondsToTicks(v), () -> entry.data.skillCooldown = defData.skillCooldown).withTooltip("gui.lethalweaponry.tooltip.skill_cooldown"));
            fields.add(ConfigField.floatField("bleedDamage", "Bleed Damage", 0, 10, () -> entry.bleeding.damagePerLevel, v -> entry.bleeding.damagePerLevel = v, () -> entry.bleeding.damagePerLevel = defBleed.damagePerLevel).withTooltip("gui.lethalweaponry.tooltip.bleed_damage"));
            fields.add(ConfigField.floatField("bleedDuration", "Bleed Duration (s)", 0, 60, () -> HammerMaterialData.ticksToSeconds(entry.bleeding.baseDuration), v -> entry.bleeding.baseDuration = HammerMaterialData.secondsToTicks(v), () -> entry.bleeding.baseDuration = defBleed.baseDuration).withTooltip("gui.lethalweaponry.tooltip.bleed_duration"));
            fields.add(ConfigField.floatField("bleedTickInterval", "Bleed Tick Interval (s)", 0.25f, 10, () -> HammerMaterialData.ticksToSeconds(entry.bleeding.tickInterval), v -> entry.bleeding.tickInterval = HammerMaterialData.secondsToTicks(v), () -> entry.bleeding.tickInterval = defBleed.tickInterval).withTooltip("gui.lethalweaponry.tooltip.bleed_tick_interval"));
            fields.add(ConfigField.floatField("bleedDecay", "Bleed Decay (s)", 0, 60, () -> HammerMaterialData.ticksToSeconds(entry.bleeding.decayTicks), v -> entry.bleeding.decayTicks = HammerMaterialData.secondsToTicks(v), () -> entry.bleeding.decayTicks = defBleed.decayTicks).withTooltip("gui.lethalweaponry.tooltip.bleed_decay"));
            fields.add(ConfigField.floatField("bloodPactRange", "Blood Pact Range", 1, 32, () -> entry.bloodPact.range, v -> entry.bloodPact.range = v, () -> entry.bloodPact.range = defPact.range).withTooltip("gui.lethalweaponry.tooltip.blood_pact_range"));
            fields.add(ConfigField.floatField("bloodPactDrainPercent", "Pact Drain Percent", 0.0f, 1.0f, () -> entry.bloodPact.drainPercent, v -> entry.bloodPact.drainPercent = v, () -> entry.bloodPact.drainPercent = defPact.drainPercent).withTooltip("gui.lethalweaponry.tooltip.blood_pact_drain_percent"));
            fields.add(ConfigField.floatField("bloodPactTetherBreakDistance", "Pact Break Distance", 1, 64, () -> entry.bloodPact.tetherBreakDistance, v -> entry.bloodPact.tetherBreakDistance = v, () -> entry.bloodPact.tetherBreakDistance = defPact.tetherBreakDistance).withTooltip("gui.lethalweaponry.tooltip.blood_pact_tether_break_distance"));
            fields.add(ConfigField.intField("bloodPactMaxTargets", "Pact Max Targets", 1, 10, () -> entry.bloodPact.maxTargets, v -> entry.bloodPact.maxTargets = v, () -> entry.bloodPact.maxTargets = defPact.maxTargets).withTooltip("gui.lethalweaponry.tooltip.blood_pact_max_targets"));
            fields.add(ConfigField.floatField("bloodPactFieldRadius", "Pact Field Radius", 1, 20, () -> entry.bloodPact.fieldRadius, v -> entry.bloodPact.fieldRadius = v, () -> entry.bloodPact.fieldRadius = defPact.fieldRadius).withTooltip("gui.lethalweaponry.tooltip.blood_pact_field_radius"));
            fields.add(ConfigField.floatField("bloodPactRepulsionForce", "Pact Repulsion Force", 0, 5, () -> entry.bloodPact.repulsionForce, v -> entry.bloodPact.repulsionForce = v, () -> entry.bloodPact.repulsionForce = defPact.repulsionForce).withTooltip("gui.lethalweaponry.tooltip.blood_pact_repulsion_force"));
            fields.add(ConfigField.floatField("bloodPactAttractionForce", "Pact Attraction Force", 0, 5, () -> entry.bloodPact.attractionForce, v -> entry.bloodPact.attractionForce = v, () -> entry.bloodPact.attractionForce = defPact.attractionForce).withTooltip("gui.lethalweaponry.tooltip.blood_pact_attraction_force"));
            fields.add(ConfigField.floatField("bloodPactHitBonus", "Pact Hit Bonus (s)", 0, 10, () -> HammerMaterialData.ticksToSeconds(entry.bloodPact.hitBonusTicks), v -> entry.bloodPact.hitBonusTicks = HammerMaterialData.secondsToTicks(v), () -> entry.bloodPact.hitBonusTicks = defPact.hitBonusTicks).withTooltip("gui.lethalweaponry.tooltip.blood_pact_hit_bonus"));
            fields.add(ConfigField.floatField("bloodPactDamagePenalty", "Pact Damage Penalty (s)", 0, 10, () -> HammerMaterialData.ticksToSeconds(entry.bloodPact.damagePenaltyTicks), v -> entry.bloodPact.damagePenaltyTicks = HammerMaterialData.secondsToTicks(v), () -> entry.bloodPact.damagePenaltyTicks = defPact.damagePenaltyTicks).withTooltip("gui.lethalweaponry.tooltip.blood_pact_damage_penalty"));
            fields.add(ConfigField.floatField("bloodPactAoeAttackSize", "Pact AoE Attack Size", 0.1f, 10, () -> entry.bloodPact.aoeAttackSize, v -> entry.bloodPact.aoeAttackSize = v, () -> entry.bloodPact.aoeAttackSize = defPact.aoeAttackSize).withTooltip("gui.lethalweaponry.tooltip.blood_pact_aoe_attack_size"));
            itemSubs.add(new SubSection("katana_" + material, "Katana " + capitalize(material), Section.ITEMS, java.util.Collections.singletonList(new ConfigGroup("General", fields))));
        }
        for (String material : orderedMaterials) {
            ScytheConfig.ScytheMaterialEntry entry = ScytheConfig.getMaterial(material);
            if (entry == null) {
                System.out.println("[DEBUG] SCYTHE ENTRY NULL FOR: " + material);
                continue;
            } else {
                System.out.println("[DEBUG] SCYTHE ENTRY FOUND FOR: " + material);
            }
            System.out.println("[DEBUG] Scythe material found: " + material);
            com.google.gson.JsonObject matJson = defaultSc != null ? defaultSc.getAsJsonObject("materials").getAsJsonObject(material) : null;
            HammerMaterialData defData = matJson != null ? HammerMaterialData.fromJson(material, matJson) : entry.data;
            ScytheConfig.ScytheSpecificConfig defScythe = matJson != null ? ScytheConfig.ScytheSpecificConfig.fromJson(matJson.getAsJsonObject("scythe")) : entry.scythe;
            List<ConfigField> fields = new ArrayList<>();
            fields.add(ConfigField.floatField("damage", "Damage", 0, 100, () -> entry.data.baseDamage, v -> entry.data.baseDamage = v, () -> entry.data.baseDamage = defData.baseDamage).withTooltip("gui.lethalweaponry.tooltip.damage"));
            fields.add(ConfigField.floatField("speed", "Attack Speed", 0.1f, 4.0f, () -> HammerMaterialData.toConfigAttackSpeed(entry.data.attackSpeed), v -> entry.data.attackSpeed = HammerMaterialData.fromConfigAttackSpeed(v), () -> entry.data.attackSpeed = defData.attackSpeed).withTooltip("gui.lethalweaponry.tooltip.speed"));
            fields.add(ConfigField.intField("durability", "Durability", 1, 10000, () -> entry.data.durability, v -> entry.data.durability = v, () -> entry.data.durability = defData.durability).withTooltip("gui.lethalweaponry.tooltip.durability"));
            fields.add(ConfigField.floatField("skillCooldown", "Skill Cooldown (s)", 0, 60, () -> HammerMaterialData.ticksToSeconds(entry.data.skillCooldown), v -> entry.data.skillCooldown = HammerMaterialData.secondsToTicks(v), () -> entry.data.skillCooldown = defData.skillCooldown).withTooltip("gui.lethalweaponry.tooltip.skill_cooldown"));
            fields.add(ConfigField.floatField("knockbackMult", "Knockback Multiplier", 0.0f, 5.0f, () -> entry.scythe.knockbackMultiplier, v -> entry.scythe.knockbackMultiplier = v, () -> entry.scythe.knockbackMultiplier = defScythe.knockbackMultiplier));
            fields.add(ConfigField.intField("slownessTicks", "Slowness Ticks", 0, 100, () -> entry.scythe.slownessDurationTicks, v -> entry.scythe.slownessDurationTicks = v, () -> entry.scythe.slownessDurationTicks = defScythe.slownessDurationTicks));
            fields.add(ConfigField.intField("slownessAmp", "Slowness Amplifier", 0, 10, () -> entry.scythe.slownessLevel, v -> entry.scythe.slownessLevel = v, () -> entry.scythe.slownessLevel = defScythe.slownessLevel));
            fields.add(ConfigField.floatField("eDashDamageMult", "E-Dash Damage Mult", 0.1f, 10.0f, () -> entry.scythe.eDashDamageMultiplier, v -> entry.scythe.eDashDamageMultiplier = v, () -> entry.scythe.eDashDamageMultiplier = defScythe.eDashDamageMultiplier));
            fields.add(ConfigField.intField("eDashBleedLevel", "E-Dash Bleed Level", 0, 10, () -> entry.scythe.eDashBleedLevel, v -> entry.scythe.eDashBleedLevel = v, () -> entry.scythe.eDashBleedLevel = defScythe.eDashBleedLevel));
            fields.add(ConfigField.intField("eDashInvulnTicks", "E-Dash Invuln Ticks", 0, 1000, () -> entry.scythe.eDashInvulnerabilityTicks, v -> entry.scythe.eDashInvulnerabilityTicks = v, () -> entry.scythe.eDashInvulnerabilityTicks = defScythe.eDashInvulnerabilityTicks));
            fields.add(ConfigField.floatField("eDashThreshold", "E-Dash Threshold", 0.0f, 1.0f, () -> entry.scythe.executeThreshold, v -> entry.scythe.executeThreshold = v, () -> entry.scythe.executeThreshold = defScythe.executeThreshold));
            fields.add(ConfigField.intField("maxEssence", "Max Essence", 0, 1000, () -> entry.scythe.maxEssence, v -> entry.scythe.maxEssence = v, () -> entry.scythe.maxEssence = defScythe.maxEssence));
            fields.add(ConfigField.intField("essencePerKill", "Essence Per Kill", 0, 500, () -> entry.scythe.essencePerKill, v -> entry.scythe.essencePerKill = v, () -> entry.scythe.essencePerKill = defScythe.essencePerKill));
            fields.add(ConfigField.intField("essencePerHit", "Essence Per Hit", 0, 200, () -> entry.scythe.essencePerHit, v -> entry.scythe.essencePerHit = v, () -> entry.scythe.essencePerHit = defScythe.essencePerHit));
            itemSubs.add(new SubSection("scythe_" + material, "Scythe " + capitalize(material), Section.ITEMS, java.util.Collections.singletonList(new ConfigGroup("General", fields))));
        }
        for (String material : orderedMaterials) {
            ChainBladeConfig.ChainBladeMaterialEntry entry = ChainBladeConfig.getMaterial(material);
            if (entry == null) {
                System.out.println("[DEBUG] CHAINBLADE ENTRY NULL FOR: " + material);
                continue;
            } else {
                System.out.println("[DEBUG] CHAINBLADE ENTRY FOUND FOR: " + material);
            }
            com.google.gson.JsonObject matJson = defaultCb != null ? defaultCb.getAsJsonObject("materials").getAsJsonObject(material) : null;
            HammerMaterialData defData = matJson != null ? HammerMaterialData.fromJson(material, matJson) : entry.data;
            ChainBladeConfig.ChainBladeSpecificConfig defCb = matJson != null ? ChainBladeConfig.ChainBladeSpecificConfig.fromJson(matJson.getAsJsonObject("chainblade")) : entry.chainblade;
            List<ConfigField> fields = new ArrayList<>();
            fields.add(ConfigField.floatField("damage", "Damage", 0, 100, () -> entry.data.baseDamage, v -> entry.data.baseDamage = v, () -> entry.data.baseDamage = defData.baseDamage).withTooltip("gui.lethalweaponry.tooltip.damage"));
            fields.add(ConfigField.floatField("speed", "Attack Speed", 0.1f, 4.0f, () -> HammerMaterialData.toConfigAttackSpeed(entry.data.attackSpeed), v -> entry.data.attackSpeed = HammerMaterialData.fromConfigAttackSpeed(v), () -> entry.data.attackSpeed = defData.attackSpeed).withTooltip("gui.lethalweaponry.tooltip.speed"));
            fields.add(ConfigField.intField("durability", "Durability", 1, 10000, () -> entry.data.durability, v -> entry.data.durability = v, () -> entry.data.durability = defData.durability).withTooltip("gui.lethalweaponry.tooltip.durability"));
            fields.add(ConfigField.floatField("skillCooldown", "Skill Cooldown (s)", 0, 60, () -> HammerMaterialData.ticksToSeconds(entry.data.skillCooldown), v -> entry.data.skillCooldown = HammerMaterialData.secondsToTicks(v), () -> entry.data.skillCooldown = defData.skillCooldown).withTooltip("gui.lethalweaponry.tooltip.skill_cooldown"));
            fields.add(ConfigField.floatField("reach", "Reach", 1.0f, 30.0f, () -> entry.chainblade.reach, v -> entry.chainblade.reach = v, () -> entry.chainblade.reach = defCb.reach));
            fields.add(ConfigField.floatField("pullForce", "Pull Force", 0.0f, 5.0f, () -> entry.chainblade.pullForce, v -> entry.chainblade.pullForce = v, () -> entry.chainblade.pullForce = defCb.pullForce));
            fields.add(ConfigField.floatField("jumpHeight", "Jump Height Bonus", 0.0f, 10.0f, () -> entry.chainblade.jumpHeightBonus, v -> entry.chainblade.jumpHeightBonus = v, () -> entry.chainblade.jumpHeightBonus = defCb.jumpHeightBonus));
            fields.add(ConfigField.intField("stunDuration", "Stun Duration Ticks", 0, 100, () -> entry.chainblade.stunDurationTicks, v -> entry.chainblade.stunDurationTicks = v, () -> entry.chainblade.stunDurationTicks = defCb.stunDurationTicks));
            fields.add(ConfigField.floatField("damageMult", "Damage Multiplier", 0.1f, 10.0f, () -> entry.chainblade.damageMultiplier, v -> entry.chainblade.damageMultiplier = v, () -> entry.chainblade.damageMultiplier = defCb.damageMultiplier));
            fields.add(ConfigField.floatField("lateralSpeed", "Lateral Speed Bonus", 0.1f, 5.0f, () -> entry.chainblade.lateralSpeedBonus, v -> entry.chainblade.lateralSpeedBonus = v, () -> entry.chainblade.lateralSpeedBonus = defCb.lateralSpeedBonus));
            itemSubs.add(new SubSection("chainblade_" + material, "ChainBlade " + capitalize(material), Section.ITEMS, java.util.Collections.singletonList(new ConfigGroup("General", fields))));
        }
        sections.put(Section.ITEMS, itemSubs);
        List<SubSection> serverSubs = new ArrayList<>();
        List<ConfigField> whServerFields = new ArrayList<>();
        whServerFields.add(ConfigField.floatField("stunDurationMult", "Stun Duration Multiplier", 0.1f, 5, () -> ServerConfig.warhammerStunDurationMultiplier, v -> ServerConfig.warhammerStunDurationMultiplier = v, () -> ServerConfig.warhammerStunDurationMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.stun_duration_mult"));
        whServerFields.add(ConfigField.boolField("enableAOE", "Enable AOE", () -> ServerConfig.warhammerEnableAOE, v -> ServerConfig.warhammerEnableAOE = v, () -> ServerConfig.warhammerEnableAOE = true).withTooltip("gui.lethalweaponry.tooltip.enable_aoe"));
        whServerFields.add(ConfigField.boolField("enableStun", "Enable Stun", () -> ServerConfig.warhammerEnableStun, v -> ServerConfig.warhammerEnableStun = v, () -> ServerConfig.warhammerEnableStun = true).withTooltip("gui.lethalweaponry.tooltip.enable_stun"));
        whServerFields.add(ConfigField.floatField("serverAoeParticleSyncDistance", "AOE Particle Sync Distance", 1.0f, 256.0f, () -> (float)ServerConfig.serverAoeParticleSyncDistance, v -> ServerConfig.serverAoeParticleSyncDistance = v, () -> ServerConfig.serverAoeParticleSyncDistance = 64.0).withTooltip("gui.lethalweaponry.tooltip.server_aoe_particle_sync_distance"));
        serverSubs.add(new SubSection("server_warhammer", "WarHammer (Server)", Section.SERVER, java.util.Collections.singletonList(new ConfigGroup("WarHammer Settings", whServerFields))));
        List<ConfigField> shServerFields = new ArrayList<>();
        shServerFields.add(ConfigField.floatField("bleedDamageMult", "Bleed Damage Multiplier", 0.1f, 5, () -> ServerConfig.katanaBleedingDamageMultiplier, v -> ServerConfig.katanaBleedingDamageMultiplier = v, () -> ServerConfig.katanaBleedingDamageMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.bleed_damage_mult"));
        shServerFields.add(ConfigField.floatField("bleedDurationMult", "Bleed Duration Multiplier", 0.1f, 5, () -> ServerConfig.katanaBleedingDurationMultiplier, v -> ServerConfig.katanaBleedingDurationMultiplier = v, () -> ServerConfig.katanaBleedingDurationMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.bleed_duration_mult"));
        shServerFields.add(ConfigField.floatField("bloodPactRangeMult", "Blood Pact Range Multiplier", 0.1f, 5, () -> ServerConfig.katanaBloodPactRangeMultiplier, v -> ServerConfig.katanaBloodPactRangeMultiplier = v, () -> ServerConfig.katanaBloodPactRangeMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.blood_pact_range_mult"));
        shServerFields.add(ConfigField.floatField("bloodPactDrainMult", "Blood Pact Drain Multiplier", 0.1f, 5, () -> ServerConfig.katanaBloodPactDrainMultiplier, v -> ServerConfig.katanaBloodPactDrainMultiplier = v, () -> ServerConfig.katanaBloodPactDrainMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.blood_pact_drain_mult"));
        shServerFields.add(ConfigField.boolField("enableBleeding", "Enable Bleeding", () -> ServerConfig.katanaEnableBleeding, v -> ServerConfig.katanaEnableBleeding = v, () -> ServerConfig.katanaEnableBleeding = true).withTooltip("gui.lethalweaponry.tooltip.enable_bleeding"));
        shServerFields.add(ConfigField.boolField("enableBloodPact", "Enable Blood Pact", () -> ServerConfig.katanaEnableBloodPact, v -> ServerConfig.katanaEnableBloodPact = v, () -> ServerConfig.katanaEnableBloodPact = true).withTooltip("gui.lethalweaponry.tooltip.enable_blood_pact"));
        shServerFields.add(ConfigField.floatField("bloodPactBaseDuration", "Blood Pact Base Duration (s)", 1, 300, () -> ServerConfig.katanaBloodPactBaseDurationSeconds, v -> ServerConfig.katanaBloodPactBaseDurationSeconds = v, () -> ServerConfig.katanaBloodPactBaseDurationSeconds = 100.0f).withTooltip("gui.lethalweaponry.tooltip.blood_pact_base_duration"));
        shServerFields.add(ConfigField.boolField("ignoresAdaptation", "Ignores SRP Adaptation", () -> ServerConfig.katanaIgnoresAdaptation, v -> ServerConfig.katanaIgnoresAdaptation = v, () -> ServerConfig.katanaIgnoresAdaptation = true).withTooltip("gui.lethalweaponry.tooltip.ignores_adaptation"));
        serverSubs.add(new SubSection("server_katana", "Katana (Server)", Section.SERVER, java.util.Collections.singletonList(new ConfigGroup("Katana Settings", shServerFields))));
        List<ConfigField> scServerFields = new ArrayList<>();
        scServerFields.add(ConfigField.boolField("enableExecution", "Enable Execution", () -> ServerConfig.scytheEnableExecution, v -> ServerConfig.scytheEnableExecution = v, () -> ServerConfig.scytheEnableExecution = true).withTooltip("gui.lethalweaponry.tooltip.scythe_enable_execution"));
        scServerFields.add(ConfigField.boolField("enableEssence", "Enable Essence", () -> ServerConfig.scytheEnableEssence, v -> ServerConfig.scytheEnableEssence = v, () -> ServerConfig.scytheEnableEssence = true).withTooltip("gui.lethalweaponry.tooltip.scythe_enable_essence"));
        scServerFields.add(ConfigField.floatField("scytheKnockbackMult", "Global Knockback Multiplier", 0.0f, 5.0f, () -> ServerConfig.scytheKnockbackMultiplier, v -> ServerConfig.scytheKnockbackMultiplier = v, () -> ServerConfig.scytheKnockbackMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.scythe_knockback_mult"));
        serverSubs.add(new SubSection("server_scythe", "Scythe (Server)", Section.SERVER, java.util.Collections.singletonList(new ConfigGroup("Scythe Settings", scServerFields))));
        List<ConfigField> cbServerFields = new ArrayList<>();
        cbServerFields.add(ConfigField.boolField("enableJumpHit", "Enable JumpHit", () -> ServerConfig.chainBladeEnableJumpHit, v -> ServerConfig.chainBladeEnableJumpHit = v, () -> ServerConfig.chainBladeEnableJumpHit = true).withTooltip("gui.lethalweaponry.tooltip.chainblade_enable_jumphit"));
        serverSubs.add(new SubSection("server_chainblade", "ChainBlade (Server)", Section.SERVER, java.util.Collections.singletonList(new ConfigGroup("ChainBlade Settings", cbServerFields))));
        sections.put(Section.SERVER, serverSubs);
        List<SubSection> enchantsSubs = new ArrayList<>();
        List<ConfigField> devFields = new ArrayList<>();
        devFields.add(ConfigField.intField("devolutionMaxLevel", "Devolution Max Level", 1, 10, () -> EnchantmentConfig.devolutionMaxLevel, v -> {
            if (EnchantmentConfig.devolutionMaxLevel != v) {
                EnchantmentConfig.devolutionMaxLevel = v;
                if (onStructureChanged != null) onStructureChanged.run();
            }
        }, () -> EnchantmentConfig.devolutionMaxLevel = 4).withTooltip("gui.lethalweaponry.tooltip.devolution_max_level").requiresRestart(ConfigField.RequiresRestart.GAME));
        devFields.add(ConfigField.floatField("devolutionChance", "Devolution Chance", 0.0f, 1.0f, () -> (float)EnchantmentConfig.devolutionChance, v -> EnchantmentConfig.devolutionChance = v, () -> EnchantmentConfig.devolutionChance = 0.10f).withTooltip("gui.lethalweaponry.tooltip.devolution_chance"));
        for (int i = 1; i <= EnchantmentConfig.devolutionMaxLevel; i++) {
            int lvl = i;
            devFields.add(ConfigField.intField("devolutionPointsL" + lvl, "Points (Lv " + lvl + ")", 1, 100,
                () -> EnchantmentConfig.getDevolutionPointsForLevel(lvl),
                v -> EnchantmentConfig.devolutionPointsPerLevel.put(lvl, v),
                () -> EnchantmentConfig.devolutionPointsPerLevel.put(lvl, EnchantmentConfig.getDefaultDevolutionPointsForLevel(lvl))
            ));
        }
        enchantsSubs.add(new SubSection("enchant_devolution", "Devolution", Section.ENCHANTS, java.util.Collections.singletonList(new ConfigGroup("Devolution Settings", devFields))));
        List<ConfigField> hemoFields = new ArrayList<>();
        hemoFields.add(ConfigField.intField("hemophiliaMaxLevel", "Max Level", 1, 10, () -> EnchantmentConfig.hemophiliaMaxLevel, v -> {
            if (EnchantmentConfig.hemophiliaMaxLevel != v) {
                EnchantmentConfig.hemophiliaMaxLevel = v;
                if (onStructureChanged != null) onStructureChanged.run();
            }
        }, () -> EnchantmentConfig.hemophiliaMaxLevel = 2).withTooltip("gui.lethalweaponry.tooltip.hemophilia_max_level").requiresRestart(ConfigField.RequiresRestart.GAME));
        hemoFields.add(ConfigField.floatField("hemophiliaBossModifier", "Boss Modifier", 0.1f, 1.0f, () -> EnchantmentConfig.hemophiliaBossModifier, v -> EnchantmentConfig.hemophiliaBossModifier = v, () -> EnchantmentConfig.hemophiliaBossModifier = 0.6f).withTooltip("gui.lethalweaponry.tooltip.hemophilia_boss_modifier"));
        for (int i = 1; i <= EnchantmentConfig.hemophiliaMaxLevel; i++) {
            int lvl = i;
            hemoFields.add(ConfigField.floatField("hemophiliaDamagePercentL" + lvl, "Damage % (Lv " + lvl + ")", 0.01f, 1.0f,
                () -> EnchantmentConfig.getHemophiliaDamagePercentForLevel(lvl),
                v -> EnchantmentConfig.hemophiliaDamagePercentPerLevel.put(lvl, v),
                () -> EnchantmentConfig.hemophiliaDamagePercentPerLevel.put(lvl, EnchantmentConfig.getDefaultHemophiliaDamagePercentForLevel(lvl))
            ));
        }
        enchantsSubs.add(new SubSection("enchant_hemophilia", "Hemophilia", Section.ENCHANTS, java.util.Collections.singletonList(new ConfigGroup("Hemophilia Settings", hemoFields))));
        List<ConfigField> soulFields = new ArrayList<>();
        soulFields.add(ConfigField.intField("soulHarvestMaxLevel", "Max Level", 1, 10, () -> EnchantmentConfig.soulHarvestMaxLevel, v -> {
            if (EnchantmentConfig.soulHarvestMaxLevel != v) {
                EnchantmentConfig.soulHarvestMaxLevel = v;
                if (onStructureChanged != null) onStructureChanged.run();
            }
        }, () -> EnchantmentConfig.soulHarvestMaxLevel = 3).withTooltip("gui.lethalweaponry.tooltip.soulharvest_max_level").requiresRestart(ConfigField.RequiresRestart.GAME));
        soulFields.add(ConfigField.floatField("soulHarvestMinHeal", "Min Heal %", 0.01f, 1.0f, () -> EnchantmentConfig.soulHarvestMinHeal, v -> EnchantmentConfig.soulHarvestMinHeal = v, () -> EnchantmentConfig.soulHarvestMinHeal = 0.10f).withTooltip("gui.lethalweaponry.tooltip.soulharvest_min_heal"));
        soulFields.add(ConfigField.floatField("soulHarvestMaxHeal", "Max Heal %", 0.01f, 1.0f, () -> EnchantmentConfig.soulHarvestMaxHeal, v -> EnchantmentConfig.soulHarvestMaxHeal = v, () -> EnchantmentConfig.soulHarvestMaxHeal = 0.25f).withTooltip("gui.lethalweaponry.tooltip.soulharvest_max_heal"));
        for (int i = 1; i <= EnchantmentConfig.soulHarvestMaxLevel; i++) {
            int lvl = i;
            soulFields.add(ConfigField.floatField("soulHarvestChanceL" + lvl, "Chance (Lv " + lvl + ")", 0.0f, 1.0f,
                () -> EnchantmentConfig.getSoulHarvestChanceForLevel(lvl),
                v -> EnchantmentConfig.soulHarvestChancePerLevel.put(lvl, v),
                () -> EnchantmentConfig.soulHarvestChancePerLevel.put(lvl, EnchantmentConfig.getDefaultSoulHarvestChanceForLevel(lvl))
            ));
        }
        enchantsSubs.add(new SubSection("enchant_soul_harvest", "Soul Harvest", Section.ENCHANTS, java.util.Collections.singletonList(new ConfigGroup("Soul Harvest Settings", soulFields))));
        List<ConfigField> sevFields = new ArrayList<>();
        sevFields.add(ConfigField.intField("severanceMaxLevel", "Max Level", 1, 10, () -> EnchantmentConfig.severanceMaxLevel, v -> {
            if (EnchantmentConfig.severanceMaxLevel != v) {
                EnchantmentConfig.severanceMaxLevel = v;
                if (onStructureChanged != null) onStructureChanged.run();
            }
        }, () -> EnchantmentConfig.severanceMaxLevel = 2).withTooltip("gui.lethalweaponry.tooltip.severance_max_level").requiresRestart(ConfigField.RequiresRestart.GAME));
        for (int i = 1; i <= EnchantmentConfig.severanceMaxLevel; i++) {
            int lvl = i;
            sevFields.add(ConfigField.floatField("severanceDurationL" + lvl, "Duration (s) (Lv " + lvl + ")", 0.5f, 60.0f,
                () -> EnchantmentConfig.getSeveranceDurationForLevel(lvl),
                v -> EnchantmentConfig.severanceDurationPerLevel.put(lvl, v),
                () -> EnchantmentConfig.severanceDurationPerLevel.put(lvl, EnchantmentConfig.getDefaultSeveranceDurationForLevel(lvl))
            ));
        }
        enchantsSubs.add(new SubSection("enchant_severance", "Severance", Section.ENCHANTS, java.util.Collections.singletonList(new ConfigGroup("Severance Settings", sevFields))));
        sections.put(Section.ENCHANTS, enchantsSubs);
        List<SubSection> clientSubs = new ArrayList<>();
        List<ConfigField> interfaceFields = new ArrayList<>();
        interfaceFields.add(ConfigField.boolField("showGuideButton", "Main Menu Guide Button", () -> ClientConfig.showGuideButton, v -> ClientConfig.showGuideButton = v, () -> ClientConfig.showGuideButton = true));
        interfaceFields.add(ConfigField.boolField("showDevWarning", "Show Dev Warning Popup", () -> ClientConfig.showDevWarning, v -> ClientConfig.showDevWarning = v, () -> ClientConfig.showDevWarning = true).withAction("View", () -> {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
            mc.displayGuiScreen(new DevWarningOverlay(mc.currentScreen));
        }));
        interfaceFields.add(ConfigField.boolField("showCompatWarning", "Show Compat Warning Popup", () -> ClientConfig.showCompatWarning, v -> ClientConfig.showCompatWarning = v, () -> ClientConfig.showCompatWarning = true).withAction("View", () -> {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
            mc.displayGuiScreen(new CompatWarningOverlay(mc.currentScreen));
        }));
        clientSubs.add(new SubSection("client_interface", "Interface", Section.CLIENT, java.util.Collections.singletonList(new ConfigGroup("Interface", interfaceFields))));
        List<ConfigField> katanaVisuals = new ArrayList<>();
        katanaVisuals.add(ConfigField.boolField("bloodPactEnabled", "Blood Pact Visual", () -> ClientConfig.bloodPactEnabled, v -> ClientConfig.bloodPactEnabled = v, () -> ClientConfig.bloodPactEnabled = true).withTooltip("gui.lethalweaponry.tooltip.blood_pact_enabled"));
        katanaVisuals.add(ConfigField.intField("bloodPactParticleCount", "Pact Particle Density", 1, 100, () -> ClientConfig.bloodPactParticleCount, v -> ClientConfig.bloodPactParticleCount = v, () -> ClientConfig.bloodPactParticleCount = 5));
        katanaVisuals.add(ConfigField.boolField("bleedingParticles", "Bleeding Particles", () -> ClientConfig.bleedingParticleEnabled, v -> ClientConfig.bleedingParticleEnabled = v, () -> ClientConfig.bleedingParticleEnabled = true));
        clientSubs.add(new SubSection("client_katana_visuals", "Katana Visuals", Section.CLIENT, java.util.Collections.singletonList(new ConfigGroup("Katana", katanaVisuals))));
        List<ConfigField> scytheVisuals = new ArrayList<>();
        scytheVisuals.add(ConfigField.boolField("scytheEnableSkullIndicator", "Skull Indicator", () -> ClientConfig.scytheEnableSkullIndicator, v -> ClientConfig.scytheEnableSkullIndicator = v, () -> ClientConfig.scytheEnableSkullIndicator = true));
        clientSubs.add(new SubSection("client_scythe_visuals", "Scythe Visuals", Section.CLIENT, java.util.Collections.singletonList(new ConfigGroup("Scythe", scytheVisuals))));
        List<ConfigField> warhammerVisuals = new ArrayList<>();
        warhammerVisuals.add(ConfigField.boolField("aoeEnabled", "AOE Particles Enabled", () -> ClientConfig.aoeEnabled, v -> ClientConfig.aoeEnabled = v, () -> ClientConfig.aoeEnabled = true).withTooltip("gui.lethalweaponry.tooltip.aoe_enabled"));
        warhammerVisuals.add(ConfigField.floatField("aoeCountMultiplier", "AOE Particle Count Multiplier", 0.1f, 5.0f, () -> ClientConfig.aoeParticleCountMultiplier, v -> ClientConfig.aoeParticleCountMultiplier = v, () -> ClientConfig.aoeParticleCountMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.aoe_count_multiplier"));
        warhammerVisuals.add(ConfigField.floatField("aoeDensityMultiplier", "AOE Particle Density Multiplier", 0.1f, 5.0f, () -> ClientConfig.aoeParticleDensityMultiplier, v -> ClientConfig.aoeParticleDensityMultiplier = v, () -> ClientConfig.aoeParticleDensityMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.aoe_density_multiplier"));
        warhammerVisuals.add(ConfigField.floatField("aoeHeightMultiplier", "AOE Particle Height Multiplier", 0.1f, 5.0f, () -> ClientConfig.aoeParticleHeightMultiplier, v -> ClientConfig.aoeParticleHeightMultiplier = v, () -> ClientConfig.aoeParticleHeightMultiplier = 1.0f).withTooltip("gui.lethalweaponry.tooltip.aoe_height_multiplier"));
        clientSubs.add(new SubSection("client_warhammer_visuals", "Warhammer Visuals", Section.CLIENT, java.util.Collections.singletonList(new ConfigGroup("Warhammer", warhammerVisuals))));
        sections.put(Section.CLIENT, clientSubs);
    }
    public static Map<Section, List<SubSection>> getSections() {
        return sections;
    }
    public static List<SubSection> getSubSections(Section section) {
        return sections.getOrDefault(section, new ArrayList<SubSection>());
    }
    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}