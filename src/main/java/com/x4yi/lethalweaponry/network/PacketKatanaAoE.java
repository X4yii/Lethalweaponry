package com.x4yi.lethalweaponry.network;
import io.netty.buffer.ByteBuf;
import com.x4yi.lethalweaponry.capability.IBloodPactCapability;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
public class PacketKatanaAoE implements IMessage {
    private int targetEntityId;
    public PacketKatanaAoE() {}
    public PacketKatanaAoE(int targetEntityId) {
        this.targetEntityId = targetEntityId;
    }
    @Override
    public void fromBytes(ByteBuf buf) {
        targetEntityId = buf.readInt();
    }
    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(targetEntityId);
    }
    public static class Handler implements IMessageHandler<PacketKatanaAoE, IMessage> {
        @Override
        public IMessage onMessage(PacketKatanaAoE message, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER) {
                net.minecraft.entity.player.EntityPlayerMP player = ctx.getServerHandler().player;
                player.getServerWorld().addScheduledTask(() -> {
                    net.minecraft.item.ItemStack held = player.getHeldItemMainhand();
                    if (!held.isEmpty() && held.getItem() instanceof com.x4yi.lethalweaponry.item.katana.KatanaItem) {
                        ((com.x4yi.lethalweaponry.item.katana.KatanaItem) held.getItem()).performAoE(player, message.targetEntityId);
                    }
                });
            }
            return null;
        }
    }
}