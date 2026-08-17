package com.x4yi.lethalweaponry.event.handler;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class KatanaCombatHandler {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (target == null || target.isDead) return;
        
        // SRP Compatibility: Bypass adaptation for basic attacks and sweeps
        if (com.x4yi.lethalweaponry.config.ServerConfig.katanaIgnoresAdaptation && event.getSource().getTrueSource() instanceof EntityPlayer && com.x4yi.lethalweaponry.util.SRPDamageHelper.isParasite(target)) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                if (!com.x4yi.lethalweaponry.util.SRPDamageHelper.isSRPDamage(event.getSource())) {
                    event.setCanceled(true);
                    target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaDamageSource(player, target), event.getAmount());
                    return;
                }
            }
        }
        
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                float baseDmg = ((com.x4yi.lethalweaponry.item.katana.KatanaItem) stack.getItem()).getAttackDamage();
                float expectedSweep = 1.0F + net.minecraft.enchantment.EnchantmentHelper.getSweepingDamageRatio(player) * (float)player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                if (Math.abs(event.getAmount() - expectedSweep) < 0.1F) {
                    event.setAmount(baseDmg * 2.0F);
                    if (com.x4yi.lethalweaponry.config.ServerConfig.katanaEnableBleeding) {
                        ((com.x4yi.lethalweaponry.item.katana.KatanaItem) stack.getItem()).applyBleeding(target, com.x4yi.lethalweaponry.config.ServerConfig.katanaBleedingDurationMultiplier, com.x4yi.lethalweaponry.config.ServerConfig.katanaBleedingDamageMultiplier);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onCriticalHit(CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        net.minecraft.entity.Entity target = event.getTarget();
        if (player == null || target == null || !(target instanceof EntityLivingBase)) return;
        net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty()) return;
        net.minecraft.item.Item item = stack.getItem();
        
        boolean isCrit = event.isVanillaCritical() || event.getResult() == net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW;
        boolean isFullyCharged = player.getCooledAttackStrength(0.5F) > 0.9F;
        boolean isSprint = player.isSprinting() && isFullyCharged;

        if (isCrit) {
            if (item instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) {
                ((com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) item).onCriticalHit((EntityLivingBase) target, player, stack);
            } else if (item instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                ((com.x4yi.lethalweaponry.item.katana.KatanaItem) item).onCriticalHit((EntityLivingBase) target, player, stack);
            }
        }
        
        if ((isCrit || isSprint) && item instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
            if (!target.world.isRemote) {
                target.addVelocity(-net.minecraft.util.math.MathHelper.sin(player.rotationYaw * (float)Math.PI / 180.0F) * 0.8F, 
                                   0.1D, 
                                   net.minecraft.util.math.MathHelper.cos(player.rotationYaw * (float)Math.PI / 180.0F) * 0.8F);
                target.velocityChanged = true;
            }
        }
    }
}
