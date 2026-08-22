package com.x4yi.lethalweaponry.network;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
public class PacketDebugAABB implements IMessage {
    public double minX, minY, minZ, maxX, maxY, maxZ;
    public int color;
    public int durationTicks;
    public PacketDebugAABB() {}
    public PacketDebugAABB(net.minecraft.util.math.AxisAlignedBB aabb, int color, int durationTicks) {
        this.minX = aabb.minX;
        this.minY = aabb.minY;
        this.minZ = aabb.minZ;
        this.maxX = aabb.maxX;
        this.maxY = aabb.maxY;
        this.maxZ = aabb.maxZ;
        this.color = color;
        this.durationTicks = durationTicks;
    }
    @Override
    public void fromBytes(ByteBuf buf) {
        this.minX = buf.readDouble();
        this.minY = buf.readDouble();
        this.minZ = buf.readDouble();
        this.maxX = buf.readDouble();
        this.maxY = buf.readDouble();
        this.maxZ = buf.readDouble();
        this.color = buf.readInt();
        this.durationTicks = buf.readInt();
    }
    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(this.minX);
        buf.writeDouble(this.minY);
        buf.writeDouble(this.minZ);
        buf.writeDouble(this.maxX);
        buf.writeDouble(this.maxY);
        buf.writeDouble(this.maxZ);
        buf.writeInt(this.color);
        buf.writeInt(this.durationTicks);
    }
    public static class Handler implements IMessageHandler<PacketDebugAABB, IMessage> {
        @Override
        public IMessage onMessage(PacketDebugAABB message, MessageContext ctx) {
            net.minecraftforge.fml.common.FMLCommonHandler.instance().getWorldThread(ctx.netHandler).addScheduledTask(() -> {
                if (com.x4yi.lethalweaponry.config.ClientConfig.debugModeEnabled) {
                    com.x4yi.lethalweaponry.client.render.DebugBoxManager.addBox(
                            new net.minecraft.util.math.AxisAlignedBB(message.minX, message.minY, message.minZ, message.maxX, message.maxY, message.maxZ),
                            message.color,
                            message.durationTicks
                    );
                }
            });
            return null;
        }
    }
}