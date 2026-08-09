package com.x4yi.lethalweaponry.effects;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.PotionEffect;

/**
 * Handles the Fatality finisher logic for BloodPactEffect.
 * Extracted to satisfy SRP — BloodPactEffect delegates here.
 */
public class BloodPactFatalityHandler {

    public static void execute(BloodPactEffect effect, EntityLivingBase target) {
        EntityPlayer player = effect.getPlayer();
        if (!effect.isActive() || player == null || target == null || target.isDead) return;

        float multiplier;
        boolean success = effect.getMadness() >= 60;

        if (success) {
            multiplier = 1.5f;
            // Read configurable multiplier if available
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                com.x4yi.lethalweaponry.item.katana.KatanaItem katana =
                        (com.x4yi.lethalweaponry.item.katana.KatanaItem) stack.getItem();
                com.x4yi.lethalweaponry.config.KatanaConfig.KatanaMaterialEntry entry =
                        com.x4yi.lethalweaponry.config.KatanaConfig.getMaterial(katana.getMaterialName());
                if (entry != null) {
                    multiplier = entry.bloodPact.fatalityMultiplier;
                }
            }
        } else {
            multiplier = 0.5f; // penalty: no bonus, player gets stunned
        }

        float damage = effect.getAccumulatedDamage() * multiplier;
        if (!target.isNonBoss()) {
            damage *= 0.75f;
        }
        effect.setAccumulatedDamage(0.0f);

        if (success) {
            effect.setMadness(0);
            if (damage > 0) {
                player.heal(damage * 0.5f);
            }
            target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaDamageSource(player, target), damage);
            if (!player.world.isRemote) {
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllTracking(
                        new com.x4yi.lethalweaponry.network.PacketFatalityVisual(target.getEntityId()), target);
                if (player instanceof EntityPlayerMP) {
                    com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(
                            new com.x4yi.lethalweaponry.network.PacketFatalityVisual(target.getEntityId()),
                            (EntityPlayerMP) player);
                }
            }
            if (!target.isDead && target.getHealth() > 0) {
                target.addPotionEffect(new PotionEffect(
                        com.x4yi.lethalweaponry.init.ModPotions.TORN, effect.getRemainingTicks(), 0, false, true));
                target.addPotionEffect(new PotionEffect(
                        com.x4yi.lethalweaponry.init.ModPotions.STUN, 20, 0, false, true));
            }
            effect.syncToTrackingAndSelf();
        } else {
            target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaDamageSource(player, target), damage);
            player.addPotionEffect(new PotionEffect(
                    com.x4yi.lethalweaponry.init.ModPotions.STUN, 20, 0, false, true));
            effect.deactivate();
        }
    }
}
