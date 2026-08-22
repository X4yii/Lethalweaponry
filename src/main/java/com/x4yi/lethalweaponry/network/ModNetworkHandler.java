package com.x4yi.lethalweaponry.network;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
public class ModNetworkHandler {
    public static final SimpleNetworkWrapper INSTANCE = new SimpleNetworkWrapper("lethalweaponry");
    public static void init() {
        INSTANCE.registerMessage(PacketBleedingSync.Handler.class, PacketBleedingSync.class, 0, Side.CLIENT);
        INSTANCE.registerMessage(PacketBloodPactVisual.Handler.class, PacketBloodPactVisual.class, 1, Side.CLIENT);
        INSTANCE.registerMessage(PacketAOEParticleSpawn.Handler.class, PacketAOEParticleSpawn.class, 2, Side.CLIENT);
        INSTANCE.registerMessage(PacketRequestSyncConfig.Handler.class, PacketRequestSyncConfig.class, 3, Side.SERVER);
        INSTANCE.registerMessage(PacketSyncConfig.Handler.class, PacketSyncConfig.class, 4, Side.CLIENT);
        INSTANCE.registerMessage(PacketBleedingParticle.Handler.class, PacketBleedingParticle.class, 5, Side.CLIENT);
        INSTANCE.registerMessage(PacketBloodPactSync.Handler.class, PacketBloodPactSync.class, 6, Side.CLIENT);

        INSTANCE.registerMessage(PacketForgeHammer.Handler.class, PacketForgeHammer.class, 8, Side.SERVER);
        INSTANCE.registerMessage(PacketSkybreaker.Handler.class, PacketSkybreaker.class, 9, Side.SERVER);
        INSTANCE.registerMessage(PacketFatalityVisual.Handler.class, PacketFatalityVisual.class, 10, Side.CLIENT);
        INSTANCE.registerMessage(PacketHitSlash.Handler.class, PacketHitSlash.class, 11, Side.SERVER);
        INSTANCE.registerMessage(PacketDevolutionVisual.Handler.class, PacketDevolutionVisual.class, 12, Side.CLIENT);
        INSTANCE.registerMessage(PacketDebugAABB.Handler.class, PacketDebugAABB.class, 13, Side.CLIENT);
    }
}