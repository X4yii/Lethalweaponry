package com.x4yi.lethalweaponry.client.event;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import com.x4yi.lethalweaponry.config.ServerConfig;
import com.x4yi.lethalweaponry.network.PacketBloodPactVisual;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public class ClientTickHandler {
    @SubscribeEvent
    public void onClientConnected(net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent event) {
        com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToServer(new com.x4yi.lethalweaponry.network.PacketRequestSyncConfig());
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.mouseHelper != null && !(mc.mouseHelper instanceof com.x4yi.lethalweaponry.client.input.StunMouseHelper)) {
            mc.mouseHelper = new com.x4yi.lethalweaponry.client.input.StunMouseHelper(mc.mouseHelper);
        }
    }
    @SubscribeEvent
    public void onClientDisconnect(net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        PacketBloodPactVisual.getActiveVisuals(null).clear();
        ClientStateManager.clearAll();
        ServerConfig.load();
    }
    @SubscribeEvent
    public void onClientTick(net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent event) {
        if (event.phase != net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END) return;
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.world == null || mc.isGamePaused()) return;
        if (mc.player != null && ClientStateManager.chainBladeDashTicks > 0) {
            mc.player.motionY = ClientStateManager.chainBladeDashSpeed;
            ClientStateManager.chainBladeDashTicks--;
        }
        com.x4yi.lethalweaponry.client.render.DebugBoxManager.tick();
        List<PacketBloodPactVisual.BloodPactVisual> visuals = PacketBloodPactVisual.getActiveVisuals(mc.world);
        for (PacketBloodPactVisual.BloodPactVisual visual : visuals) {
            Entity player = mc.world.getEntityByID(visual.playerEntityId);
            if (player != null && !player.isDead) {
                float radius = 5.0f;
                int madness = 0;
                int burstTimer = 200;
                int burstImpactTimer = 0;
                float accumulatedDamage = 0;
                if (player.hasCapability(com.x4yi.lethalweaponry.capability.IBloodPactCapability.CAPABILITY, null)) {
                    com.x4yi.lethalweaponry.capability.IBloodPactCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.IBloodPactCapability.CAPABILITY, null);
                    if (cap != null && cap.getBloodPactEffect() != null) {
                        radius = cap.getBloodPactEffect().getFieldRadius();
                        madness = cap.getBloodPactEffect().getMadness();
                        burstTimer = cap.getBloodPactEffect().getBurstTimer();
                        burstImpactTimer = cap.getBloodPactEffect().getBurstImpactTimer();
                        accumulatedDamage = cap.getBloodPactEffect().getAccumulatedDamage();
                    }
                }
                int maxParticles = (int)(accumulatedDamage / 5.0f);
                int activeForPlayer = 0;
                int burstIndex = 0;
                List<com.x4yi.lethalweaponry.client.particle.ParticleBloodPact> playerParticles = new ArrayList<>();
                for (com.x4yi.lethalweaponry.client.particle.ParticleBloodPact p : ClientStateManager.bloodParticles) {
                    if (p.isAlive() && p.getTargetPlayer() == player) {
                        activeForPlayer++;
                        playerParticles.add(p);
                        p.setBurstTimer(burstImpactTimer);
                        if (burstImpactTimer > 0 && visual.targetEntityIds != null && visual.targetEntityIds.length > 0) {
                            int targetId = visual.targetEntityIds[burstIndex % visual.targetEntityIds.length];
                            p.setTargetEnemy(mc.world.getEntityByID(targetId));
                            burstIndex++;
                        }
                    }
                }
                if (activeForPlayer > maxParticles && burstImpactTimer <= 0) {
                    int toRemove = activeForPlayer - maxParticles;
                    for (int i = 0; i < toRemove && i < playerParticles.size(); i++) {
                        playerParticles.get(i).setExpired();
                    }
                }
                if (activeForPlayer < maxParticles) {
                    for (int i = 0; i < 2; i++) {
                        Entity targetEnemy = null;
                        if (visual.targetEntityIds != null && visual.targetEntityIds.length > 0) {
                            int targetId = visual.targetEntityIds[mc.world.rand.nextInt(visual.targetEntityIds.length)];
                            targetEnemy = mc.world.getEntityByID(targetId);
                        }
                        com.x4yi.lethalweaponry.client.particle.ParticleBloodPact particle = new com.x4yi.lethalweaponry.client.particle.ParticleBloodPact(
                                mc.world, player, targetEnemy, radius, madness, burstImpactTimer
                        );
                        ClientStateManager.bloodParticles.add(particle);
                    }
                }
                float maxDist = 12.0f;
                if (player.hasCapability(com.x4yi.lethalweaponry.capability.IBloodPactCapability.CAPABILITY, null)) {
                    com.x4yi.lethalweaponry.capability.IBloodPactCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.IBloodPactCapability.CAPABILITY, null);
                    if (cap != null && cap.getBloodPactEffect() != null) {
                        maxDist = cap.getBloodPactEffect().getTetherBreakDistance() * (float)com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactRangeMultiplier;
                    }
                }
                if (visual.targetEntityIds != null) {
                    for (int targetId : visual.targetEntityIds) {
                        Entity targetEnemy = mc.world.getEntityByID(targetId);
                        if (targetEnemy != null && !targetEnemy.isDead) {
                            com.x4yi.lethalweaponry.client.render.TetherRenderer tether = ClientStateManager.tethers.computeIfAbsent(targetId, k -> new com.x4yi.lethalweaponry.client.render.TetherRenderer());
                            tether.updatePhysics(player, targetEnemy, maxDist, madness);
                        }
                    }
                }
            }
        }
        Set<Integer> activeTargetIds = new HashSet<>();
        Set<Integer> activeVisualPlayerIds = new HashSet<>();
        for (PacketBloodPactVisual.BloodPactVisual visual : visuals) {
             activeVisualPlayerIds.add(visual.playerEntityId);
             if (visual.targetEntityIds != null) {
                 for (int id : visual.targetEntityIds) activeTargetIds.add(id);
             }
        }
        ClientStateManager.tethers.keySet().retainAll(activeTargetIds);
        Iterator<com.x4yi.lethalweaponry.client.particle.ParticleBloodPact> it = ClientStateManager.bloodParticles.iterator();
        while (it.hasNext()) {
            com.x4yi.lethalweaponry.client.particle.ParticleBloodPact p = it.next();
            if (p.getTargetPlayer() != null && !activeVisualPlayerIds.contains(p.getTargetPlayer().getEntityId())) {
                p.setExpired();
            }
            p.onUpdate();
            if (!p.isAlive()) {
                it.remove();
            }
        }
    }
}