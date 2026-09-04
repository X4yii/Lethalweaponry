package com.x4yi.lethalweaponry.event.handler;

import com.x4yi.lethalweaponry.api.ICombatWeapon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class GlobalCombatHandler {

    private void dispatchToWeapon(EntityPlayer player, java.util.function.Consumer<ICombatWeapon> action) {
        ItemStack main = player.getHeldItemMainhand();
        if (!main.isEmpty() && main.getItem() instanceof ICombatWeapon) {
            action.accept((ICombatWeapon) main.getItem());
        }
        ItemStack off = player.getHeldItemOffhand();
        if (!off.isEmpty() && off.getItem() instanceof ICombatWeapon) {
            ICombatWeapon offWeapon = (ICombatWeapon) off.getItem();
            if (offWeapon.isDualWieldWeapon()) {
                action.accept(offWeapon);
            }
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            dispatchToWeapon((EntityPlayer) event.getSource().getTrueSource(), w -> w.onLivingHurt(event));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            if (player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.getInvulnerabilityTicks() > 0) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
        
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            dispatchToWeapon((EntityPlayer) event.getSource().getTrueSource(), w -> w.onLivingAttack(event));
        }
        if (event.getEntityLiving() instanceof EntityPlayer) {
            dispatchToWeapon((EntityPlayer) event.getEntityLiving(), w -> w.onLivingAttack(event));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onCriticalHit(CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player != null) {
            dispatchToWeapon(player, w -> w.onCriticalHit(event));
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            dispatchToWeapon((EntityPlayer) event.getSource().getTrueSource(), w -> w.onLivingDeath(event));
        }
    }

    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            dispatchToWeapon((EntityPlayer) event.getEntityLiving(), w -> w.onLivingJump(event));
        }
    }

    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            dispatchToWeapon((EntityPlayer) event.getEntityLiving(), w -> w.onLivingFall(event));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            EntityPlayer player = event.player;
            if (player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.getInvulnerabilityTicks() > 0) {
                    cap.setInvulnerabilityTicks(cap.getInvulnerabilityTicks() - 1);
                }
            }
            dispatchToWeapon(player, w -> w.onPlayerTick(event));
        }
    }

    @SubscribeEvent
    public void onLivingKnockBack(net.minecraftforge.event.entity.living.LivingKnockBackEvent event) {
        if (event.getAttacker() instanceof EntityPlayer) {
            dispatchToWeapon((EntityPlayer) event.getAttacker(), w -> w.onLivingKnockBack(event));
        }
    }
}
