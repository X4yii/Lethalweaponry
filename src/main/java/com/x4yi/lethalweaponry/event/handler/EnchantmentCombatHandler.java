package com.x4yi.lethalweaponry.event.handler;
import com.x4yi.lethalweaponry.init.ModEnchantments;
import com.x4yi.lethalweaponry.util.SRPDamageHelper;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.x4yi.lethalweaponry.entity.EntityHealingOrb;
import com.x4yi.lethalweaponry.config.EnchantmentConfig;
import java.lang.reflect.Method;
public class EnchantmentCombatHandler {
    private static Class<?> srpMalleableClass = null;
    private static Method removeAllResistanceMethod = null;
    private static Method cutResistancesMethod = null;
    private static boolean reflectionAttempted = false;
    private static String srpVersion = "unknown";
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            ItemStack weapon = player.getHeldItemMainhand();
            if (event.getSource().getImmediateSource() instanceof com.x4yi.lethalweaponry.entity.EntityChainBlade) {
                com.x4yi.lethalweaponry.entity.EntityChainBlade cb = (com.x4yi.lethalweaponry.entity.EntityChainBlade) event.getSource().getImmediateSource();
                weapon = cb.isOffhand() ? player.getHeldItemOffhand() : player.getHeldItemMainhand();
            }
            if (!weapon.isEmpty() && ModEnchantments.DEVOLUTION != null) {
                int level = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.DEVOLUTION, weapon);
                if (level > 0) {
                    if (Math.random() <= com.x4yi.lethalweaponry.config.EnchantmentConfig.devolutionChance) {
                        EntityLivingBase target = event.getEntityLiving();
                        if (SRPDamageHelper.isParasite(target)) {
                            int amount = com.x4yi.lethalweaponry.config.EnchantmentConfig.getDevolutionPointsForLevel(level);
                            reduceAdaptation(target, amount);
                            if (!target.world.isRemote) {
                                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllAround(
                                    new com.x4yi.lethalweaponry.network.PacketDevolutionVisual(target.getEntityId()),
                                    new net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint(
                                        target.dimension, target.posX, target.posY, target.posZ, 32.0D
                                    )
                                );
                            }
                        }
                    }
                }
            }
            if (!weapon.isEmpty() && ModEnchantments.SEVERANCE != null && !event.getSource().isProjectile()) {
                int level = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.SEVERANCE, weapon);
                if (level > 0 && com.x4yi.lethalweaponry.init.ModPotions.SEVERED != null) {
                    EntityLivingBase target = event.getEntityLiving();
                    int sevDur = (int)(com.x4yi.lethalweaponry.config.EnchantmentConfig.getSeveranceDurationForLevel(level) * 20);
                    target.addPotionEffect(new net.minecraft.potion.PotionEffect(com.x4yi.lethalweaponry.init.ModPotions.SEVERED, sevDur, level - 1));
                }
            }
        }
    }
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!event.getEntityLiving().world.isRemote && event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            ItemStack weapon = player.getHeldItemMainhand();
            if (event.getSource().getImmediateSource() instanceof com.x4yi.lethalweaponry.entity.EntityChainBlade) {
                com.x4yi.lethalweaponry.entity.EntityChainBlade cb = (com.x4yi.lethalweaponry.entity.EntityChainBlade) event.getSource().getImmediateSource();
                weapon = cb.isOffhand() ? player.getHeldItemOffhand() : player.getHeldItemMainhand();
            }
            if (!weapon.isEmpty() && ModEnchantments.SOUL_HARVEST != null) {
                int level = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.SOUL_HARVEST, weapon);
                if (level > 0) {
                    float chance = EnchantmentConfig.getSoulHarvestChanceForLevel(level);
                    if (chance <= 0.0f) chance = 0.15f * level;
                    if (Math.random() <= chance) {
                        EntityLivingBase target = event.getEntityLiving();
                        float minHeal = EnchantmentConfig.soulHarvestMinHeal;
                        float maxHeal = EnchantmentConfig.soulHarvestMaxHeal;
                        if (maxHeal <= minHeal) maxHeal = minHeal + 0.1f;
                        float healPercent = minHeal + (float) Math.random() * (maxHeal - minHeal);
                        float healAmount = target.getMaxHealth() * healPercent;
                        if (healAmount < 1.0f) healAmount = 1.0f;
                        EntityHealingOrb orb = new EntityHealingOrb(target.world, target.posX, target.posY + target.height / 2.0F, target.posZ, healAmount);
                        target.world.spawnEntity(orb);
                    }
                }
            }
        }
    }
    private void reduceAdaptation(EntityLivingBase target, int amount) {
        if (!reflectionAttempted) {
            try {
                srpMalleableClass = Class.forName("com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable");
                if (net.minecraftforge.fml.common.Loader.isModLoaded("srparasites")) {
                    net.minecraftforge.fml.common.ModContainer srpContainer = net.minecraftforge.fml.common.Loader.instance().getIndexedModList().get("srparasites");
                    if (srpContainer != null) {
                        srpVersion = srpContainer.getVersion();
                    }
                }
                String cleanVersion = srpVersion.replace("1.12.2v", "").replace("1.12.2-", "");
                if (cleanVersion.startsWith("1.9.") || cleanVersion.startsWith("1.8.") || cleanVersion.startsWith("1.7.")) {
                    removeAllResistanceMethod = srpMalleableClass.getMethod("removeAllResistance", int.class);
                } else {
                    removeAllResistanceMethod = srpMalleableClass.getMethod("removeAllResistance", int.class);
                }
            } catch (Exception e) {
                System.out.println("[LethalWeaponry] Failed to find SRP EntityPMalleable or method for version: " + srpVersion);
            }
            reflectionAttempted = true;
        }
        if (srpMalleableClass != null && removeAllResistanceMethod != null) {
            if (srpMalleableClass.isInstance(target)) {
                try {
                    removeAllResistanceMethod.invoke(target, amount);
                } catch (Exception e) {
                }
            }
        }
    }
}