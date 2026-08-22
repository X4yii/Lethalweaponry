package com.x4yi.lethalweaponry.effects;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
public class BloodPactNetworkManager {
    public static void syncToTrackingAndSelf(BloodPactEffect effect, EntityPlayer player) {
        if (player != null && !player.world.isRemote) {
            int[] targetsArr = effect.getTargetEntityIdsArray();
            com.x4yi.lethalweaponry.network.PacketBloodPactVisual packetVisual =
                new com.x4yi.lethalweaponry.network.PacketBloodPactVisual(player.getEntityId(), targetsArr, effect.isActive());
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllTracking(packetVisual, player);
            if (player instanceof EntityPlayerMP) {
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(packetVisual, (EntityPlayerMP) player);
                com.x4yi.lethalweaponry.network.PacketBloodPactSync packetSync =
                    new com.x4yi.lethalweaponry.network.PacketBloodPactSync(
                        effect.isActive(), targetsArr, effect.getRemainingTicks(),
                        effect.getMadness(), effect.getBurstTimer(), effect.getAccumulatedDamage(),
                        effect.getBurstImpactTimer(),
                        effect.getMaxDurationTicks(),
                        effect.getCooldownTicks(),
                        effect.getMaxCooldownTicks()
                    );
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(packetSync, (EntityPlayerMP) player);
            }
        }
    }
    public static void sendDeactivation(EntityPlayer player) {
        if (player != null && !player.world.isRemote) {
            com.x4yi.lethalweaponry.network.PacketBloodPactVisual packet =
                new com.x4yi.lethalweaponry.network.PacketBloodPactVisual(player.getEntityId(), new int[0], false);
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllTracking(packet, player);
            if (player instanceof EntityPlayerMP) {
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) player);
                com.x4yi.lethalweaponry.network.PacketBloodPactSync packetSync =
                    new com.x4yi.lethalweaponry.network.PacketBloodPactSync(
                        false, new int[0], 0, 0, 200, 0.0f, 0, 1, 0, 0
                    );
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(packetSync, (EntityPlayerMP) player);
            }
        }
    }
}