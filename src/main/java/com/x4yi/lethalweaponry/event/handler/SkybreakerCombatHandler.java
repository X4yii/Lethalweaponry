package com.x4yi.lethalweaponry.event.handler;
import com.x4yi.lethalweaponry.capability.ICombatStateCapability;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
public class SkybreakerCombatHandler {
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
    public void onLivingFall(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            boolean hasImmunity = false;
            ICombatStateCapability cap = null;
            if (player.hasCapability(ICombatStateCapability.CAPABILITY, null)) {
                cap = player.getCapability(ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerImmunity()) {
                    hasImmunity = true;
                }
            }
            boolean isGroundSlam = false;
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (player.isSneaking()) {
                if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) {
                    isGroundSlam = true;
                } else {
                    net.minecraft.item.ItemStack offhand = player.getHeldItemOffhand();
                    if (!offhand.isEmpty() && offhand.getItem() instanceof com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) {
                        stack = offhand;
                        isGroundSlam = true;
                    }
                }
            }
            float f = 0.0F;
            if (player.isPotionActive(net.minecraft.init.MobEffects.JUMP_BOOST)) {
                f = (float)(player.getActivePotionEffect(net.minecraft.init.MobEffects.JUMP_BOOST).getAmplifier() + 1);
            }
            int expectedDamage = net.minecraft.util.math.MathHelper.ceil((event.getDistance() - 3.0F - f) * event.getDamageMultiplier());
            boolean wouldTakeDamage = expectedDamage > 0;
            boolean canSlam = isGroundSlam && wouldTakeDamage;
            if (hasImmunity || canSlam) {
                if (wouldTakeDamage) {
                    event.setCanceled(true);
                }
                if (hasImmunity && cap != null) {
                    cap.setSkybreakerImmunity(false);
                }
                if (canSlam) {
                    ((com.x4yi.lethalweaponry.item.warhammer.WarHammerItem) stack.getItem()).performGroundSlam(player, event.getDistance());
                }
            }
        }
    }
}