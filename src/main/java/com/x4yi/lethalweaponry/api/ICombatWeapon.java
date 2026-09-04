package com.x4yi.lethalweaponry.api;

import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Interface for weapons that handle their own combat logic and events,
 * rather than relying on a centralized or hardcoded Event Handler.
 */
public interface ICombatWeapon {
    
    default void onLivingHurt(LivingHurtEvent event) {}
    
    default void onLivingAttack(LivingAttackEvent event) {}
    
    default void onCriticalHit(CriticalHitEvent event) {}
    
    default void onLivingDeath(LivingDeathEvent event) {}
    
    default void onLivingJump(LivingEvent.LivingJumpEvent event) {}
    
    default void onLivingFall(LivingFallEvent event) {}
    
    default void onPlayerTick(TickEvent.PlayerTickEvent event) {}
    
    default void onLivingKnockBack(net.minecraftforge.event.entity.living.LivingKnockBackEvent event) {}
    
    default boolean isDualWieldWeapon() {
        return false;
    }
    
}
