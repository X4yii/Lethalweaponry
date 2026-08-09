package com.x4yi.lethalweaponry.effects;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

/**
 * Handles the Blood Burst (periodic damage detonation) logic for BloodPactEffect.
 * Extracted to satisfy SRP — BloodPactEffect delegates here.
 */
public class BloodPactBurstHandler {

    public static void execute(BloodPactEffect effect) {
        EntityPlayer player = effect.getPlayer();
        if (player == null) return;

        if (effect.getTargetEntities().isEmpty()) {
            if (effect.getStoredBurstDamage() > 0.1F) {
                player.heal(effect.getStoredBurstDamage());
            }
            effect.setStoredBurstDamage(0.0F);
            effect.deactivate();
            return;
        }

        float burstDamage = effect.getStoredBurstDamage() / 3.0F;
        float totalDealt = 0.0F;

        if (burstDamage > 0.1F) {
            for (EntityLivingBase target : effect.getTargetEntities()) {
                if (target != null && !target.isDead) {
                    float damageToDeal = burstDamage;
                    if (!target.isNonBoss()) {
                        damageToDeal *= 0.75f;
                    }
                    target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaDamageSource(player, target), damageToDeal);
                    totalDealt += damageToDeal;
                    target.world.playSound(null, target.posX, target.posY, target.posZ,
                            net.minecraft.init.SoundEvents.ENTITY_GENERIC_EXPLODE,
                            net.minecraft.util.SoundCategory.PLAYERS, 1.0F, 1.2F);
                    if (!player.world.isRemote) {
                        com.x4yi.lethalweaponry.network.PacketBleedingParticle particlePacket =
                                new com.x4yi.lethalweaponry.network.PacketBleedingParticle(target.getEntityId(), 30);
                        com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllTracking(particlePacket, target);
                    }
                }
            }
            if (totalDealt > 0) {
                player.heal(totalDealt / 3.0F);
            }
        }

        effect.setStoredBurstDamage(0.0F);
        effect.syncToTrackingAndSelf();
    }
}
