package com.x4yi.lethalweaponry.event.handler;
import com.x4yi.lethalweaponry.item.warhammer.WarHammerItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.enchantment.EnchantmentHelper;
public class WarHammerCombatHandler {
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer && event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();
            EntityPlayer target = (EntityPlayer) event.getEntityLiving();
            ItemStack heldItem = attacker.getHeldItemMainhand();
            if (!heldItem.isEmpty() && heldItem.getItem() instanceof WarHammerItem) {
                if (target.isActiveItemStackBlocking() && !target.getActiveItemStack().isEmpty() && target.getActiveItemStack().getItem() instanceof ItemShield) {
                    float efficiency = 0.25f + (float)EnchantmentHelper.getEfficiencyModifier(attacker) * 0.05f;
                    if (attacker.isSprinting()) {
                        efficiency += 0.75f;
                    }
                    if (attacker.getRNG().nextFloat() < efficiency) {
                        target.getCooldownTracker().setCooldown(target.getActiveItemStack().getItem(), 100);
                        attacker.world.setEntityState(target, (byte)30);
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof WarHammerItem) {
                float expectedSweep = 1.0F + EnchantmentHelper.getSweepingDamageRatio(player) * (float)player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                if (Math.abs(event.getAmount() - expectedSweep) < 0.1F) {
                    event.setCanceled(true);
                }
            }
        }
    }
    @SubscribeEvent(priority = net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
    public void onCriticalHit(net.minecraftforge.event.entity.player.CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        net.minecraft.entity.Entity target = event.getTarget();
        if (player == null || target == null || !(target instanceof net.minecraft.entity.EntityLivingBase)) return;
        ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty()) return;
        if (stack.getItem() instanceof WarHammerItem) {
            boolean isFalling = player.fallDistance > 0.0F && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(net.minecraft.init.MobEffects.BLINDNESS) && !player.isRiding();
            if (isFalling) {
                event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW);
                if (event.getDamageModifier() <= 1.0f) event.setDamageModifier(1.5f);
            } else {
                event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.DENY);
            }
            boolean isCrit = (event.isVanillaCritical() && event.getResult() != net.minecraftforge.fml.common.eventhandler.Event.Result.DENY) || event.getResult() == net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW;
            if (isCrit) {
                ((WarHammerItem) stack.getItem()).onCriticalHit((net.minecraft.entity.EntityLivingBase) target, player, stack);
            }
        }
    }
}