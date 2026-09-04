package com.x4yi.lethalweaponry.effects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.PotionEffect;
public class BloodPactFatalityHandler {
    public static void execute(BloodPactEffect effect, EntityLivingBase target) {
        EntityPlayer player = effect.getPlayer();
        if (!effect.isActive() || player == null || target == null || target.isDead) return;
        float multiplier;
        boolean success = effect.getMadness() >= 60;
        if (success) {
            multiplier = 1.5f;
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
            multiplier = 0.5f;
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
            target.hurtResistantTime = 0;
            target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaFatalityDamageSource(player, target), damage);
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
            }
            net.minecraft.util.math.Vec3d dashDir = target.getPositionVector().subtract(player.getPositionVector()).normalize();
            player.motionX = dashDir.x * 1.5;
            player.motionY = 0.2;
            player.motionZ = dashDir.z * 1.5;
            player.velocityChanged = true;
            if (player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                if (cap != null) cap.setInvulnerabilityTicks(40);
            }
            effect.syncToTrackingAndSelf();
        } else {
            target.hurtResistantTime = 0;
            target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaDamageSource(player, target), damage);
            effect.deactivate();
        }
    }
}