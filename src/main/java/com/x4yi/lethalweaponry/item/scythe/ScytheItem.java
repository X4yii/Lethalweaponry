package com.x4yi.lethalweaponry.item.scythe;
import com.x4yi.lethalweaponry.config.HammerMaterialData;
import com.x4yi.lethalweaponry.config.ScytheConfig;
import com.x4yi.lethalweaponry.init.ModCreativeTabs;
import com.x4yi.lethalweaponry.item.base.ItemScytheBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import java.util.List;
import com.x4yi.lethalweaponry.capability.IBleedingCapability;
import com.x4yi.lethalweaponry.config.BleedingConfig;
public class ScytheItem extends ItemScytheBase {
    public ScytheItem(String materialName, HammerMaterialData data) {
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
        ScytheConfig.ScytheMaterialEntry entry = ScytheConfig.getMaterial(materialName);
        if (entry != null) {
            target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, entry.scythe.slownessDurationTicks, entry.scythe.slownessLevel));
        }
        stack.damageItem(1, attacker);
        return true;
    }
    @Override
    protected int getMaxEssence() {
        ScytheConfig.ScytheMaterialEntry entry = ScytheConfig.getMaterial(materialName);
        return entry != null ? entry.scythe.maxEssence : 100;
    }
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        ScytheConfig.ScytheMaterialEntry entry = ScytheConfig.getMaterial(materialName);
        if (entry == null) return new ActionResult<>(EnumActionResult.PASS, stack);
        if (player.isSneaking() && getEssence(stack) >= entry.scythe.maxEssence && com.x4yi.lethalweaponry.config.ServerConfig.scytheEnableExecution) {
            setEssence(stack, 0);
            Vec3d look = player.getLookVec();
            player.addVelocity(look.x * 2.0, 0.2, look.z * 2.0);
            player.velocityChanged = true;
            if (!world.isRemote) {
                AxisAlignedBB dashBox = player.getEntityBoundingBox().grow(2.0, 1.0, 2.0).offset(look.x * 2.0, 0, look.z * 2.0);
                List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, dashBox);
                for (EntityLivingBase target : targets) {
                    if (target != player && !target.isDead) {
                        float maxHp = target.getMaxHealth();
                        float currentHp = target.getHealth();
                        float threshold = entry.scythe.executeThreshold;
                        if (com.x4yi.lethalweaponry.init.ModPotions.SEVERED != null && target.isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.SEVERED)) {
                            threshold += 0.20f;
                        }
                        if (currentHp / maxHp <= threshold) {
                            target.attackEntityFrom(DamageSource.causePlayerDamage(player).setDamageBypassesArmor().setDamageIsAbsolute(), maxHp * 10);
                            if (world instanceof net.minecraft.world.WorldServer) {
                                ((net.minecraft.world.WorldServer) world).spawnParticle(net.minecraft.util.EnumParticleTypes.SWEEP_ATTACK, target.posX, target.posY + target.height / 2, target.posZ, 5, 0.5, 0.5, 0.5, 0);
                                ((net.minecraft.world.WorldServer) world).spawnParticle(net.minecraft.util.EnumParticleTypes.REDSTONE, target.posX, target.posY + target.height / 2, target.posZ, 20, 0.5, 0.5, 0.5, 0);
                            }
                            if (player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                                com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                                if (cap != null) {
                                    cap.setInvulnerabilityTicks(entry.scythe.eDashInvulnerabilityTicks);
                                }
                            }
                        } else {
                            target.attackEntityFrom(DamageSource.causePlayerDamage(player), getAttackDamage() * entry.scythe.eDashDamageMultiplier);
                            applyBleedingDash(target, entry.scythe.eDashBleedLevel);
                        }
                    }
                }
                world.playSound(null, player.posX, player.posY, player.posZ, net.minecraft.init.SoundEvents.ENTITY_ENDERDRAGON_FLAP, net.minecraft.util.SoundCategory.PLAYERS, 1.0f, 1.5f);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }
    private void applyBleedingDash(EntityLivingBase target, int bleedLevel) {
        if (target == null || target.isDead) return;
        if (target.hasCapability(IBleedingCapability.CAPABILITY, null)) {
            IBleedingCapability cap = target.getCapability(IBleedingCapability.CAPABILITY, null);
            if (cap != null) {
                BleedingConfig dashBleeding = new BleedingConfig(bleedLevel, bleedLevel, 2.0f, 20, 200);
                cap.getBleedingEffect().apply(target, dashBleeding);
            }
        }
    }

    @Override
    public void onLivingDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (!event.getEntityLiving().world.isRemote && event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() == this && !event.getSource().isProjectile()) {
                com.x4yi.lethalweaponry.config.ScytheConfig.ScytheMaterialEntry entry = com.x4yi.lethalweaponry.config.ScytheConfig.getMaterial(this.getMaterialName());
                if (entry != null && com.x4yi.lethalweaponry.config.ServerConfig.scytheEnableEssence) {
                    com.x4yi.lethalweaponry.entity.EntityEssenceOrb orb = new com.x4yi.lethalweaponry.entity.EntityEssenceOrb(
                            player.world,
                            event.getEntityLiving().posX,
                            event.getEntityLiving().posY + event.getEntityLiving().height / 2.0,
                            event.getEntityLiving().posZ,
                            entry.scythe.essencePerHit * 3
                    );
                    player.world.spawnEntity(orb);
                }
            }
        }
    }

    @Override
    public void onLivingKnockBack(net.minecraftforge.event.entity.living.LivingKnockBackEvent event) {
        if (event.getAttacker() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getAttacker();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() == this) {
                com.x4yi.lethalweaponry.config.ScytheConfig.ScytheMaterialEntry entry = com.x4yi.lethalweaponry.config.ScytheConfig.getMaterial(this.getMaterialName());
                float mult = entry != null ? entry.scythe.knockbackMultiplier : 0.0f;
                mult *= com.x4yi.lethalweaponry.config.ServerConfig.scytheKnockbackMultiplier;
                if (mult <= 0.001f) {
                    event.setCanceled(true);
                } else {
                    event.setStrength(event.getStrength() * mult);
                }
            }
        }
    }

    @Override
    public void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() == this) {
                float expectedSweep = 1.0F + net.minecraft.enchantment.EnchantmentHelper.getSweepingDamageRatio(player) * (float)player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                if (Math.abs(event.getAmount() - expectedSweep) < 0.1F) {
                    event.setCanceled(true);
                }
            }
        }
    }
}