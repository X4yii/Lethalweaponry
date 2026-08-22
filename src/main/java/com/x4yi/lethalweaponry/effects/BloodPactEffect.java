package com.x4yi.lethalweaponry.effects;
import com.x4yi.lethalweaponry.config.BloodPactConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
public class BloodPactEffect {
    private static final UUID BLOOD_PACT_SPEED_UUID = UUID.fromString("6d7f022b-2a71-46ab-a021-e0e56b4685ff");
    private static final UUID BLOOD_PACT_ATTACK_SPEED_UUID = UUID.fromString("a1b6a7b3-c15c-4d57-b088-348f9fa4ea88");
    private static final UUID BLOOD_PACT_REACH_UUID = UUID.fromString("2d7d8e6a-5a91-4d37-88cc-f5e94b26715f");
    private EntityPlayer player;
    private final List<Integer> targetEntityIds = new ArrayList<>();
    private final List<EntityLivingBase> targetEntities = new ArrayList<>();
    private boolean active;
    private int ticksSinceLastDrain;
    private float range;
    private float drainPercent;
    private float tetherBreakDistance;
    private int remainingTicks;
    private int maxDurationTicks;
    private int madness;
    private int maxTargets;
    private float fieldRadius;
    private float repulsionForce;
    private float attractionForce;
    private int baseDurationTicks;
    private int hitBonusTicks;
    private int damagePenaltyTicks;
    private int burstTimer;
    private int burstImpactTimer;
    private float storedBurstDamage;
    private float accumulatedDamage;
    private float aoeAttackSize;
    private int cooldownTicks;
    private int maxCooldownTicks;
    private int ticksActive;
    private int prevMadness = -1;
    private int prevBurstTimer = -1;
    private int prevBurstImpactTimer = -1;
    private float prevAccumulatedDamage = -1;
    private int prevCooldownTicks = -1;
    private String prevTargetIdsStr = "";
    public BloodPactEffect() {
        this.player = null;
        this.active = false;
        this.ticksSinceLastDrain = 0;
        this.range = 8.0f;
        this.drainPercent = 0.15f;
        this.tetherBreakDistance = 12.0f;
        this.fieldRadius = 5.0f;
        this.repulsionForce = 0.20f;
        this.attractionForce = 0.03f;
        this.baseDurationTicks = 100;
        this.hitBonusTicks = 40;
        this.damagePenaltyTicks = 40;
        this.remainingTicks = 0;
        this.madness = 0;
        this.maxTargets = 3;
        this.burstTimer = 200;
        this.burstImpactTimer = 0;
        this.storedBurstDamage = 0.0f;
        this.accumulatedDamage = 0.0f;
        this.aoeAttackSize = 1.5f;
        this.cooldownTicks = 0;
        this.maxCooldownTicks = 0;
        this.ticksActive = 0;
    }
    public void activate(EntityPlayer player, EntityLivingBase target, BloodPactConfig config) {
        if (this.active) return;
        this.player = player;
        this.active = true;
        this.targetEntityIds.clear();
        this.targetEntities.clear();
        this.madness = 0;
        this.burstTimer = 200;
        this.burstImpactTimer = 0;
        this.storedBurstDamage = 0.0f;
        this.accumulatedDamage = 0.0f;
        this.ticksActive = 0;
        if (config != null) {
            this.range = config.range;
            this.drainPercent = config.drainPercent;
            this.tetherBreakDistance = config.tetherBreakDistance;
            this.fieldRadius = config.fieldRadius;
            this.repulsionForce = com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactRepulsionForce;
            this.attractionForce = config.attractionForce;
            this.baseDurationTicks = (int) (com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactBaseDurationSeconds * 20);
            this.hitBonusTicks = config.hitBonusTicks;
            this.damagePenaltyTicks = config.damagePenaltyTicks;
            this.aoeAttackSize = config.aoeAttackSize;
        } else {
            this.baseDurationTicks = (int) (com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactBaseDurationSeconds * 20);
        }
        this.remainingTicks = 100;
        this.maxDurationTicks = this.baseDurationTicks;
        this.ticksSinceLastDrain = 0;
        if (target != null) {
            this.targetEntityIds.add(target.getEntityId());
            this.targetEntities.add(target);
            if (player != null && !player.world.isRemote && config != null && config.maxTargets > 1) {
                double aoeRadius = 3.0D;
                net.minecraft.util.math.AxisAlignedBB aabb = target.getEntityBoundingBox().grow(aoeRadius);
                java.util.List<EntityLivingBase> nearby = player.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
                nearby.sort((e1, e2) -> Double.compare(player.getDistanceSq(e1), player.getDistanceSq(e2)));
                for (EntityLivingBase entity : nearby) {
                    if (this.targetEntityIds.size() >= config.maxTargets) break;
                    if (entity == null || entity == player || entity == target || entity.isDead) continue;
                    this.targetEntityIds.add(entity.getEntityId());
                    this.targetEntities.add(entity);
                }
            }
        }
        com.x4yi.lethalweaponry.event.handler.StatusEffectHandler.activeBloodPactPlayers.add(player);
        syncToTrackingAndSelf();
    }
    public void deactivate() {
        this.active = false;
        if (player != null) {
            com.x4yi.lethalweaponry.event.handler.StatusEffectHandler.activeBloodPactPlayers.remove(player);
        }
        removeModifiers();
        this.targetEntities.clear();
        this.targetEntityIds.clear();
        this.remainingTicks = 0;
        this.madness = 0;
        this.ticksSinceLastDrain = 0;
        this.burstTimer = 200;
        this.burstImpactTimer = 0;
        this.storedBurstDamage = 0.0f;
        this.accumulatedDamage = 0.0f;
        this.cooldownTicks = 100 + (int)(this.ticksActive * 0.2f);
        this.maxCooldownTicks = this.cooldownTicks;
        syncToTrackingAndSelf();
    }
    public void tick(EntityPlayer targetPlayer) {
        if (targetPlayer == null) return;
        this.player = targetPlayer;
        if (!active) {
            if (cooldownTicks > 0) {
                cooldownTicks--;
                if (cooldownTicks % 20 == 0 || cooldownTicks == 0) {
                    syncToTrackingAndSelf();
                }
            }
            return;
        }
        this.ticksActive++;
        if (targetEntities.isEmpty() && !targetEntityIds.isEmpty() && player.world != null) {
            for (int id : targetEntityIds) {
                net.minecraft.entity.Entity e = player.world.getEntityByID(id);
                if (e instanceof EntityLivingBase) {
                    targetEntities.add((EntityLivingBase) e);
                }
            }
        }
        if (player.isDead) {
            deactivate();
            return;
        }
        remainingTicks--;
        if (remainingTicks <= 0) {
            deactivate();
            return;
        }
        if (player.ticksExisted % 40 == 0 && !player.world.isRemote) {
            player.heal(1.0F);
            if (madness > 0) {
                madness = Math.max(0, madness - 5);
            }
        }
        if (!player.world.isRemote) {
            boolean removed = targetEntities.removeIf(e -> e.isDead || e.getHealth() <= 0.0f || player.world.getEntityByID(e.getEntityId()) == null);
            double maxDist = tetherBreakDistance * com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactRangeMultiplier;
            removed |= targetEntities.removeIf(e -> player.getDistance(e) > maxDist);
            if (targetEntities.isEmpty()) {
                if (accumulatedDamage > 0.0F) {
                    player.heal(accumulatedDamage);
                }
                deactivate();
                return;
            }
            if (removed) {
                targetEntityIds.clear();
                for (EntityLivingBase e : targetEntities) {
                    targetEntityIds.add(e.getEntityId());
                }
                syncToTrackingAndSelf();
            }
            updateModifiers();
            if (burstImpactTimer > 0) {
                burstImpactTimer--;
                if (burstImpactTimer <= 0) {
                    executeBurstImpact();
                    if (!active) return;
                }
            }
            if (burstTimer > 0) {
                burstTimer--;
            } else {
                if (burstImpactTimer <= 0) {
                    storedBurstDamage = accumulatedDamage;
                    accumulatedDamage = 0.0F;
                    burstImpactTimer = 20;
                    burstTimer = 200;
                    syncToTrackingAndSelf();
                }
            }
            BloodPactPhysicsManager.applyRepulsionField(player, targetEntityIds, fieldRadius, com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactRepulsionForce);
            float leashDist = tetherBreakDistance * (float)com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactRangeMultiplier;
            BloodPactPhysicsManager.applyLeash(player, targetEntities, leashDist, attractionForce);
            applyParticleDamage();
            checkAndDeltaSync();
        }
    }
    private void applyParticleDamage() {
        if (player == null || player.world.isRemote) return;
        int maxParticles = (int) (accumulatedDamage / 5.0f);
        if (maxParticles <= 0) return;
        if (player.ticksExisted % 10 == 0) {
            double radius = (double) fieldRadius;
            net.minecraft.util.math.AxisAlignedBB aabb = player.getEntityBoundingBox().grow(radius);
            java.util.List<EntityLivingBase> nearby = player.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
            int strikes = 0;
            for (EntityLivingBase mob : nearby) {
                if (mob == null || mob == player || mob.isDead) continue;
                if (targetEntityIds.contains(mob.getEntityId())) continue;
                if (mob.isEntityInvulnerable(net.minecraft.util.DamageSource.GENERIC)) continue;
                double dist = player.getDistance(mob);
                if (dist <= radius) {
                    net.minecraft.util.DamageSource src = new com.x4yi.lethalweaponry.util.DamageSourceBloodPactParticle(player);
                    if (net.minecraftforge.fml.common.Loader.isModLoaded("srparasites")) {
                        if (mob.getClass().getName().contains("scapeandrunparasites")) {
                            src = net.minecraft.util.DamageSource.OUT_OF_WORLD;
                        }
                    }
                    mob.attackEntityFrom(src, 1.0f);
                    mob.hurtResistantTime = 0;
                    strikes++;
                    if (strikes >= maxParticles) break;
                }
            }
        }
    }
    private void checkAndDeltaSync() {
        boolean changed = false;
        if (madness != prevMadness) { changed = true; prevMadness = madness; }
        if (burstTimer != prevBurstTimer) { changed = true; prevBurstTimer = burstTimer; }
        if (burstImpactTimer != prevBurstImpactTimer) { changed = true; prevBurstImpactTimer = burstImpactTimer; }
        if (Math.abs(accumulatedDamage - prevAccumulatedDamage) > 0.1f) { changed = true; prevAccumulatedDamage = accumulatedDamage; }
        if (cooldownTicks != prevCooldownTicks) { changed = true; prevCooldownTicks = cooldownTicks; }
        String currTargets = targetEntityIds.toString();
        if (!currTargets.equals(prevTargetIdsStr)) { changed = true; prevTargetIdsStr = currTargets; }
        if (changed) {
            syncToTrackingAndSelf();
        }
    }
    public void onHitTarget(float damageDealt) {
        if (!active || targetEntities.isEmpty() || player == null) return;
        float healAmount = damageDealt * drainPercent * com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactDrainMultiplier;
        if (healAmount > 0) {
            player.heal(healAmount);
        }
    }
    private void executeBurstImpact() {
        BloodPactBurstHandler.execute(this);
    }
    public void syncClient(boolean active, int[] targetEntityIds, int remainingTicks, int madness, int burstTimer, float accumulatedDamage, int burstImpactTimer, int maxDurationTicks, int cooldownTicks, int maxCooldownTicks) {
        this.active = active;
        this.targetEntityIds.clear();
        if (targetEntityIds != null) {
            for (int id : targetEntityIds) {
                this.targetEntityIds.add(id);
            }
        }
        this.remainingTicks = remainingTicks;
        this.madness = madness;
        this.burstTimer = burstTimer;
        this.accumulatedDamage = accumulatedDamage;
        this.burstImpactTimer = burstImpactTimer;
        this.maxDurationTicks = maxDurationTicks;
        this.cooldownTicks = cooldownTicks;
        this.maxCooldownTicks = maxCooldownTicks;
    }
    public void syncToTrackingAndSelf() {
        BloodPactNetworkManager.syncToTrackingAndSelf(this, player);
    }
    private void updateModifiers() {
        if (player == null || player.world.isRemote) return;
        IAttributeInstance speedAttr = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        IAttributeInstance attackSpeedAttr = player.getEntityAttribute(SharedMonsterAttributes.ATTACK_SPEED);
        IAttributeInstance reachAttr = player.getEntityAttribute(EntityPlayer.REACH_DISTANCE);
        if (speedAttr != null) {
            speedAttr.removeModifier(BLOOD_PACT_SPEED_UUID);
            if (active && madness > 0) {
                double speedBonus = (madness / 100.0D) * 0.20D;
                speedAttr.applyModifier(new AttributeModifier(BLOOD_PACT_SPEED_UUID, "Blood Pact Speed Buff", speedBonus, 2));
            }
        }
        if (attackSpeedAttr != null) {
            attackSpeedAttr.removeModifier(BLOOD_PACT_ATTACK_SPEED_UUID);
            if (active && madness > 0) {
                double attackSpeedBonus = (madness / 100.0D) * 0.50D;
                attackSpeedAttr.applyModifier(new AttributeModifier(BLOOD_PACT_ATTACK_SPEED_UUID, "Blood Pact Attack Speed Buff", attackSpeedBonus, 2));
            }
        }
        if (reachAttr != null) {
            reachAttr.removeModifier(BLOOD_PACT_REACH_UUID);
            if (active) {
                reachAttr.applyModifier(new AttributeModifier(BLOOD_PACT_REACH_UUID, "Blood Pact Reach Buff", 1.0D, 0));
            }
        }
        if (active && madness >= 40) {
            player.stepHeight = 1.25f;
        } else {
            player.stepHeight = 0.6f;
        }
    }
    private void removeModifiers() {
        if (player == null || player.world.isRemote) return;
        IAttributeInstance speedAttr = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        IAttributeInstance attackSpeedAttr = player.getEntityAttribute(SharedMonsterAttributes.ATTACK_SPEED);
        IAttributeInstance reachAttr = player.getEntityAttribute(EntityPlayer.REACH_DISTANCE);
        if (speedAttr != null) {
            speedAttr.removeModifier(BLOOD_PACT_SPEED_UUID);
        }
        if (attackSpeedAttr != null) {
            attackSpeedAttr.removeModifier(BLOOD_PACT_ATTACK_SPEED_UUID);
        }
        if (reachAttr != null) {
            reachAttr.removeModifier(BLOOD_PACT_REACH_UUID);
        }
        player.stepHeight = 0.6f;
    }
    public void executeFatality(EntityLivingBase target) {
        BloodPactFatalityHandler.execute(this, target);
    }
    public void addDurationBonus() {
        this.remainingTicks = Math.min(this.maxDurationTicks, this.remainingTicks + this.hitBonusTicks);
        syncToTrackingAndSelf();
    }
    public void subtractDurationPenalty(int ticksToSubtract) {
        this.remainingTicks = Math.max(0, this.remainingTicks - ticksToSubtract);
        syncToTrackingAndSelf();
    }
    public boolean isActive() {
        return active;
    }
    public EntityPlayer getPlayer() {
        return player;
    }
    public List<EntityLivingBase> getTargetEntities() {
        return targetEntities;
    }
    public List<Integer> getTargetEntityIds() {
        return targetEntityIds;
    }
    public int[] getTargetEntityIdsArray() {
        int[] arr = new int[targetEntityIds.size()];
        for (int i = 0; i < targetEntityIds.size(); i++) {
            arr[i] = targetEntityIds.get(i);
        }
        return arr;
    }
    public int getRemainingTicks() {
        return remainingTicks;
    }
    public int getMaxDurationTicks() {
        return maxDurationTicks == 0 ? 1 : maxDurationTicks;
    }
    public void setRemainingTicks(int ticks) {
        this.remainingTicks = ticks;
    }
    public int getMadness() {
        return madness;
    }
    public void setMadness(int madness) {
        this.madness = madness;
    }
    public int getCooldownTicks() {
        return cooldownTicks;
    }
    public int getMaxCooldownTicks() {
        return maxCooldownTicks == 0 ? 1 : maxCooldownTicks;
    }
    public float getAoeAttackSize() {
        return aoeAttackSize;
    }
    public int getBurstTimer() {
        return burstTimer;
    }
    public void setBurstTimer(int timer) {
        this.burstTimer = timer;
    }
    public int getBurstImpactTimer() {
        return burstImpactTimer;
    }
    public void setBurstImpactTimer(int timer) {
        this.burstImpactTimer = timer;
    }
    public float getAccumulatedDamage() {
        return accumulatedDamage;
    }
    public void setAccumulatedDamage(float damage) {
        this.accumulatedDamage = damage;
    }
    public float getStoredBurstDamage() {
        return storedBurstDamage;
    }
    public void setStoredBurstDamage(float damage) {
        this.storedBurstDamage = damage;
    }
    public void addAccumulatedDamage(float damage) {
        this.accumulatedDamage += damage;
    }
    public NBTTagCompound serializeNBT() {
        return BloodPactNBTManager.serializeNBT(this);
    }
    public void deserializeNBT(NBTTagCompound nbt) {
        BloodPactNBTManager.deserializeNBT(this, nbt);
    }
    public void setActive(boolean active) { this.active = active; }
    public float getRange() { return range; }
    public void setRange(float range) { this.range = range; }
    public float getDrainPercent() { return drainPercent; }
    public void setDrainPercent(float dp) { this.drainPercent = dp; }
    public float getTetherBreakDistance() { return tetherBreakDistance; }
    public void setTetherBreakDistance(float tbd) { this.tetherBreakDistance = tbd; }
    public int getMaxTargets() { return maxTargets; }
    public void setMaxTargets(int mt) { this.maxTargets = mt; }
    public float getFieldRadius() { return fieldRadius; }
    public void setFieldRadius(float fr) { this.fieldRadius = fr; }
    public float getRepulsionForce() { return repulsionForce; }
    public void setRepulsionForce(float rf) { this.repulsionForce = rf; }
    public float getAttractionForce() { return attractionForce; }
    public void setAttractionForce(float af) { this.attractionForce = af; }
    public int getBaseDurationTicks() { return baseDurationTicks; }
    public void setBaseDurationTicks(int bdt) { this.baseDurationTicks = bdt; }
    public int getHitBonusTicks() { return hitBonusTicks; }
    public void setHitBonusTicks(int hbt) { this.hitBonusTicks = hbt; }
    public int getDamagePenaltyTicks() { return damagePenaltyTicks; }
    public void setDamagePenaltyTicks(int dpt) { this.damagePenaltyTicks = dpt; }
    public void setAoeAttackSize(float size) { this.aoeAttackSize = size; }
}