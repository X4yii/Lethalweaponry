package com.x4yi.lethalweaponry.event;
import com.x4yi.lethalweaponry.capability.IBleedingCapability;
import com.x4yi.lethalweaponry.capability.IBloodPactCapability;
import com.x4yi.lethalweaponry.config.KatanaConfig;
import com.x4yi.lethalweaponry.network.ModNetworkHandler;
import com.x4yi.lethalweaponry.network.PacketBleedingSync;
import com.x4yi.lethalweaponry.capability.ICombatStateCapability;
import com.x4yi.lethalweaponry.network.PacketBloodPactVisual;
import java.util.Set;
import java.util.Collections;
import java.util.WeakHashMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
public class HammerCombatHandler {
    public static final Set<EntityLivingBase> activeBleedingEntities = Collections.newSetFromMap(new WeakHashMap<>());
    public static final Set<EntityPlayer> activeBloodPactPlayers = Collections.newSetFromMap(new WeakHashMap<>());
    private static final java.util.Map<java.util.UUID, Boolean> lastAttackCharged = new java.util.concurrent.ConcurrentHashMap<>();

    public static boolean wasLastAttackCharged(java.util.UUID playerId) {
        return lastAttackCharged.getOrDefault(playerId, false);
    }

    @SubscribeEvent
    public void onAttackEntity(net.minecraftforge.event.entity.player.AttackEntityEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player != null && !player.world.isRemote) {
            boolean charged = player.getCooledAttackStrength(0.5F) >= 0.9F;
            lastAttackCharged.put(player.getUniqueID(), charged);
        }
    }
    @SubscribeEvent
    public void onLivingKnockBack(LivingKnockBackEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            if (player.hasCapability(ICombatStateCapability.CAPABILITY, null)) {
                ICombatStateCapability cap = player.getCapability(ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerImmunity()) {
                    event.setCanceled(true);
                }
            }
        }
    }
    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            if (player.hasCapability(ICombatStateCapability.CAPABILITY, null)) {
                ICombatStateCapability cap = player.getCapability(ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerJumpBuff()) {
                    net.minecraft.util.math.Vec3d look = player.getLookVec();
                    player.motionX = look.x * 1.5;
                    player.motionY = 2.0;
                    player.motionZ = look.z * 1.5;
                    player.isAirBorne = true;
                    cap.setSkybreakerJumpBuff(false);
                }
            }
        }
    }
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (event.player.hasCapability(ICombatStateCapability.CAPABILITY, null)) {
                ICombatStateCapability cap = event.player.getCapability(ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerJumpBuff()) {
                    int ticks = cap.getSkybreakerJumpTicks();
                    if (ticks > 10) {
                        cap.setSkybreakerJumpBuff(false);
                        cap.setSkybreakerJumpTicks(0);
                    } else {
                        cap.setSkybreakerJumpTicks(ticks + 1);
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity == null || entity.isDead) return;
        boolean hasStun = com.x4yi.lethalweaponry.init.ModPotions.STUN != null && entity.isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.STUN);
        boolean isBleeding = activeBleedingEntities.contains(entity);
        boolean isBloodPact = entity instanceof EntityPlayer && activeBloodPactPlayers.contains((EntityPlayer) entity);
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
        if (entity.world.isRemote) return;
        if (IBleedingCapability.CAPABILITY != null) {
            IBleedingCapability bleedingCap = entity.getCapability(IBleedingCapability.CAPABILITY, null);
            if (bleedingCap != null && bleedingCap.getBleedingEffect() != null && bleedingCap.getBleedingEffect().isActive()) {
                bleedingCap.getBleedingEffect().tick(entity);
            }
        }
        if (IBloodPactCapability.CAPABILITY != null) {
            IBloodPactCapability pactCap = entity.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (pactCap != null && pactCap.getBloodPactEffect() != null && pactCap.getBloodPactEffect().isActive()) {
                if (entity instanceof EntityPlayer) {
                    pactCap.getBloodPactEffect().tick((EntityPlayer) entity);
                }
            }
        }
    }
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (target == null || target.isDead) return;
        
        // SRP Compatibility: Bypass adaptation for basic attacks and sweeps
        if (com.x4yi.lethalweaponry.config.ServerConfig.katanaIgnoresAdaptation && event.getSource().getTrueSource() instanceof EntityPlayer && com.x4yi.lethalweaponry.util.SRPDamageHelper.isParasite(target)) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                if (!com.x4yi.lethalweaponry.util.SRPDamageHelper.isSRPDamage(event.getSource())) {
                    event.setCanceled(true);
                    target.attackEntityFrom(com.x4yi.lethalweaponry.util.SRPDamageHelper.getKatanaDamageSource(player, target), event.getAmount());
                    return;
                }
            }
        }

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
        
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                float baseDmg = ((com.x4yi.lethalweaponry.item.katana.KatanaItem) stack.getItem()).getAttackDamage();
                float expectedSweep = 1.0F + net.minecraft.enchantment.EnchantmentHelper.getSweepingDamageRatio(player) * (float)player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                if (Math.abs(event.getAmount() - expectedSweep) < 0.1F) {
                    event.setAmount(baseDmg);
                    if (com.x4yi.lethalweaponry.config.ServerConfig.katanaEnableBleeding) {
                        ((com.x4yi.lethalweaponry.item.katana.KatanaItem) stack.getItem()).applyBleeding(target, com.x4yi.lethalweaponry.config.ServerConfig.katanaBleedingDurationMultiplier, com.x4yi.lethalweaponry.config.ServerConfig.katanaBleedingDamageMultiplier);
                    }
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
                        if (wasLastAttackCharged(playerAttacking.getUniqueID())) {
                            playerCap.getBloodPactEffect().addDurationBonus();
                        }
                        if (playerCap.getBloodPactEffect().getPingPongTargetId() == target.getEntityId() &&
                            playerCap.getBloodPactEffect().getPingPongPhase() == 2) {
                            event.setAmount(event.getAmount() * 1.5F);
                            playerCap.getBloodPactEffect().startPingPong(target);
                        }
                    }
                }
            }
            if (target instanceof EntityPlayer) {
                EntityPlayer playerHurt = (EntityPlayer) target;
                IBloodPactCapability playerCap = playerHurt.getCapability(IBloodPactCapability.CAPABILITY, null);
                if (playerCap != null && playerCap.getBloodPactEffect() != null && playerCap.getBloodPactEffect().isActive()) {
                    if (attacker instanceof EntityLivingBase && playerCap.getBloodPactEffect().getTargetEntityIds().contains(attacker.getEntityId())) {
                        int penaltyTicks = com.x4yi.lethalweaponry.util.SRPDamageHelper.isParasite((EntityLivingBase) attacker) ? 80 : 200;
                        playerCap.getBloodPactEffect().subtractDurationPenalty(penaltyTicks);
                        if (playerCap.getBloodPactEffect().getPingPongTargetId() == attacker.getEntityId() &&
                            playerCap.getBloodPactEffect().getPingPongPhase() > 0) {
                            playerCap.getBloodPactEffect().cancelPingPong();
                        }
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
    @SubscribeEvent
    public void onCriticalHit(net.minecraftforge.event.entity.player.CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        net.minecraft.entity.Entity target = event.getTarget();
        if (player == null || target == null || !(target instanceof EntityLivingBase)) return;
        net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty()) return;
        net.minecraft.item.Item item = stack.getItem();
        boolean isCrit = event.isVanillaCritical() || event.getResult() == net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW;
        boolean isFullyCharged = player.getCooledAttackStrength(0.5F) > 0.9F;
        boolean isSprint = player.isSprinting() && isFullyCharged;

        if (isCrit) {
            if (item instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) {
                ((com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) item).onCriticalHit((EntityLivingBase) target, player, stack);
            } else if (item instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                ((com.x4yi.lethalweaponry.item.katana.KatanaItem) item).onCriticalHit((EntityLivingBase) target, player, stack);
            }
        }
        
        if ((isCrit || isSprint) && item instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
            target.addVelocity(-net.minecraft.util.math.MathHelper.sin(player.rotationYaw * (float)Math.PI / 180.0F) * 0.8F, 
                               0.1D, 
                               net.minecraft.util.math.MathHelper.cos(player.rotationYaw * (float)Math.PI / 180.0F) * 0.8F);
            target.velocityChanged = true;
        }
    }
    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            if (player.hasCapability(ICombatStateCapability.CAPABILITY, null)) {
                ICombatStateCapability cap = player.getCapability(ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerImmunity()) {
                    event.setCanceled(true);
                    cap.setSkybreakerImmunity(false);
                    if (player.isSneaking()) {
                        net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
                        if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) {
                            ((com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) stack.getItem()).performGroundSlam(player, event.getDistance());
                        }
                    }
                }
            }
        }
    }
}