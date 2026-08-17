package com.x4yi.lethalweaponry.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import com.x4yi.lethalweaponry.item.scythe.ScytheItem;
import com.x4yi.lethalweaponry.entity.EntityScytheSlash;

public class PacketScytheSlash implements IMessage {
    public PacketScytheSlash() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<PacketScytheSlash, IMessage> {
        @Override
        public IMessage onMessage(PacketScytheSlash message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.getCooledAttackStrength(0.5F) >= 0.9F) {
                    ItemStack stack = player.getHeldItemMainhand();
                    if (!stack.isEmpty() && stack.getItem() instanceof ScytheItem) {
                        ScytheItem scythe = (ScytheItem) stack.getItem();
                        EntityScytheSlash slash = new EntityScytheSlash(player.world, player, scythe.getAttackDamage());
                        player.world.spawnEntity(slash);
                        player.spawnSweepParticles();
                        player.resetCooldown();
                    }
                }
            });
            return null;
        }
    }
}
