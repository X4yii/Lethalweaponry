package com.x4yi.lethalweaponry.client.render.entity;

import com.x4yi.lethalweaponry.entity.EntityScytheSlash;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;

import javax.annotation.Nullable;

public class RenderScytheSlash extends Render<EntityScytheSlash> {
    
    private static final ResourceLocation SLASH_TEX = new ResourceLocation("lethalweaponry:textures/entity/scythe_slash.png");

    public RenderScytheSlash(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(EntityScytheSlash entity, double x, double y, double z, float entityYaw, float partialTicks) {
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityScytheSlash entity) {
        return SLASH_TEX;
    }
    
    public static class Factory implements IRenderFactory<EntityScytheSlash> {
        @Override
        public Render<? super EntityScytheSlash> createRenderFor(RenderManager manager) {
            return new RenderScytheSlash(manager);
        }
    }
}
