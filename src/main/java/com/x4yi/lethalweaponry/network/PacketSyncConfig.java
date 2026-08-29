package com.x4yi.lethalweaponry.network;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
public class PacketSyncConfig implements IMessage {
    private String itemsJson;
    private String serverJson;
    private String enchantsJson;
    private String compatJson;
    public PacketSyncConfig() {}
    public PacketSyncConfig(String itemsJson, String serverJson, String enchantsJson, String compatJson) {
        this.itemsJson = itemsJson;
        this.serverJson = serverJson;
        this.enchantsJson = enchantsJson;
        this.compatJson = compatJson;
    }
    @Override
    public void fromBytes(ByteBuf buf) {
        itemsJson = ByteBufUtils.readUTF8String(buf);
        serverJson = ByteBufUtils.readUTF8String(buf);
        enchantsJson = ByteBufUtils.readUTF8String(buf);
        compatJson = ByteBufUtils.readUTF8String(buf);
    }
    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, itemsJson);
        ByteBufUtils.writeUTF8String(buf, serverJson);
        ByteBufUtils.writeUTF8String(buf, enchantsJson);
        ByteBufUtils.writeUTF8String(buf, compatJson);
    }
    public static class Handler implements IMessageHandler<PacketSyncConfig, IMessage> {
        @Override
        public IMessage onMessage(PacketSyncConfig message, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) {
                com.x4yi.lethalweaponry.LethalWeaponry.proxy.handleConfigSync(message.itemsJson, message.serverJson, message.enchantsJson, message.compatJson);
            }
            return null;
        }
    }
}