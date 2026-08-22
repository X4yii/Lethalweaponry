package com.x4yi.lethalweaponry.client.event;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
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
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) return;
        if (held.getItem() instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem) {
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToServer(new com.x4yi.lethalweaponry.network.PacketHitSlash());
        }
        else if (held.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToServer(new com.x4yi.lethalweaponry.network.PacketHitSlash());

        }
    }
}