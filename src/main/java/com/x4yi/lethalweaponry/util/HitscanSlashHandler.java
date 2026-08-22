package com.x4yi.lethalweaponry.util;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import com.x4yi.lethalweaponry.network.ModNetworkHandler;
import com.x4yi.lethalweaponry.network.PacketDebugAABB;
import java.util.List;
public class HitscanSlashHandler {
    public static List<EntityLivingBase> executeSlash(EntityPlayer player, double range, double width, double height, float damage, float knockback, int targetedEntityId) {
        Vec3d lookVec = player.getLookVec();
        double forwardOffset = range / 2.0;
        double cx = player.posX + lookVec.x * forwardOffset;
        double cy = player.posY + (player.height * 0.5);
        double cz = player.posZ + lookVec.z * forwardOffset;
        double absX = Math.abs(lookVec.x);
        double absZ = Math.abs(lookVec.z);
        double sizeX = (absX * range + absZ * width) / 2.0;
        double sizeZ = (absZ * range + absX * width) / 2.0;
        AxisAlignedBB aabb = new AxisAlignedBB(
                cx - sizeX, cy - height / 2.0, cz - sizeZ,
                cx + sizeX, cy + height / 2.0, cz + sizeZ
        );
        if (player.world instanceof WorldServer) {
            ModNetworkHandler.INSTANCE.sendToAllTracking(new PacketDebugAABB(aabb, 0xFFFF0000, 20), player);
            if (player instanceof net.minecraft.entity.player.EntityPlayerMP) {
                ModNetworkHandler.INSTANCE.sendTo(new PacketDebugAABB(aabb, 0xFFFF0000, 20), (net.minecraft.entity.player.EntityPlayerMP)player);
            }
        }
        List<EntityLivingBase> hitEntities = new java.util.ArrayList<>();
        List<EntityLivingBase> list = player.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
        EntityLivingBase mainTarget = null;
        if (targetedEntityId != -1) {
            net.minecraft.entity.Entity e = player.world.getEntityByID(targetedEntityId);
            if (e instanceof EntityLivingBase) {
                mainTarget = (EntityLivingBase) e;
            }
        }
        for (EntityLivingBase entity : list) {
            if (entity != player && !entity.isDead) {
                if (mainTarget != null && entity.getEntityId() == mainTarget.getEntityId()) {
                    continue;
                }
                entity.knockBack(player, knockback, (double)net.minecraft.util.math.MathHelper.sin(player.rotationYaw * 0.017453292F), (double)(-net.minecraft.util.math.MathHelper.cos(player.rotationYaw * 0.017453292F)));
                entity.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(player), damage);
                hitEntities.add(entity);
            }
        }
        return hitEntities;
    }
}