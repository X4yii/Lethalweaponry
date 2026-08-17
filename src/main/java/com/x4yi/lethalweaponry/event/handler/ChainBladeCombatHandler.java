package com.x4yi.lethalweaponry.event.handler;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import com.x4yi.lethalweaponry.config.ChainBladeConfig;

public class ChainBladeCombatHandler {

    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            
            ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(player);
            if (bestStats != null) {
                // Base jump motion is ~0.42. The config gives a bonus "blocks" representation.
                // We map jumpHeightBonus to an appropriate motionY (approx sqrt(0.16 * totalBlocks))
                // Vanilla jump is 1.25 blocks = 0.42. If bonus is 2.0 -> 3.25 blocks -> ~0.72.
                // Since earlier hardcode was 0.93 (5.2 blocks), let's use the formula exactly.
                player.motionY = Math.sqrt(0.16 * (1.25 + bestStats.jumpHeightBonus));
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            EntityPlayer player = event.player;
            ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(player);
            
            // Clean up old attribute modifier just in case
            java.util.UUID oldModId = java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33CB5CF");
            net.minecraft.entity.ai.attributes.IAttributeInstance speedAttr = player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.MOVEMENT_SPEED);
            if (speedAttr != null && speedAttr.getModifier(oldModId) != null) {
                speedAttr.removeModifier(oldModId);
            }
            
            if (bestStats != null && player.world.isRemote) {
                float strafe = player.moveStrafing;
                if (strafe != 0.0F) {
                    float yaw = player.rotationYaw * ((float)Math.PI / 180F);
                    // Base boost modified by lateralSpeedBonus
                    float baseBoost = player.onGround ? 0.075F : 0.045F;
                    float boost = baseBoost * bestStats.lateralSpeedBonus;
                    
                    player.motionX += strafe * net.minecraft.util.math.MathHelper.cos(yaw) * boost;
                    player.motionZ += strafe * net.minecraft.util.math.MathHelper.sin(yaw) * boost;
                    
                    double speedSq = player.motionX * player.motionX + player.motionZ * player.motionZ;
                    if (speedSq > 0.25) {
                        double factor = Math.sqrt(0.25 / speedSq);
                        player.motionX *= factor;
                        player.motionZ *= factor;
                    }
                }
                
                if (player.motionY < 0 && !player.onGround && !player.isRiding()) {
                    // Expandimos la caja de detección para dar 1 bloque de distancia "regalada"
                    net.minecraft.util.math.AxisAlignedBB box = player.getEntityBoundingBox().offset(0, -0.4, 0).grow(1.0, 0.5, 1.0);
                    java.util.List<net.minecraft.entity.EntityLivingBase> entities = player.world.getEntitiesWithinAABB(net.minecraft.entity.EntityLivingBase.class, box);
                    for (net.minecraft.entity.EntityLivingBase e : entities) {
                        if (e != player && !e.isDead && e.height > 0) {
                            if (player.posY >= e.posY + e.height * 0.5) {
                                player.motionY = 0.65;
                                player.fallDistance = 0.0F;
                                player.onGround = true;
                                player.velocityChanged = true;
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            
            ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(player);
                                    
            if (bestStats != null && !player.onGround && !event.getSource().isProjectile()) {
                net.minecraft.entity.Entity attacker = event.getSource().getTrueSource();
                if (attacker instanceof EntityLivingBase) {
                    EntityLivingBase livingAttacker = (EntityLivingBase) attacker;
                    if (livingAttacker.posY + livingAttacker.height < player.posY - 0.3125) {
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            boolean hasDualBlades = !player.getHeldItemMainhand().isEmpty() && player.getHeldItemMainhand().getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem &&
                                    !player.getHeldItemOffhand().isEmpty() && player.getHeldItemOffhand().getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem;
            if (hasDualBlades) {
                event.setCanceled(true);
            }
        }
    }
}
