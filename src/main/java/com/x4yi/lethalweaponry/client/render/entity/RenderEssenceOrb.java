package com.x4yi.lethalweaponry.client.render.entity;

import com.x4yi.lethalweaponry.entity.EntityEssenceOrb;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.client.registry.IRenderFactory;

import javax.annotation.Nullable;

public class RenderEssenceOrb extends Render<EntityEssenceOrb> {
    
    private static final ResourceLocation EXPERIENCE_ORB_TEXTURES = new ResourceLocation("textures/entity/experience_orb.png");

    public RenderEssenceOrb(RenderManager renderManagerIn) {
        super(renderManagerIn);
        this.shadowSize = 0.15F;
        this.shadowOpaque = 0.75F;
    }

    @Override
    public void doRender(EntityEssenceOrb entity, double x, double y, double z, float entityYaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)x, (float)y, (float)z);
        this.bindEntityTexture(entity);
        RenderHelper.enableStandardItemLighting();
        
        // Make it glow like an experience orb, but red
        int i = entity.getBrightnessForRender();
        int j = i % 65536;
        int k = i / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)j, (float)k);
        GlStateManager.color(1.0F, 0.1F, 0.1F, 1.0F); // Red tint

        GlStateManager.translate(0.0F, 0.1F, 0.0F);
        GlStateManager.rotate(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((float)(this.renderManager.options.thirdPersonView == 2 ? -1 : 1) * -this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        
        float f9 = 0.3F;
        GlStateManager.scale(f9, f9, f9);
        
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        
        // We will just use the vanilla XP orb texture but tinted red
        float texMinU = 0.0F;
        float texMaxU = 0.25F;
        float texMinV = 0.0F;
        float texMaxV = 0.25F;

        bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
        bufferbuilder.pos(-0.5D, -0.25D, 0.0D).tex((double)texMinU, (double)texMaxV).color(255, 50, 50, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
        bufferbuilder.pos(0.5D, -0.25D, 0.0D).tex((double)texMaxU, (double)texMaxV).color(255, 50, 50, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
        bufferbuilder.pos(0.5D, 0.75D, 0.0D).tex((double)texMaxU, (double)texMinV).color(255, 50, 50, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
        bufferbuilder.pos(-0.5D, 0.75D, 0.0D).tex((double)texMinU, (double)texMinV).color(255, 50, 50, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
        tessellator.draw();
        
        GlStateManager.disableBlend();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityEssenceOrb entity) {
        return EXPERIENCE_ORB_TEXTURES;
    }
    
    public static class Factory implements IRenderFactory<EntityEssenceOrb> {
        @Override
        public Render<? super EntityEssenceOrb> createRenderFor(RenderManager manager) {
            return new RenderEssenceOrb(manager);
        }
    }
}
