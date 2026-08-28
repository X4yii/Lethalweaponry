package com.x4yi.lethalweaponry.client.event;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
@SideOnly(Side.CLIENT)
public class ClientInputHandler {
    @SubscribeEvent
    public void onLeftClickAir(net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty event) {
        if (event.getEntityPlayer() == net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().player) {
            handleClientLeftClick(null);
        }
    }
    @SubscribeEvent
    public void onLeftClickBlock(net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event) {
        if (event.getEntityPlayer() == net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().player && event.getWorld().isRemote) {
            handleClientLeftClick(null);
        }
    }
    @SubscribeEvent
    public void onAttackEntity(net.minecraftforge.event.entity.player.AttackEntityEvent event) {
        if (event.getEntityPlayer() == net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().player && event.getEntityPlayer().world.isRemote) {
            handleClientLeftClick(event.getTarget());
        }
    }
    private void handleClientLeftClick(Entity target) {
        net.minecraft.entity.player.EntityPlayer player = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().player;
        if (player == null) return;
        if (com.x4yi.lethalweaponry.compat.BetterCombatCompat.isLoaded()) {
            if (net.minecraft.client.Minecraft.getMinecraft().objectMouseOver == null || net.minecraft.client.Minecraft.getMinecraft().objectMouseOver.typeOfHit != net.minecraft.util.math.RayTraceResult.Type.BLOCK) {
                return;
            }
        }
        if (player.getCooledAttackStrength(0.5f) < 0.9f) return;
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) return;
        if (held.getItem() instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem || held.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToServer(new com.x4yi.lethalweaponry.network.PacketHitSlash(false));
        }
    }
    @SubscribeEvent(priority = net.minecraftforge.fml.common.eventhandler.EventPriority.HIGHEST, receiveCanceled = true)
    public void onMouseEvent(net.minecraftforge.client.event.MouseEvent event) {
        if (com.x4yi.lethalweaponry.compat.BetterCombatCompat.isLoaded()) {
            net.minecraft.client.settings.KeyBinding useItem = net.minecraft.client.Minecraft.getMinecraft().gameSettings.keyBindUseItem;
            net.minecraft.client.settings.KeyBinding attack = net.minecraft.client.Minecraft.getMinecraft().gameSettings.keyBindAttack;
            net.minecraft.client.entity.EntityPlayerSP player = net.minecraft.client.Minecraft.getMinecraft().player;
            if (player != null) {
                if (event.getButton() == 0 && event.isButtonstate()) {
                    if (net.minecraft.client.Minecraft.getMinecraft().objectMouseOver == null || net.minecraft.client.Minecraft.getMinecraft().objectMouseOver.typeOfHit != net.minecraft.util.math.RayTraceResult.Type.BLOCK) {
                        ItemStack heldMain = player.getHeldItemMainhand();
                        if (!heldMain.isEmpty() && (heldMain.getItem() instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem || heldMain.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem)) {
                            if (player.getCooledAttackStrength(0.5f) >= 0.9f) {
                                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToServer(new com.x4yi.lethalweaponry.network.PacketHitSlash(false));
                            }
                        }
                    }
                }
                if (event.getButton() == 1 && event.isButtonstate()) {
                    ItemStack held = player.getHeldItemOffhand();
                    if (!held.isEmpty() && held.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) {
                        com.x4yi.lethalweaponry.compat.BetterCombatCompat.setOffhandCooldown(player, 1000);
                        return;
                    }
                    if (!held.isEmpty() && (held.getItem() instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem || held.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem)) {
                        float itemSpeed = 0.0f;
                        if (held.getItem() instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem) {
                            itemSpeed = ((com.x4yi.lethalweaponry.item.scythe.ScytheItem) held.getItem()).getAttackSpeed();
                        } else {
                            itemSpeed = ((com.x4yi.lethalweaponry.item.katana.KatanaItem) held.getItem()).getAttackSpeed();
                        }
                        float realSpeed = 4.0f + itemSpeed;
                        int maxTicks = (int) (20.0f / realSpeed);
                        if (com.x4yi.lethalweaponry.compat.BetterCombatCompat.getOffhandCooldown(player) <= maxTicks * 0.1f) {
                            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToServer(new com.x4yi.lethalweaponry.network.PacketHitSlash(true));
                        }
                    }
                }
            }
        }
    }
}