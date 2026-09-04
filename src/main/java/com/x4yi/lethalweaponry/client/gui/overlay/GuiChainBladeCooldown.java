package com.x4yi.lethalweaponry.client.gui.overlay;

import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.x4ui.client.gui.component.GuiComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GuiChainBladeCooldown {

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
            renderCooldownForStack(main, cx + ClientConfig.hudChainBladeX, cy + ClientConfig.hudChainBladeY, event.getPartialTicks());
        }
        if (hasOff) {
            renderCooldownForStack(off, cx - ClientConfig.hudChainBladeX - 16, cy + ClientConfig.hudChainBladeY, event.getPartialTicks());
        }
    }

    private void renderCooldownForStack(ItemStack stack, int x, int y, float partialTicks) {
        long lastThrowTime = stack.hasTagCompound() ? stack.getTagCompound().getLong("LastThrowTime") : 0;
        if (lastThrowTime == 0) return;
        
        long currentTime = mc.world.getTotalWorldTime();
        long elapsed = currentTime - lastThrowTime;
        long maxCooldown = 100;
        
        if (elapsed >= maxCooldown) return;
        float progress = (float)elapsed / (float)maxCooldown;
        renderCooldownUI(x, y, progress, partialTicks);
    }

    public static void renderDummyCooldown(int x, int y) {
        new GuiChainBladeCooldown().renderCooldownUI(x, y, 0.5f, 0f);
    }

    private void renderCooldownUI(int x, int y, float progress, float partialTicks) {
        GuiComponent bar = new GuiComponent(x, y, 16, 16) {
            @Override
            protected void renderSelf(int mouseX, int mouseY, float pt) {
                drawRect(this.x, this.y, this.x + this.width, this.y + this.height, 0x88000000);
                
                int fillHeight = Math.round(14.0F * progress);
                int yOffset = this.height - 1 - fillHeight;
                drawRect(this.x + 1, this.y + yOffset, this.x + 15, this.y + 15, 0xAA00C853);
                
                drawRect(this.x, this.y, this.x + this.width, this.y + 1, 0xFF222228);
                drawRect(this.x, this.y + 15, this.x + this.width, this.y + 16, 0xFF222228);
                drawRect(this.x, this.y, this.x + 1, this.y + 16, 0xFF222228);
                drawRect(this.x + 15, this.y, this.x + this.width, this.y + 16, 0xFF222228);
            }
        };
        bar.render(0, 0, partialTicks);
    }
}