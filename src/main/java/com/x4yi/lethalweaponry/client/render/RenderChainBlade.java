package com.x4yi.lethalweaponry.client.render;

import com.x4yi.lethalweaponry.entity.EntityChainBlade;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.item.Item;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.GlStateManager;

public class RenderChainBlade extends RenderSnowball<EntityChainBlade> {

    public RenderChainBlade(RenderManager renderManagerIn, Item itemIn) {
        super(renderManagerIn, itemIn, Minecraft.getMinecraft().getRenderItem());
    }

    @Override
    public void doRender(EntityChainBlade entity, double x, double y, double z, float entityYaw, float partialTicks) {
        GlStateManager.pushMatrix();
        
        GlStateManager.translate((float)x, (float)y, (float)z);

        // Orientar el espacio 3D para que el eje +Z del modelo sea el "Frente" del vuelo.
        // Ejes en Blockbench: +Z = Adelante, -Z = Atrás, +Y = Arriba, -Y = Abajo, +X = Izquierda, -X = Derecha.
        GlStateManager.rotate(entity.initialYaw, 0.0F, -1.0F, 0.0F);
        GlStateManager.rotate(entity.initialPitch, 1.0F, 0.0F, 0.0F);

        // Usamos los slots de Third Person para que configures las dos variantes en Blockbench
        net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType transformType = 
            entity.isOffhand() ? 
            net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND : 
            net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND;

        this.bindTexture(net.minecraft.client.renderer.texture.TextureMap.LOCATION_BLOCKS_TEXTURE);
        net.minecraft.item.ItemStack stack = new net.minecraft.item.ItemStack(com.x4yi.lethalweaponry.init.ModItems.chainblade_projectile);
        Minecraft.getMinecraft().getRenderItem().renderItem(stack, transformType);
        
        GlStateManager.popMatrix();
        
        net.minecraft.entity.EntityLivingBase thrower = entity.getThrower();
        if (thrower == null) {
            thrower = Minecraft.getMinecraft().player; // Fallback en el cliente
        }
        if (thrower != null) {
            double ex = entity.prevPosX + (entity.posX - entity.prevPosX) * partialTicks;
            double ey = entity.prevPosY + (entity.posY - entity.prevPosY) * partialTicks + entity.height / 2.0;
            double ez = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * partialTicks;

            double px = thrower.prevPosX + (thrower.posX - thrower.prevPosX) * partialTicks;
            double py = thrower.prevPosY + (thrower.posY - thrower.prevPosY) * partialTicks + thrower.getEyeHeight() * 0.7;
            double pz = thrower.prevPosZ + (thrower.posZ - thrower.prevPosZ) * partialTicks;
            
            float yaw = thrower.prevRenderYawOffset + (thrower.renderYawOffset - thrower.prevRenderYawOffset) * partialTicks;
            double radYaw = Math.toRadians(yaw);
            double sideMultiplier = entity.isOffhand() ? 0.35 : -0.35;
            
            px += Math.cos(radYaw) * sideMultiplier;
            pz += Math.sin(radYaw) * sideMultiplier;

            net.minecraft.util.math.Vec3d start = new net.minecraft.util.math.Vec3d(px, py, pz);
            net.minecraft.util.math.Vec3d end = new net.minecraft.util.math.Vec3d(ex, ey, ez);
            
            float slack = entity.isReturning() ? 0.0f : 1.2f;
            java.util.List<net.minecraft.util.math.Vec3d> points = com.x4yi.lethalweaponry.util.RopePhysicsAPI.calculateRopeCurve(start, end, 16, slack);
            
            renderChain(points, ex, ey, ez, x, y, z);
        }
    }

    private static final net.minecraft.util.ResourceLocation CHAIN_TEXTURE = new net.minecraft.util.ResourceLocation(com.x4yi.lethalweaponry.LethalWeaponry.MODID, "textures/entity/chain_link.png");

    private void renderChain(java.util.List<net.minecraft.util.math.Vec3d> points, double ex, double ey, double ez, double renderX, double renderY, double renderZ) {
        net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder bufferbuilder = tessellator.getBuffer();

        this.bindTexture(CHAIN_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.disableCull();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);

        double camX = ex - renderX;
        double camY = ey - renderY;
        double camZ = ez - renderZ;
        
        bufferbuilder.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
        
        float width = 0.08f;
        
        for (int i = 0; i < points.size() - 1; i++) {
            net.minecraft.util.math.Vec3d p1 = points.get(i);
            net.minecraft.util.math.Vec3d p2 = points.get(i + 1);
            
            double rx1 = p1.x - camX;
            double ry1 = p1.y - camY;
            double rz1 = p1.z - camZ;
            
            double rx2 = p2.x - camX;
            double ry2 = p2.y - camY;
            double rz2 = p2.z - camZ;
            
            bufferbuilder.pos(rx1, ry1 + width, rz1 - width).tex(0, 0).endVertex();
            bufferbuilder.pos(rx2, ry2 + width, rz2 - width).tex(1, 0).endVertex();
            bufferbuilder.pos(rx2, ry2 - width, rz2 + width).tex(1, 1).endVertex();
            bufferbuilder.pos(rx1, ry1 - width, rz1 + width).tex(0, 1).endVertex();
            
            bufferbuilder.pos(rx1 - width, ry1 + width, rz1).tex(0, 0).endVertex();
            bufferbuilder.pos(rx2 - width, ry2 + width, rz2).tex(1, 0).endVertex();
            bufferbuilder.pos(rx2 + width, ry2 - width, rz2).tex(1, 1).endVertex();
            bufferbuilder.pos(rx1 + width, ry1 - width, rz1).tex(0, 1).endVertex();
        }
        
        tessellator.draw();
        
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}
