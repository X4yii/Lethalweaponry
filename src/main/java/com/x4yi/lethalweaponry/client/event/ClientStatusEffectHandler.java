package com.x4yi.lethalweaponry.client.event;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public class ClientStatusEffectHandler {
    private float lockedYaw = 0.0F;
    private float lockedPitch = 0.0F;
    private boolean wasStunned = false;
    @SubscribeEvent
    public void onLivingUpdate(net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity == null || !entity.world.isRemote) return;
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.mouseHelper != null && !(mc.mouseHelper instanceof com.x4yi.lethalweaponry.client.input.StunMouseHelper)) {
            mc.mouseHelper = new com.x4yi.lethalweaponry.client.input.StunMouseHelper(mc.mouseHelper);
        }
    }
    @SubscribeEvent
    public void onInputUpdate(net.minecraftforge.client.event.InputUpdateEvent event) {
        if (com.x4yi.lethalweaponry.init.ModPotions.STUN != null && event.getEntityPlayer().isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.STUN)) {
            net.minecraft.util.MovementInput input = event.getMovementInput();
            input.moveForward = 0.0F;
            input.moveStrafe = 0.0F;
            input.forwardKeyDown = false;
            input.backKeyDown = false;
            input.leftKeyDown = false;
            input.rightKeyDown = false;
            input.jump = false;
            input.sneak = false;
        }
    }
    @SubscribeEvent
    public void onRenderTick(net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent event) {
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.player != null) {
            if (com.x4yi.lethalweaponry.init.ModPotions.STUN != null && mc.player.isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.STUN)) {
                if (mc.mouseHelper != null) {
                    mc.mouseHelper.deltaX = 0;
                    mc.mouseHelper.deltaY = 0;
                }
                if (!wasStunned) {
                    lockedYaw = mc.player.rotationYaw;
                    lockedPitch = mc.player.rotationPitch;
                    wasStunned = true;
                }
                mc.player.rotationYaw = lockedYaw;
                mc.player.rotationPitch = lockedPitch;
                mc.player.prevRotationYaw = lockedYaw;
                mc.player.prevRotationPitch = lockedPitch;
            } else {
                wasStunned = false;
            }
        }
    }
}