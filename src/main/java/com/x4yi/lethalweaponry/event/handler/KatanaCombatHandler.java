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
        if (com.x4yi.lethalweaponry.config.ServerConfig.katanaIgnoresAdaptation && event.getSource().getTrueSource() instanceof EntityPlayer && com.x4yi.lethalweaponry.util.SRPDamageHelper.isParasite(target)) {
            if (target.getEntityData().getBoolean("katana_srp_bypass")) {
                return;
            }
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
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
        }
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack mainStack = player.getHeldItemMainhand();
            net.minecraft.item.ItemStack offStack = player.getHeldItemOffhand();
            net.minecraft.item.ItemStack stack = net.minecraft.item.ItemStack.EMPTY;
            if (!mainStack.isEmpty() && mainStack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                stack = mainStack;
            } else if (!offStack.isEmpty() && offStack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                stack = offStack;
            }
            if (!stack.isEmpty()) {
                float baseDmg = ((com.x4yi.lethalweaponry.item.katana.KatanaItem) stack.getItem()).getAttackDamage();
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
    @SubscribeEvent
    public void onCriticalHit(CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        net.minecraft.entity.Entity target = event.getTarget();
        if (player == null || target == null || !(target instanceof EntityLivingBase)) return;
        net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty()) return;
        net.minecraft.item.Item item = stack.getItem();
        boolean isCrit = (event.isVanillaCritical() && event.getResult() != net.minecraftforge.fml.common.eventhandler.Event.Result.DENY) || event.getResult() == net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW;
        boolean isFullyCharged = player.getCooledAttackStrength(0.5F) > 0.9F;
        boolean isSprint = player.isSprinting() && isFullyCharged;
        if (isCrit) {
            if (item instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                ((com.x4yi.lethalweaponry.item.katana.KatanaItem) item).onCriticalHit((EntityLivingBase) target, player, stack);
            }
        }
        if (isCrit && item instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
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