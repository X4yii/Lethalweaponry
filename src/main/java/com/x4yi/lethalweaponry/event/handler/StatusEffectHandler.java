package com.x4yi.lethalweaponry.event.handler;
import com.x4yi.lethalweaponry.capability.IBleedingCapability;
import com.x4yi.lethalweaponry.capability.IBloodPactCapability;
import com.x4yi.lethalweaponry.network.ModNetworkHandler;
import com.x4yi.lethalweaponry.network.PacketBleedingSync;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
public class StatusEffectHandler {
    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity == null || entity.isDead) return;
        boolean hasStun = entity.isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.STUN) ||
                          entity.isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.TORN);
        boolean isBleeding = entity.hasCapability(IBleedingCapability.CAPABILITY, null) && 
                             entity.getCapability(IBleedingCapability.CAPABILITY, null).getBleedingEffect() != null &&
                             entity.getCapability(IBleedingCapability.CAPABILITY, null).getBleedingEffect().isActive();
        boolean isBloodPact = false;
        if (entity instanceof EntityPlayer && IBloodPactCapability.CAPABILITY != null) {
            IBloodPactCapability pactCap = entity.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (pactCap != null && pactCap.getBloodPactEffect() != null) {
                isBloodPact = pactCap.getBloodPactEffect().isActive() || pactCap.getBloodPactEffect().getCooldownTicks() > 0;
            }
        }
        if (!hasStun && !isBleeding && !isBloodPact) return;
        if (hasStun) {
            if (!entity.world.isRemote) {
                net.minecraft.nbt.NBTTagCompound data = entity.getEntityData();
                if (!data.hasKey("StunnedRotationYaw")) {
                    data.setFloat("StunnedRotationYaw", entity.rotationYaw);
                    data.setFloat("StunnedRotationPitch", entity.rotationPitch);
                    data.setFloat("StunnedRotationYawHead", entity.rotationYawHead);
                    data.setFloat("StunnedRenderYawOffset", entity.renderYawOffset);
                }
                float yaw = data.getFloat("StunnedRotationYaw");
                float pitch = data.getFloat("StunnedRotationPitch");
                float yawHead = data.getFloat("StunnedRotationYawHead");
                float renderOffset = data.getFloat("StunnedRenderYawOffset");
                entity.rotationYaw = yaw;
                entity.prevRotationYaw = yaw;
                entity.rotationPitch = pitch;
                entity.prevRotationPitch = pitch;
                entity.rotationYawHead = yawHead;
                entity.prevRotationYawHead = yawHead;
                entity.renderYawOffset = renderOffset;
                entity.prevRenderYawOffset = renderOffset;
                entity.motionX = 0;
                entity.motionZ = 0;
                if (entity.motionY > 0.0) {
                    entity.motionY = 0.0;
                }
                if (!(entity instanceof EntityPlayer)) {
                    if (entity instanceof net.minecraft.entity.EntityLiving) {
                        net.minecraft.entity.EntityLiving living = (net.minecraft.entity.EntityLiving) entity;
                        living.getNavigator().clearPath();
                        if (living.getAttackTarget() != null) {
                            living.setAttackTarget(null);
                        }
                    }
                    entity.moveForward = 0.0F;
                    entity.moveVertical = 0.0F;
                    entity.moveStrafing = 0.0F;
                    entity.limbSwing = 0;
                    entity.limbSwingAmount = 0;
                    entity.prevLimbSwingAmount = 0;
                }
            }
        } else {
            if (!entity.world.isRemote) {
                net.minecraft.nbt.NBTTagCompound data = entity.getEntityData();
                if (data.hasKey("StunnedRotationYaw")) {
                    data.removeTag("StunnedRotationYaw");
                    data.removeTag("StunnedRotationPitch");
                    data.removeTag("StunnedRotationYawHead");
                    data.removeTag("StunnedRenderYawOffset");
                }
            }
        }
        if (!entity.world.isRemote && IBleedingCapability.CAPABILITY != null) {
            IBleedingCapability bleedingCap = entity.getCapability(IBleedingCapability.CAPABILITY, null);
            if (bleedingCap != null && bleedingCap.getBleedingEffect() != null && bleedingCap.getBleedingEffect().isActive()) {
                bleedingCap.getBleedingEffect().tick(entity);
            }
        }
        if (IBloodPactCapability.CAPABILITY != null) {
            IBloodPactCapability pactCap = entity.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (pactCap != null && pactCap.getBloodPactEffect() != null) {
                if (pactCap.getBloodPactEffect().isActive() || pactCap.getBloodPactEffect().getCooldownTicks() > 0) {
                    if (entity instanceof EntityPlayer) {
                        pactCap.getBloodPactEffect().tick((EntityPlayer) entity);
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (target == null || target.isDead) return;
        if (com.x4yi.lethalweaponry.init.ModPotions.TORN != null && target.isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.TORN)) {
            event.setAmount(event.getAmount() * 1.10f);
        }
        if (IBleedingCapability.CAPABILITY != null) {
            IBleedingCapability cap = target.getCapability(IBleedingCapability.CAPABILITY, null);
            if (cap != null && cap.getBleedingEffect() != null && cap.getBleedingEffect().isActive()) {
                if (event.getSource().getTrueSource() instanceof EntityPlayerMP) {
                    EntityPlayerMP player = (EntityPlayerMP) event.getSource().getTrueSource();
                    ModNetworkHandler.INSTANCE.sendTo(
                            new PacketBleedingSync(target.getEntityId(), cap.getBleedingEffect().getLevel()),
                            player
                    );
                }
            }
        }
        if (IBloodPactCapability.CAPABILITY != null) {
            net.minecraft.entity.Entity attacker = event.getSource().getTrueSource();
            if (attacker instanceof EntityPlayer) {
                EntityPlayer playerAttacking = (EntityPlayer) attacker;
                IBloodPactCapability playerCap = playerAttacking.getCapability(IBloodPactCapability.CAPABILITY, null);
                if (playerCap != null && playerCap.getBloodPactEffect() != null && playerCap.getBloodPactEffect().isActive()) {
                    if (playerCap.getBloodPactEffect().getTargetEntityIds().contains(target.getEntityId())) {
                        int currMadness = playerCap.getBloodPactEffect().getMadness();
                        playerCap.getBloodPactEffect().setMadness(Math.min(100, currMadness + 10));
                        playerCap.getBloodPactEffect().addAccumulatedDamage(event.getAmount());
                        int currentTimer = playerCap.getBloodPactEffect().getBurstTimer();
                        playerCap.getBloodPactEffect().setBurstTimer(Math.max(0, currentTimer - 10));
                        playerCap.getBloodPactEffect().addDurationBonus();
                    }
                }
            }
            if (target instanceof EntityPlayer) {
                EntityPlayer playerHurt = (EntityPlayer) target;
                IBloodPactCapability playerCap = playerHurt.getCapability(IBloodPactCapability.CAPABILITY, null);
                if (playerCap != null && playerCap.getBloodPactEffect() != null && playerCap.getBloodPactEffect().isActive()) {
                    if (attacker instanceof EntityLivingBase && playerCap.getBloodPactEffect().getTargetEntityIds().contains(attacker.getEntityId())) {
                        int penaltyTicks = (int) (playerCap.getBloodPactEffect().getHitBonusTicks() * 2.5f);
                        playerCap.getBloodPactEffect().subtractDurationPenalty(penaltyTicks);
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        EntityPlayer player = event.player;
        if (player == null) return;
        if (IBloodPactCapability.CAPABILITY != null) {
            IBloodPactCapability cap = player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect() != null && cap.getBloodPactEffect().isActive()) {
                cap.getBloodPactEffect().deactivate();
            }
        }
    }
    @SubscribeEvent
    public void onPlayerClone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        EntityPlayer oldPlayer = event.getOriginal();
        if (oldPlayer == null) return;
        if (IBloodPactCapability.CAPABILITY != null) {
            IBloodPactCapability cap = oldPlayer.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect() != null && cap.getBloodPactEffect().isActive()) {
                cap.getBloodPactEffect().deactivate();
            }
        }
    }
}