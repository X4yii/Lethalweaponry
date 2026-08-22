package com.x4yi.lethalweaponry.client.gui.overlay;
import com.x4yi.lethalweaponry.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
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
            renderCooldownForStack(main, cx + ClientConfig.hudChainBladeX, cy + ClientConfig.hudChainBladeY);
        }
        if (hasOff) {
            renderCooldownForStack(off, cx - ClientConfig.hudChainBladeX - 16, cy + ClientConfig.hudChainBladeY);
        }
    }
    private void renderCooldownForStack(ItemStack stack, int x, int y) {
        long lastThrowTime = stack.hasTagCompound() ? stack.getTagCompound().getLong("LastThrowTime") : 0;
        if (lastThrowTime == 0) return;
        long currentTime = mc.world.getTotalWorldTime();
        long elapsed = currentTime - lastThrowTime;
        long maxCooldown = 100;
        if (elapsed >= maxCooldown) return;
        float progress = (float)elapsed / (float)maxCooldown;
        renderCooldownUI(x, y, progress);
    }
    public static void renderDummyCooldown(int x, int y) {
        renderCooldownUI(x, y, 0.5f);
    }
    private static void renderCooldownUI(int x, int y, float progress) {
        net.minecraft.client.gui.Gui.drawRect(x, y, x + 16, y + 16, 0x88000000);
        int fillHeight = Math.round(14.0F * progress);
        int yOffset = 16 - 1 - fillHeight;
        net.minecraft.client.gui.Gui.drawRect(x + 1, y + yOffset, x + 15, y + 15, 0xAA00C853);
        net.minecraft.client.gui.Gui.drawRect(x, y, x + 16, y + 1, 0xFF222228);
        net.minecraft.client.gui.Gui.drawRect(x, y + 15, x + 16, y + 16, 0xFF222228);
        net.minecraft.client.gui.Gui.drawRect(x, y, x + 1, y + 16, 0xFF222228);
        net.minecraft.client.gui.Gui.drawRect(x + 15, y, x + 16, y + 16, 0xFF222228);
    }
}