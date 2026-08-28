package com.x4yi.lethalweaponry.event.handler;
import bettercombat.mod.event.RLCombatModifyDamageEvent;
import com.x4yi.lethalweaponry.item.katana.KatanaItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public class BetterCombatEventHandler {
    @SubscribeEvent
    public void onRLCombatModifyDamagePre(RLCombatModifyDamageEvent.Pre event) {
        ItemStack stack = event.getStack();
        if (stack != null && !stack.isEmpty()) {
            if (stack.getItem() instanceof KatanaItem) {
                float baseDmg = ((KatanaItem) stack.getItem()).getAttackDamage();
                event.setDamageModifier(event.getDamageModifier() + baseDmg);
            } else if (stack.getItem() instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) {
                if (event.getTarget() instanceof net.minecraft.entity.player.EntityPlayer) {
                    net.minecraft.entity.player.EntityPlayer target = (net.minecraft.entity.player.EntityPlayer) event.getTarget();
                    net.minecraft.entity.player.EntityPlayer attacker = event.getEntityPlayer();
                    if (target.isActiveItemStackBlocking() && !target.getActiveItemStack().isEmpty() && target.getActiveItemStack().getItem() instanceof net.minecraft.item.ItemShield) {
                        float efficiency = 0.25f + (float)net.minecraft.enchantment.EnchantmentHelper.getEfficiencyModifier(attacker) * 0.05f;
                        if (attacker.isSprinting()) {
                            efficiency += 0.75f;
                        }
                        if (attacker.getRNG().nextFloat() < efficiency) {
                            target.getCooldownTracker().setCooldown(target.getActiveItemStack().getItem(), 100);
                            attacker.world.setEntityState(target, (byte)30);
                        }
                    }
                }
            } else if (stack.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) {
                event.setCanceled(true);
            }
        }
    }
    @SubscribeEvent
    public void onRLCombatSweep(bettercombat.mod.event.RLCombatSweepEvent event) {
        net.minecraft.entity.player.EntityPlayer player = event.getEntityPlayer();
        if (player != null) {
            ItemStack stack = player.getHeldItem(event.getOffhand() ? net.minecraft.util.EnumHand.OFF_HAND : net.minecraft.util.EnumHand.MAIN_HAND);
            if (stack != null && !stack.isEmpty()) {
                net.minecraft.item.Item item = stack.getItem();
                if (item instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem ||
                    item instanceof KatanaItem ||
                    item instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem ||
                    item instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) {
                    event.setCanceled(true);
                }
            }
        }
    }
    @SubscribeEvent
    public void onRLCombatCriticalHit(bettercombat.mod.event.RLCombatCriticalHitEvent event) {
        net.minecraft.entity.player.EntityPlayer player = event.getEntityPlayer();
        if (player != null) {
            ItemStack stack = player.getHeldItem(event.getOffhand() ? net.minecraft.util.EnumHand.OFF_HAND : net.minecraft.util.EnumHand.MAIN_HAND);
            if (stack != null && !stack.isEmpty()) {
                net.minecraft.item.Item item = stack.getItem();
                if (item instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) {
                    event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.DENY);
                } else if (item instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) {
                    boolean isFalling = player.fallDistance > 0.0F && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(net.minecraft.init.MobEffects.BLINDNESS) && !player.isRiding();
                    if (isFalling) {
                        event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW);
                        if (event.getDamageModifier() <= 1.0f) event.setDamageModifier(1.5f);
                    } else {
                        event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.DENY);
                    }
                }
            }
        }
    }
}