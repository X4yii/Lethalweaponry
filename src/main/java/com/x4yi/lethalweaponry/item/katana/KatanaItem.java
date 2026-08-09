package com.x4yi.lethalweaponry.item.katana;
import com.x4yi.lethalweaponry.capability.IBleedingCapability;
import com.x4yi.lethalweaponry.capability.IBloodPactCapability;
import com.x4yi.lethalweaponry.config.BleedingConfig;
import com.x4yi.lethalweaponry.config.BloodPactConfig;
import com.x4yi.lethalweaponry.config.HammerMaterialData;
import com.x4yi.lethalweaponry.config.ServerConfig;
import com.x4yi.lethalweaponry.config.KatanaConfig;
import com.x4yi.lethalweaponry.init.ModCreativeTabs;
import com.x4yi.lethalweaponry.item.base.ItemKatanaBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.List;
public class KatanaItem extends ItemKatanaBase {
    public KatanaItem(String materialName, HammerMaterialData data) {
        super(materialName, data);
        setCreativeTab(ModCreativeTabs.HAMMERS_UNBOUND);
    }
    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;
            if (ServerConfig.katanaEnableBloodPact) {
                applyBloodPactDamage(target, player);
            }
        }
        if (ServerConfig.katanaEnableBleeding) {
            applyBleeding(target, ServerConfig.katanaBleedingDurationMultiplier, ServerConfig.katanaBleedingDamageMultiplier);
        }
        stack.damageItem(1, attacker);
        return true;
    }
    @Override
    public void onCriticalHit(EntityLivingBase target, EntityLivingBase attacker, ItemStack stack) {
        // Bleeding is now handled universally in hitEntity.
    }
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (!ServerConfig.katanaEnableBloodPact) {
            return new ActionResult<>(EnumActionResult.PASS, player.getHeldItem(hand));
        }
        ItemStack stack = player.getHeldItem(hand);
        KatanaConfig.KatanaMaterialEntry entry = KatanaConfig.getMaterial(materialName);
        if (entry == null) return new ActionResult<>(EnumActionResult.PASS, stack);
        BloodPactConfig config = entry.bloodPact;
        float adjustedRange = config.range * ServerConfig.katanaBloodPactRangeMultiplier;
        if (player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect() != null && cap.getBloodPactEffect().isActive()) {
                EntityLivingBase target = findTargetInFront(player, adjustedRange, true);
                if (target != null && cap.getBloodPactEffect().getTargetEntityIds().contains(target.getEntityId())) {
                    cap.getBloodPactEffect().executeFatality(target);
                    return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                } else {
                    return new ActionResult<>(EnumActionResult.FAIL, stack);
                }
            }
        }
        EntityLivingBase target = findTargetInFront(player, adjustedRange, false);
        if (target != null) {
            activateBloodPact(player, target);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }
    private EntityLivingBase findTargetInFront(EntityPlayer player, float range, boolean strict) {
        if (range <= 0) return null;
        Vec3d start = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d end = start.addVector(look.x * range, look.y * range, look.z * range);
        EntityLivingBase closest = null;
        double closestDist = range * range;
        for (EntityLivingBase entity : player.world.getEntitiesWithinAABB(EntityLivingBase.class, player.getEntityBoundingBox().grow(range))) {
            if (entity == player || entity.isDead) continue;
            AxisAlignedBB aabb = entity.getEntityBoundingBox();
            if (!strict) {
                aabb = aabb.grow(0.3F);
            }
            net.minecraft.util.math.RayTraceResult intercept = aabb.calculateIntercept(start, end);
            if (intercept != null) {
                double dist = start.squareDistanceTo(intercept.hitVec);
                if (dist < closestDist) {
                    closestDist = dist;
                    closest = entity;
                }
            }
        }
        return closest;
    }
    public void applyBleeding(EntityLivingBase target, float durationMultiplier, float damageMultiplier) {
        if (target == null || target.isDead) return;
        if (target.hasCapability(IBleedingCapability.CAPABILITY, null)) {
            IBleedingCapability cap = target.getCapability(IBleedingCapability.CAPABILITY, null);
            if (cap != null) {
                KatanaConfig.KatanaMaterialEntry entry = KatanaConfig.getMaterial(materialName);
                if (entry != null) {
                    BleedingConfig adjusted = new BleedingConfig(
                            entry.bleeding.maxLevels,
                            (int) (entry.bleeding.baseDuration * durationMultiplier),
                            entry.bleeding.damagePerLevel * damageMultiplier,
                            entry.bleeding.tickInterval,
                            entry.bleeding.decayTicks
                    );
                    cap.getBleedingEffect().apply(target, adjusted);
                    com.x4yi.lethalweaponry.event.HammerCombatHandler.activeBleedingEntities.add(target);
                }
            }
        }
    }
    private void activateBloodPact(EntityPlayer player, EntityLivingBase target) {
        if (target == null || target.isDead || player == null) return;
        if (player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null) {
                KatanaConfig.KatanaMaterialEntry entry = KatanaConfig.getMaterial(materialName);
                if (entry != null) {
                    cap.getBloodPactEffect().activate(player, target, entry.bloodPact);
                }
            }
        }
    }
    private void applyBloodPactDamage(EntityLivingBase target, EntityPlayer player) {
        if (target == null || player == null) return;
        if (player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect().isActive()) {
                cap.getBloodPactEffect().onHitTarget(attackDamage);
            }
        }
    }
    public void performAoE(EntityPlayer player, int targetEntityId) {
        if (player.world.isRemote) return;
        
        if (player.getCooledAttackStrength(0.5F) < 0.9F) return;
        player.resetCooldown();
        
        player.world.playSound(null, player.posX, player.posY, player.posZ, net.minecraft.init.SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, player.getSoundCategory(), 1.0F, 1.0F);
        if (player.world instanceof net.minecraft.world.WorldServer) {
            net.minecraft.util.math.Vec3d look = player.getLook(1.0F);
            ((net.minecraft.world.WorldServer)player.world).spawnParticle(
                net.minecraft.util.EnumParticleTypes.SWEEP_ATTACK,
                player.posX + look.x, player.posY + (player.height * 0.5D) + look.y, player.posZ + look.z,
                1, 0.0, 0.0, 0.0, 0.0
            );
        }

        // Vanilla sweep is too small for empty swings (it relies on being close to a hit target).
        // Growing by 2.5 gives us enough volume to catch entities within the 3-block melee range.
        net.minecraft.util.math.AxisAlignedBB aabb = player.getEntityBoundingBox().grow(2.5D, 1.0D, 2.5D);
        java.util.List<EntityLivingBase> list = player.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
        float damage = (float) player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        
        EntityLivingBase target = null;
        if (targetEntityId != -1) {
            net.minecraft.entity.Entity e = player.world.getEntityByID(targetEntityId);
            if (e instanceof EntityLivingBase) {
                target = (EntityLivingBase) e;
            }
        }
        
        for (EntityLivingBase entity : list) {
            // Check distance < 14.0D (approx 3.7 blocks) to ensure we hit what's in normal melee reach
            if (entity != player && !entity.isDead && (target == null || entity.getEntityId() != target.getEntityId()) && player.getDistanceSq(entity) < 14.0D) {
                entity.knockBack(player, 0.4F, (double)net.minecraft.util.math.MathHelper.sin(player.rotationYaw * 0.017453292F), (double)(-net.minecraft.util.math.MathHelper.cos(player.rotationYaw * 0.017453292F)));
                entity.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(player), damage);
            }
        }
    }
    @Override
    public String getWeaponType() {
        return "katana";
    }
}