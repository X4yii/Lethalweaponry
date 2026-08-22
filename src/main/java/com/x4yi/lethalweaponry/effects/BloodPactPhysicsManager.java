package com.x4yi.lethalweaponry.effects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import java.util.List;
public class BloodPactPhysicsManager {
    public static void applyRepulsionField(EntityPlayer player, List<Integer> targetEntityIds, float fieldRadius, float repulsionForce) {
        if (player == null || player.world == null || player.world.isRemote) return;
        double radius = (double) fieldRadius;
        AxisAlignedBB aabb = player.getEntityBoundingBox().grow(radius);
        if (player.world instanceof net.minecraft.world.WorldServer) {
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllTracking(new com.x4yi.lethalweaponry.network.PacketDebugAABB(aabb, 0xFF00FF00, 2), player);
            if (player instanceof net.minecraft.entity.player.EntityPlayerMP) {
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(new com.x4yi.lethalweaponry.network.PacketDebugAABB(aabb, 0xFF00FF00, 2), (net.minecraft.entity.player.EntityPlayerMP)player);
            }
        }
        List<net.minecraft.entity.Entity> nearby = player.world.getEntitiesWithinAABB(net.minecraft.entity.Entity.class, aabb);
        for (net.minecraft.entity.Entity mob : nearby) {
            if (mob == null || mob == player || mob.isDead) continue;
            if (targetEntityIds.contains(mob.getEntityId())) continue;
            boolean isLiving = mob instanceof EntityLivingBase;
            boolean isProjectile = mob instanceof net.minecraft.entity.IProjectile || mob instanceof net.minecraft.entity.projectile.EntityFireball;
            if (!isLiving && !isProjectile) continue;
            double dx = mob.posX - player.posX;
            double dz = mob.posZ - player.posZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 0.01D && dist < radius) {
                double force = ((radius - dist) / radius) * repulsionForce;
                if (isProjectile) {
                    force *= 2.0;
                }
                double pushX = (dx / dist) * force;
                double pushZ = (dz / dist) * force;
                mob.motionX += pushX;
                if (mob.onGround) {
                    mob.motionY = Math.max(mob.motionY, 0.08D);
                }
                mob.motionZ += pushZ;
                mob.velocityChanged = true;
            }
        }
    }
    public static void applyLeash(EntityPlayer player, List<EntityLivingBase> targetEntities, float maxDistance, float leashForce) {
        if (player == null || player.world == null || player.world.isRemote) return;
        AxisAlignedBB leashAabb = player.getEntityBoundingBox().grow(maxDistance);
        if (player.world instanceof net.minecraft.world.WorldServer) {
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllTracking(new com.x4yi.lethalweaponry.network.PacketDebugAABB(leashAabb, 0xFFFF0000, 2), player);
            if (player instanceof net.minecraft.entity.player.EntityPlayerMP) {
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(new com.x4yi.lethalweaponry.network.PacketDebugAABB(leashAabb, 0xFFFF0000, 2), (net.minecraft.entity.player.EntityPlayerMP)player);
            }
        }
        for (EntityLivingBase target : targetEntities) {
            if (target == null || target.isDead) continue;
            double dx = player.posX - target.posX;
            double dy = player.posY - target.posY;
            double dz = player.posZ - target.posZ;
            double distSq = dx * dx + dz * dz;
            if (distSq > (maxDistance * maxDistance * 0.81)) {
                double dist = Math.sqrt(distSq);
                double forceMultiplier = (dist - (maxDistance * 0.9)) / (maxDistance * 0.1);
                forceMultiplier = Math.min(1.0, Math.max(0.0, forceMultiplier));
                double force = leashForce * forceMultiplier * 0.2;
                double pullX = (dx / dist) * force;
                double pullZ = (dz / dist) * force;
                target.motionX += pullX;
                target.motionZ += pullZ;
                target.velocityChanged = true;
            }
        }
    }
}