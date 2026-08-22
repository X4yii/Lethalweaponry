package com.x4yi.lethalweaponry.client.event;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import com.x4yi.lethalweaponry.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public class ClientRenderHandler {
    private static java.lang.reflect.Field thirdPersonDistanceField;
    static {
        try {
            thirdPersonDistanceField = net.minecraft.client.renderer.EntityRenderer.class.getDeclaredField("thirdPersonDistance");
            thirdPersonDistanceField.setAccessible(true);
        } catch (NoSuchFieldException e) {
            try {
                thirdPersonDistanceField = net.minecraft.client.renderer.EntityRenderer.class.getDeclaredField("field_78490_B");
                thirdPersonDistanceField.setAccessible(true);
            } catch (NoSuchFieldException ex) {}
        }
    }
    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.world == null) return;
        Entity renderView = mc.getRenderViewEntity();
        if (renderView == null) return;
        float partialTicks = event.getPartialTicks();
        double rx = renderView.lastTickPosX + (renderView.posX - renderView.lastTickPosX) * partialTicks;
        double ry = renderView.lastTickPosY + (renderView.posY - renderView.lastTickPosY) * partialTicks;
        double rz = renderView.lastTickPosZ + (renderView.posZ - renderView.lastTickPosZ) * partialTicks;
        com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosX = rx;
        com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosY = ry;
        com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosZ = rz;
        if (com.x4yi.lethalweaponry.config.ClientConfig.debugModeEnabled) {
            java.util.List<com.x4yi.lethalweaponry.client.render.DebugBoxManager.DebugBox> dBoxes = com.x4yi.lethalweaponry.client.render.DebugBoxManager.getBoxes();
            if (!dBoxes.isEmpty()) {
                net.minecraft.client.renderer.GlStateManager.enableBlend();
                net.minecraft.client.renderer.GlStateManager.tryBlendFuncSeparate(net.minecraft.client.renderer.GlStateManager.SourceFactor.SRC_ALPHA, net.minecraft.client.renderer.GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, net.minecraft.client.renderer.GlStateManager.SourceFactor.ONE, net.minecraft.client.renderer.GlStateManager.DestFactor.ZERO);
                net.minecraft.client.renderer.GlStateManager.glLineWidth(2.0F);
                net.minecraft.client.renderer.GlStateManager.disableTexture2D();
                net.minecraft.client.renderer.GlStateManager.depthMask(false);
                for (com.x4yi.lethalweaponry.client.render.DebugBoxManager.DebugBox box : dBoxes) {
                    float r = (float)(box.color >> 16 & 255) / 255.0F;
                    float g = (float)(box.color >> 8 & 255) / 255.0F;
                    float b = (float)(box.color & 255) / 255.0F;
                    float a = Math.min(1.0f, box.ticksRemaining / 10.0f);
                    net.minecraft.client.renderer.RenderGlobal.drawSelectionBoundingBox(
                            box.aabb.offset(-rx, -ry, -rz),
                            r, g, b, a
                    );
                }
                net.minecraft.client.renderer.GlStateManager.depthMask(true);
                net.minecraft.client.renderer.GlStateManager.enableTexture2D();
                net.minecraft.client.renderer.GlStateManager.disableBlend();
            }
        }
        if (!ClientConfig.bloodPactEnabled) return;
        if (ClientStateManager.bloodParticles.isEmpty() && ClientStateManager.tethers.isEmpty()) return;
        float pitch = renderView.prevRotationPitch + (renderView.rotationPitch - renderView.prevRotationPitch) * partialTicks;
        float yaw = renderView.prevRotationYaw + (renderView.rotationYaw - renderView.prevRotationYaw) * partialTicks;
        if (mc.gameSettings.thirdPersonView == 2) {
            yaw += 180.0F;
            pitch = -pitch;
        }
        float rotationX = net.minecraft.util.math.MathHelper.cos(yaw * 0.017453292F);
        float rotationZ = net.minecraft.util.math.MathHelper.sin(yaw * 0.017453292F);
        float rotationYZ = -rotationZ * net.minecraft.util.math.MathHelper.sin(pitch * 0.017453292F);
        float rotationXY = rotationX * net.minecraft.util.math.MathHelper.sin(pitch * 0.017453292F);
        float rotationXZ = net.minecraft.util.math.MathHelper.cos(pitch * 0.017453292F);
        mc.getTextureManager().bindTexture(new net.minecraft.util.ResourceLocation("lethalweaponry:textures/particle/blood.png"));
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.depthMask(false);
        GlStateManager.disableLighting();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
        float fCos = net.minecraft.util.math.MathHelper.cos(-pitch * 0.017453292F);
        float fSin = net.minecraft.util.math.MathHelper.sin(-pitch * 0.017453292F);
        float cosYaw = net.minecraft.util.math.MathHelper.cos(yaw * 0.017453292F);
        float sinYaw = net.minecraft.util.math.MathHelper.sin(yaw * 0.017453292F);
        float camX = -sinYaw * fCos;
        float camY = fSin;
        float camZ = cosYaw * fCos;
        net.minecraft.client.renderer.culling.ICamera frustum = new net.minecraft.client.renderer.culling.Frustum();
        frustum.setPosition(rx, ry, rz);
        for (com.x4yi.lethalweaponry.client.particle.ParticleBloodPact p : ClientStateManager.bloodParticles) {
            if (p.trailPositions.size() < 2) continue;
            net.minecraft.util.math.Vec3d first = p.trailPositions.get(0);
            net.minecraft.util.math.AxisAlignedBB pBox = new net.minecraft.util.math.AxisAlignedBB(first.x, first.y, first.z, first.x, first.y, first.z).grow(2.0);
            if (!frustum.isBoundingBoxInFrustum(pBox)) continue;
            int j = p.getBrightnessForRender(partialTicks);
            int lmapX = j >> 16 & 65535;
            int lmapY = j & 65535;
            float baseWidth = 0.3f * p.getScale();
            float totalPoints = (float) com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.MAX_TRAIL_LENGTH;
            for (int i = 0; i < p.trailPositions.size() - 1; i++) {
                net.minecraft.util.math.Vec3d p1 = p.trailPositions.get(i);
                net.minecraft.util.math.Vec3d p2 = p.trailPositions.get(i+1);
                float fade1 = 1.0f - (i / totalPoints);
                float fade2 = 1.0f - ((i+1) / totalPoints);
                float w1 = baseWidth * fade1;
                float w2 = baseWidth * fade2;
                float x1 = (float)(p1.x - com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosX);
                float y1 = (float)(p1.y - com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosY);
                float z1 = (float)(p1.z - com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosZ);
                float x2 = (float)(p2.x - com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosX);
                float y2 = (float)(p2.y - com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosY);
                float z2 = (float)(p2.z - com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosZ);
                float camDistFade1 = 1.0f;
                float camDistFade2 = 1.0f;
                if (mc.gameSettings.thirdPersonView == 0) {
                    float dist1 = (float)Math.sqrt(x1*x1 + y1*y1 + z1*z1);
                    float dist2 = (float)Math.sqrt(x2*x2 + y2*y2 + z2*z2);
                    if (dist1 < 2.5f) camDistFade1 = Math.max(0.0f, (dist1 - 1.0f) / 1.5f);
                    if (dist2 < 2.5f) camDistFade2 = Math.max(0.0f, (dist2 - 1.0f) / 1.5f);
                }
                float a1 = p.getAlpha() * fade1 * camDistFade1;
                float a2 = p.getAlpha() * fade2 * camDistFade2;
                float dirX = x2 - x1;
                float dirY = y2 - y1;
                float dirZ = z2 - z1;
                float crossX = camY * dirZ - camZ * dirY;
                float crossY = camZ * dirX - camX * dirZ;
                float crossZ = camX * dirY - camY * dirX;
                float length = (float)Math.sqrt(crossX*crossX + crossY*crossY + crossZ*crossZ);
                if (length > 0.0001f) {
                    crossX /= length; crossY /= length; crossZ /= length;
                } else {
                    crossX = -cosYaw; crossY = 0; crossZ = -sinYaw;
                }
                bufferbuilder.pos(x1 - crossX * w1, y1 - crossY * w1, z1 - crossZ * w1).tex(0, 0).color(p.getRed(), p.getGreen(), p.getBlue(), a1).lightmap(lmapX, lmapY).endVertex();
                bufferbuilder.pos(x1 + crossX * w1, y1 + crossY * w1, z1 + crossZ * w1).tex(1, 0).color(p.getRed(), p.getGreen(), p.getBlue(), a1).lightmap(lmapX, lmapY).endVertex();
                bufferbuilder.pos(x2 + crossX * w2, y2 + crossY * w2, z2 + crossZ * w2).tex(1, 1).color(p.getRed(), p.getGreen(), p.getBlue(), a2).lightmap(lmapX, lmapY).endVertex();
                bufferbuilder.pos(x2 - crossX * w2, y2 - crossY * w2, z2 - crossZ * w2).tex(0, 1).color(p.getRed(), p.getGreen(), p.getBlue(), a2).lightmap(lmapX, lmapY).endVertex();
            }
        }
        tessellator.draw();
        for (Map.Entry<Integer, com.x4yi.lethalweaponry.client.render.TetherRenderer> entry : ClientStateManager.tethers.entrySet()) {
            float maxDist = 12.0f * (float)com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactRangeMultiplier;
            entry.getValue().render(renderView, partialTicks, maxDist, com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosX, com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosY, com.x4yi.lethalweaponry.client.particle.ParticleBloodPact.interpPosZ);
        }
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
    }
    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (ClientConfig.bloodPactEnabled) {
            Entity entity = event.getEntity();
            if (entity instanceof net.minecraft.entity.player.EntityPlayer && entity.hasCapability(com.x4yi.lethalweaponry.capability.IBloodPactCapability.CAPABILITY, null)) {
                com.x4yi.lethalweaponry.capability.IBloodPactCapability cap = entity.getCapability(com.x4yi.lethalweaponry.capability.IBloodPactCapability.CAPABILITY, null);
                if (cap != null && cap.getBloodPactEffect() != null && cap.getBloodPactEffect().isActive()) {
                    if (net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().gameSettings.thirdPersonView != 0) {
                        if (thirdPersonDistanceField != null) {
                            try {
                                thirdPersonDistanceField.setFloat(net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().entityRenderer, 15.0f);
                            } catch (Exception e) {}
                        }
                    } else {
                        if (thirdPersonDistanceField != null) {
                            try {
                                if (thirdPersonDistanceField.getFloat(net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().entityRenderer) == 15.0f) {
                                    thirdPersonDistanceField.setFloat(net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().entityRenderer, 4.0f);
                                }
                            } catch (Exception e) {}
                        }
                    }
                } else {
                    if (thirdPersonDistanceField != null) {
                        try {
                            if (thirdPersonDistanceField.getFloat(net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().entityRenderer) == 15.0f) {
                                thirdPersonDistanceField.setFloat(net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().entityRenderer, 4.0f);
                            }
                        } catch (Exception e) {}
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void onRenderHand(RenderSpecificHandEvent event) {
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.player != null && !event.getItemStack().isEmpty() && event.getItemStack().getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) {
            boolean isOffhand = event.getHand() == net.minecraft.util.EnumHand.OFF_HAND;
            if (mc.world != null) {
                for (Entity entity : mc.world.getLoadedEntityList()) {
                    if (entity instanceof com.x4yi.lethalweaponry.entity.EntityChainBlade) {
                        com.x4yi.lethalweaponry.entity.EntityChainBlade blade = (com.x4yi.lethalweaponry.entity.EntityChainBlade) entity;
                        if (blade.getThrower() == mc.player && blade.isOffhand() == isOffhand) {
                            event.setCanceled(true);
                            return;
                        }
                    }
                }
            }
        }
    }
}