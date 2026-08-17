package com.x4yi.lethalweaponry.client.gui.overlay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GuiChainBladeCooldown extends Gui {
    
    private final Minecraft mc;
    
    public GuiChainBladeCooldown() {
        this.mc = Minecraft.getMinecraft();
    }
    
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        
        EntityPlayer player = mc.player;
        if (player == null) return;
        
        ScaledResolution res = event.getResolution();
        int cx = res.getScaledWidth() / 2;
        int cy = res.getScaledHeight() / 2;
        
        ItemStack main = player.getHeldItemMainhand();
        ItemStack off = player.getHeldItemOffhand();
        
        boolean hasMain = !main.isEmpty() && main.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem;
        boolean hasOff = !off.isEmpty() && off.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem;
        
        if (hasMain) {
            renderCooldownForStack(main, cx + 15, cy - 8);
        }
        if (hasOff) {
            renderCooldownForStack(off, cx - 31, cy - 8);
        }
    }
    
    private void renderCooldownForStack(ItemStack stack, int x, int y) {
        long lastThrowTime = stack.hasTagCompound() ? stack.getTagCompound().getLong("LastThrowTime") : 0;
        if (lastThrowTime == 0) return;
        
        long currentTime = mc.world.getTotalWorldTime();
        long elapsed = currentTime - lastThrowTime;
        long maxCooldown = 100;
        
        if (elapsed >= maxCooldown) return; // Cooldown finished, hide it to reduce clutter
        
        float progress = (float)elapsed / (float)maxCooldown;
        
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        
        RenderHelper.enableGUIStandardItemLighting();
        ItemStack renderStack = stack.copy();
        if (renderStack.hasTagCompound() && renderStack.getTagCompound().hasKey("LastThrowTime")) {
            renderStack.getTagCompound().removeTag("LastThrowTime");
        }
        mc.getRenderItem().renderItemAndEffectIntoGUI(renderStack, x, y);
        RenderHelper.disableStandardItemLighting();
        
        // Draw cooldown overlay
        GlStateManager.disableDepth();
        GlStateManager.disableTexture2D();
        
        int height = Math.round(16.0F * (1.0F - progress));
        int yOffset = 16 - height;
        
        net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder bufferbuilder = tessellator.getBuffer();
        
        GlStateManager.color(0.0F, 0.0F, 0.0F, 0.7F);
        
        bufferbuilder.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION);
        bufferbuilder.pos((double)x, (double)(y + yOffset + height), 0.0D).endVertex();
        bufferbuilder.pos((double)(x + 16), (double)(y + yOffset + height), 0.0D).endVertex();
        bufferbuilder.pos((double)(x + 16), (double)(y + yOffset), 0.0D).endVertex();
        bufferbuilder.pos((double)x, (double)(y + yOffset), 0.0D).endVertex();
        tessellator.draw();
        
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F); // RESET GLOBAL COLOR
        
        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
