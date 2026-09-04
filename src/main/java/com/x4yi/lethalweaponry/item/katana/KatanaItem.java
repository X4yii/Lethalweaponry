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
    public boolean onEntitySwing(EntityLivingBase entityLiving, net.minecraft.item.ItemStack stack) {
        if (entityLiving.world.isRemote && entityLiving instanceof EntityPlayer) {
            boolean isOffhand = entityLiving.getHeldItemOffhand() == stack;
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToServer(new com.x4yi.lethalweaponry.network.PacketHitSlash(isOffhand));
        }
        return super.onEntitySwing(entityLiving, stack);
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
            int hemophiliaLevel = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(com.x4yi.lethalweaponry.init.ModEnchantments.HEMOPHILIA, stack);
            applyBleeding(target, ServerConfig.katanaBleedingDurationMultiplier, ServerConfig.katanaBleedingDamageMultiplier, hemophiliaLevel);
        }
        stack.damageItem(1, attacker);
        return true;
    }
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (!player.isSneaking() || !ServerConfig.katanaEnableBloodPact) {
            return new ActionResult<>(EnumActionResult.PASS, player.getHeldItem(hand));
        }
        ItemStack stack = player.getHeldItem(hand);
        KatanaConfig.KatanaMaterialEntry entry = KatanaConfig.getMaterial(materialName);
        if (entry == null) return new ActionResult<>(EnumActionResult.PASS, stack);
        BloodPactConfig config = entry.bloodPact;
        float adjustedRange = config.range * ServerConfig.katanaBloodPactRangeMultiplier;
        if (player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect() != null) {
                if (cap.getBloodPactEffect().isActive()) {
                    EntityLivingBase target = findTargetInFront(player, adjustedRange, true);
                    if (target != null && cap.getBloodPactEffect().getTargetEntityIds().contains(target.getEntityId())) {
                        cap.getBloodPactEffect().executeFatality(target);
                        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                    } else {
                        return new ActionResult<>(EnumActionResult.FAIL, stack);
                    }
                } else if (cap.getBloodPactEffect().getCooldownTicks() > 0) {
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
        applyBleeding(target, durationMultiplier, damageMultiplier, 0, 0);
    }
    public void applyBleeding(EntityLivingBase target, float durationMultiplier, float damageMultiplier, int hemophiliaLevel) {
        applyBleeding(target, durationMultiplier, damageMultiplier, hemophiliaLevel, 0);
    }
    public void applyBleeding(EntityLivingBase target, float durationMultiplier, float damageMultiplier, int hemophiliaLevel, int bonusLevels) {
        if (target == null || target.isDead) return;
        if (target.hasCapability(IBleedingCapability.CAPABILITY, null)) {
            IBleedingCapability cap = target.getCapability(IBleedingCapability.CAPABILITY, null);
            if (cap != null) {
                KatanaConfig.KatanaMaterialEntry entry = KatanaConfig.getMaterial(materialName);
                if (entry != null) {
                    BleedingConfig katanaBleeding = new BleedingConfig(
                            entry.bleeding.maxLevels,
                            (int) (entry.bleeding.baseDuration * durationMultiplier),
                            entry.bleeding.damagePerLevel * damageMultiplier,
                            entry.bleeding.tickInterval,
                            entry.bleeding.decayTicks
                    );
                    for (int i = 0; i < bonusLevels; i++) {
                        if (cap.getBleedingEffect().getLevel() < katanaBleeding.maxLevels) {
                            cap.getBleedingEffect().setLevel(cap.getBleedingEffect().getLevel() + 1);
                        }
                    }
                    cap.getBleedingEffect().apply(target, katanaBleeding, hemophiliaLevel);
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
    public void applyBloodPactDamage(EntityLivingBase target, EntityPlayer player) {
        if (target == null || player == null) return;
        if (player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect().isActive()) {
                if (cap.getBloodPactEffect().getTargetEntityIds().contains(target.getEntityId())) {
                    cap.getBloodPactEffect().onHitTarget(attackDamage);
                }
            }
        }
    }
    @Override
    public void onCriticalHit(EntityLivingBase target, EntityLivingBase attacker, ItemStack stack) {
    }
    @Override
    public String getWeaponType() {
        return "katana";
    }

    @Override
    public void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (target == null || target.isDead) return;
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() == this) {
                if (com.x4yi.lethalweaponry.config.ServerConfig.katanaIgnoresAdaptation && com.x4yi.lethalweaponry.util.SRPDamageHelper.isParasite(target)) {
                    if (target.getEntityData().getBoolean("katana_srp_bypass")) {
                        return;
                    }
                    if (!com.x4yi.lethalweaponry.util.SRPDamageHelper.isSRPDamage(event.getSource())) {
                        event.setCanceled(true);
                        try {
                            target.getEntityData().setBoolean("katana_srp_bypass", true);
                            target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaDamageSource(player, target), event.getAmount());
                        } finally {
                            target.getEntityData().removeTag("katana_srp_bypass");
                        }
                        return;
                    }
                }
                float baseDmg = getAttackDamage();
                float expectedSweep = 1.0F + net.minecraft.enchantment.EnchantmentHelper.getSweepingDamageRatio(player) * (float)player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                if (Math.abs(event.getAmount() - expectedSweep) < 0.1F) {
                    event.setCanceled(true);
                } else {
                    boolean isCrit = player.fallDistance > 0.0F && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(net.minecraft.init.MobEffects.BLINDNESS) && !player.isRiding();
                    boolean isSprint = player.isSprinting();
                    if (!isCrit && !isSprint) {
                        event.setAmount(event.getAmount() + baseDmg);
                    }
                }
            }
        }
    }

    @Override
    public void onCriticalHit(net.minecraftforge.event.entity.player.CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        net.minecraft.entity.Entity target = event.getTarget();
        if (player == null || target == null || !(target instanceof EntityLivingBase)) return;
        net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty() || stack.getItem() != this) return;
        
        boolean isCrit = (event.isVanillaCritical() && event.getResult() != net.minecraftforge.fml.common.eventhandler.Event.Result.DENY) || event.getResult() == net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW;
        if (isCrit) {
            this.onCriticalHit((EntityLivingBase) target, player, stack);
            event.setDamageModifier(1.5f);
            if (!target.world.isRemote) {
                target.addVelocity(-net.minecraft.util.math.MathHelper.sin(player.rotationYaw * (float)Math.PI / 180.0F) * 1.5F,
                                   0.2D,
                                   net.minecraft.util.math.MathHelper.cos(player.rotationYaw * (float)Math.PI / 180.0F) * 1.5F);
                target.velocityChanged = true;
            }
        }
    }
}