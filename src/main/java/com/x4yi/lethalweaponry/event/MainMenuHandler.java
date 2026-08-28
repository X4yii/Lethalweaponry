package com.x4yi.lethalweaponry.event;
import com.x4yi.lethalweaponry.client.gui.DevWarningOverlay;
import com.x4yi.lethalweaponry.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public class MainMenuHandler {
    private boolean devWarningShownThisSession = false;
    private boolean compatWarningShownThisSession = false;
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() instanceof GuiMainMenu) {
            net.minecraft.client.gui.GuiScreen gui = event.getGui();
            boolean showCompat = ClientConfig.showCompatWarning && !compatWarningShownThisSession && com.x4yi.lethalweaponry.client.gui.CompatWarningOverlay.hasCompatNotices();
            if (showCompat) {
                compatWarningShownThisSession = true;
                gui = new com.x4yi.lethalweaponry.client.gui.CompatWarningOverlay(gui);
            }
            boolean showDev = ClientConfig.showDevWarning && !devWarningShownThisSession;
            if (showDev) {
                devWarningShownThisSession = true;
                gui = new DevWarningOverlay(gui);
            }
            if (gui != event.getGui()) {
                event.setGui(gui);
            }
        }
    }
    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.getGui() instanceof GuiMainMenu && ClientConfig.showGuideButton) {
            GuiButton guideBtn = new GuiButton(9999, 6, 6, 84, 16, "Guide") {
                @Override
                public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
                    if (!this.visible) return;
                    this.hovered = mouseX >= this.x && mouseY >= this.y
                            && mouseX < this.x + this.width && mouseY < this.y + this.height;
                    int bg     = this.hovered ? 0xEE16161E : 0xCC0B0B0D;
                    int border = this.hovered ? 0xFF00C853 : 0xFF2C2C36;
                    int accent = this.hovered ? 0xFF00E676 : 0xFF00A846;
                    int text   = this.hovered ? 0xFFFFFFFF : 0xFFE0E0E6;
                    GlStateManager.disableTexture2D();
                    drawRect(this.x - 1, this.y - 1, this.x + this.width + 1, this.y + this.height + 1, 0x66000000);
                    drawRect(this.x, this.y, this.x + this.width, this.y + this.height, bg);
                    drawRect(this.x, this.y, this.x + 2, this.y + this.height, accent);
                    drawRect(this.x, this.y, this.x + this.width, this.y + 1, border);
                    drawRect(this.x, this.y + this.height - 1, this.x + this.width, this.y + this.height, border);
                    drawRect(this.x, this.y, this.x + 1, this.y + this.height, border);
                    drawRect(this.x + this.width - 1, this.y, this.x + this.width, this.y + this.height, border);
                    GlStateManager.enableTexture2D();
                    mc.fontRenderer.drawString("\u00A7lLW", this.x + 7, this.y + 4, accent);
                    mc.fontRenderer.drawString("Guide", this.x + 30, this.y + 4, text);
                }
                @Override
                public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
                    if (super.mousePressed(mc, mouseX, mouseY)) {
                        mc.displayGuiScreen(new com.x4yi.lethalweaponry.client.gui.GuiGuideScreen(event.getGui()));
                        return true;
                    }
                    return false;
                }
            };
            event.getButtonList().add(guideBtn);
        }
    }
}