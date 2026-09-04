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
            GuiButton guideBtn = new GuiButton(9999, 6, 6, 84, 16, "LW Guide") {
                private final com.x4yi.x4ui.client.gui.component.GuiButton x4Btn = new com.x4yi.x4ui.client.gui.component.GuiButton(0, 0, 84, 16, "LW Guide", () -> {});
                @Override
                public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
                    if (!this.visible) return;
                    x4Btn.setX(this.x);
                    x4Btn.setY(this.y);
                    x4Btn.setWidth(this.width);
                    x4Btn.setHeight(this.height);
                    x4Btn.tick(0f);
                    x4Btn.render(mouseX, mouseY, partialTicks);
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