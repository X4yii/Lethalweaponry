package com.x4yi.lethalweaponry.client.particle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
public class ParticleFatalitySlash extends Particle {
    private static final ResourceLocation SLASH_TEXTURE = new ResourceLocation("lethalweaponry:textures/particle/slash.png");
    private float slashRotation;
    private float scaleBase;
    public ParticleFatalitySlash(World worldIn, double x, double y, double z, float targetWidth, float targetHeight) {
        super(worldIn, x, y, z, 0.0D, 0.0D, 0.0D);
        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;
        this.scaleBase = Math.max(2.0f, (targetWidth + targetHeight) * 1.5f);
        this.particleScale = this.scaleBase;
        this.particleMaxAge = 15;
        this.slashRotation = (float) (Math.random() * 360.0);
    }
    @Override
    public int getFXLayer() {
        return 3;
    }
    @Override
    public void renderParticle(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().getTextureManager().bindTexture(SLASH_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.alphaFunc(516, 0.003921569F);
        GlStateManager.disableLighting();
        float x = (float)(this.prevPosX + (this.posX - this.prevPosX) * partialTicks - interpPosX);
        float y = (float)(this.prevPosY + (this.posY - this.prevPosY) * partialTicks - interpPosY);
        float z = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * partialTicks - interpPosZ);
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(180.0F - entityIn.rotationYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((float)(entityIn.rotationPitch), 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(this.slashRotation, 0.0F, 0.0F, 1.0F);
        float ageRatio = ((float)this.particleAge + partialTicks) / (float)this.particleMaxAge;
        float currentScale = this.scaleBase;
        if (ageRatio < 0.2f) {
            currentScale = this.scaleBase * (ageRatio / 0.2f);
        } else if (ageRatio > 0.6f) {
            currentScale = this.scaleBase * (1.0f - (ageRatio - 0.6f) / 0.4f);
        }
        GlStateManager.scale(currentScale, currentScale, currentScale);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bb = tessellator.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        float r = 1.0f;
        float g = 1.0f;
        float b = 1.0f;
        float alpha = 1.0f;
        if (ageRatio > 0.7f) {
            alpha = 1.0f - ((ageRatio - 0.7f) / 0.3f);
        }
        bb.pos(-0.5D, -0.5D, 0.0D).tex(0.0D, 1.0D).color(r, g, b, alpha).endVertex();
        bb.pos(0.5D, -0.5D, 0.0D).tex(1.0D, 1.0D).color(r, g, b, alpha).endVertex();
        bb.pos(0.5D, 0.5D, 0.0D).tex(1.0D, 0.0D).color(r, g, b, alpha).endVertex();
        bb.pos(-0.5D, 0.5D, 0.0D).tex(0.0D, 0.0D).color(r, g, b, alpha).endVertex();
        tessellator.draw();
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }
    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
        }
    }
}