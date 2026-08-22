package com.x4yi.lethalweaponry.network;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
public class PacketDevolutionVisual implements IMessage {
    private int targetEntityId;
    public PacketDevolutionVisual() {}
    public PacketDevolutionVisual(int targetEntityId) {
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
    public static class Handler implements IMessageHandler<PacketDevolutionVisual, IMessage> {
        @Override
        public IMessage onMessage(PacketDevolutionVisual message, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.CLIENT) {
                com.x4yi.lethalweaponry.LethalWeaponry.proxy.handleDevolutionVisual(message.targetEntityId);
            }
            return null;
        }
    }
}