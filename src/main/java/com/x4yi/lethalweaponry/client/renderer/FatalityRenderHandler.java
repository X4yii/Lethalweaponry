package com.x4yi.lethalweaponry.client.renderer;

import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.init.ModPotions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = LethalWeaponry.MODID, value = Side.CLIENT)
public class FatalityRenderHandler {

    private static final ResourceLocation BLOOD_GLINT = new ResourceLocation(LethalWeaponry.MODID, "textures/misc/blood_glint.png");

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<EntityLivingBase> event) {
        EntityLivingBase entity = event.getEntity();
        if (ModPotions.TORN != null && entity.isPotionActive(ModPotions.TORN)) {

            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.depthFunc(514);
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

            net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().getTextureManager().bindTexture(BLOOD_GLINT);

            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            float f = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F / 8.0F;
            GlStateManager.translate(f, f * 2.0F, 0.0F);
            GlStateManager.rotate(45.0F, 0.0F, 0.0F, 1.0F);

            GlStateManager.color(0.8F, 0.1F, 0.1F, 0.6F);

            GlStateManager.matrixMode(5888);

            float partialTicks = event.getPartialRenderTick();
            float limbSwingAmountInterpolated = entity.prevLimbSwingAmount + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks;
            float limbSwingInterpolated = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
            if (entity.isChild()) { limbSwingInterpolated *= 3.0F; }
            if (limbSwingAmountInterpolated > 1.0F) { limbSwingAmountInterpolated = 1.0F; }
            float ageInTicks = entity.ticksExisted + partialTicks;
            float headYaw = entity.prevRotationYawHead + (entity.rotationYawHead - entity.prevRotationYawHead) * partialTicks;
            float bodyYaw = entity.prevRenderYawOffset + (entity.renderYawOffset - entity.prevRenderYawOffset) * partialTicks;
            float netHeadYaw = headYaw - bodyYaw;
            float headPitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;

            event.getRenderer().getMainModel().render(entity, limbSwingInterpolated, limbSwingAmountInterpolated, ageInTicks, netHeadYaw, headPitch, 0.0625F);

            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.depthFunc(515);
            GlStateManager.depthMask(true);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }
}
