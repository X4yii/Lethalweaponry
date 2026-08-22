package com.x4yi.lethalweaponry.client.gui;
import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.lethalweaponry.config.ConfigManager;
import com.x4yi.lethalweaponry.client.gui.overlay.GuiChainBladeCooldown;
import com.x4yi.lethalweaponry.client.gui.overlay.GuiSkillOverlay;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import java.io.IOException;
public class GuiHUDEditor extends GuiScreen {
    private int draggingElement = -1;
    private int selectedElement = -1;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    private boolean snapToGrid = false;
    private GuiButton btnReset;
    private GuiButton btnSnap;
    @Override
    public void initGui() {
        super.initGui();
        int sbWidth = 120;
        int sbLeft = this.width - sbWidth;
        btnReset = new GuiButton(0, sbLeft + 10, 40, 100, 20, "Reset Positions");
        btnSnap = new GuiButton(1, sbLeft + 10, 65, 100, 20, "Snap to Grid: OFF");
        this.buttonList.add(btnReset);
        this.buttonList.add(btnSnap);
    }
    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            ClientConfig.hudChainBladeX = 25;
            ClientConfig.hudChainBladeY = -15;
            ClientConfig.hudBloodPactX = -25;
            ClientConfig.hudBloodPactY = -15;
            ClientConfig.hudWarHammerX = 50;
            ClientConfig.hudWarHammerY = 50;
            ClientConfig.hudScytheX = 0;
            ClientConfig.hudScytheY = 50;
        } else if (button.id == 1) {
            snapToGrid = !snapToGrid;
            btnSnap.displayString = "Snap to Grid: " + (snapToGrid ? "ON" : "OFF");
        }
    }
    private int getGridVal(int val) {
        if (!snapToGrid) return val;
        return Math.round(val / 10.0f) * 10;
    }
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        ScaledResolution res = new ScaledResolution(mc);
        int cx = res.getScaledWidth() / 2;
        int cy = res.getScaledHeight() / 2;
        if (org.lwjgl.input.Mouse.isButtonDown(0) && draggingElement != -1) {
            if (draggingElement == 0) {
                ClientConfig.hudChainBladeX = getGridVal(mouseX - cx - dragOffsetX);
                ClientConfig.hudChainBladeY = getGridVal(mouseY - cy - dragOffsetY);
            } else if (draggingElement == 1) {
                ClientConfig.hudChainBladeX = getGridVal(cx - mouseX - dragOffsetX);
                ClientConfig.hudChainBladeY = getGridVal(mouseY - cy - dragOffsetY);
            } else if (draggingElement == 2) {
                ClientConfig.hudBloodPactX = getGridVal(mouseX - cx - dragOffsetX);
                ClientConfig.hudBloodPactY = getGridVal(mouseY - cy - dragOffsetY);
            } else if (draggingElement == 3) {
                ClientConfig.hudWarHammerX = getGridVal(mouseX - cx - dragOffsetX);
                ClientConfig.hudWarHammerY = getGridVal(mouseY - cy - dragOffsetY);
            } else if (draggingElement == 4) {
                ClientConfig.hudScytheX = getGridVal(mouseX - cx - dragOffsetX);
                ClientConfig.hudScytheY = getGridVal(mouseY - cy - dragOffsetY);
            }
        }
        boolean showPreview = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
        drawRect(cx - 1, cy - 5, cx + 2, cy + 6, 0x88FFFFFF);
        drawRect(cx - 5, cy - 1, cx + 6, cy + 2, 0x88FFFFFF);
        int sbWidth = 120;
        int sbLeft = this.width - sbWidth;
        drawRect(sbLeft, 0, this.width, this.height, 0xAA000000);
        drawRect(sbLeft - 2, 0, sbLeft, this.height, 0xFF444444);
        this.fontRenderer.drawStringWithShadow("HUD Editor", sbLeft + 10, 10, 0xFFFFFF);
        this.fontRenderer.drawStringWithShadow("Hold SHIFT to Preview", sbLeft + 10, 25, 0xAAAAAA);
        String selName = "None";
        String selCoords = "";
        int cbMainX = cx + ClientConfig.hudChainBladeX;
        int cbMainY = cy + ClientConfig.hudChainBladeY;
        if (showPreview) {
            GuiChainBladeCooldown.renderDummyCooldown(cbMainX, cbMainY);
        } else {
            drawRect(cbMainX, cbMainY, cbMainX + 16, cbMainY + 16, selectedElement == 0 ? 0xAA00FF00 : 0xAA00AAFF);
            this.fontRenderer.drawStringWithShadow("CB(R)", cbMainX, cbMainY - 10, 0xFFFFFF);
        }
        if (selectedElement == 0 || draggingElement == 0) { selName = "ChainBlade (R)"; selCoords = ClientConfig.hudChainBladeX + ", " + ClientConfig.hudChainBladeY; }
        int cbOffX = cx - ClientConfig.hudChainBladeX - 16;
        int cbOffY = cy + ClientConfig.hudChainBladeY;
        if (showPreview) {
            GuiChainBladeCooldown.renderDummyCooldown(cbOffX, cbOffY);
        } else {
            drawRect(cbOffX, cbOffY, cbOffX + 16, cbOffY + 16, selectedElement == 1 ? 0xAA00FF00 : 0xAA00AAFF);
            this.fontRenderer.drawStringWithShadow("CB(L)", cbOffX, cbOffY - 10, 0xFFFFFF);
        }
        if (selectedElement == 1 || draggingElement == 1) { selName = "ChainBlade (L)"; selCoords = ClientConfig.hudChainBladeX + ", " + ClientConfig.hudChainBladeY + " (Mirror)"; }
        int bpX = cx + ClientConfig.hudBloodPactX;
        int bpY = cy + ClientConfig.hudBloodPactY;
        if (showPreview) {
            GuiSkillOverlay.renderDummyBloodPact(bpX, bpY);
        } else {
            drawRect(bpX, bpY, bpX + 16, bpY + 16, selectedElement == 2 ? 0xAA00FF00 : 0xAAAA0000);
            this.fontRenderer.drawStringWithShadow("Pact", bpX, bpY - 10, 0xFFFFFF);
        }
        if (selectedElement == 2 || draggingElement == 2) { selName = "Blood Pact"; selCoords = ClientConfig.hudBloodPactX + ", " + ClientConfig.hudBloodPactY; }
        int whX = cx + ClientConfig.hudWarHammerX;
        int whY = cy + ClientConfig.hudWarHammerY;
        if (showPreview) {
            GuiSkillOverlay.renderDummyWarhammer(whX, whY);
        } else {
            drawRect(whX, whY, whX + 52, whY + 24, selectedElement == 3 ? 0xAA00FF00 : 0xAAFFAA00);
            this.fontRenderer.drawStringWithShadow("WarHammer", whX, whY - 10, 0xFFFFFF);
        }
        if (selectedElement == 3 || draggingElement == 3) { selName = "WarHammer"; selCoords = ClientConfig.hudWarHammerX + ", " + ClientConfig.hudWarHammerY; }
        int scX = cx + ClientConfig.hudScytheX;
        int scY = cy + ClientConfig.hudScytheY;
        if (showPreview) {
            GuiSkillOverlay.renderDummyScytheEssence(scX, scY);
        } else {
            drawRect(scX, scY, scX + 8, scY + 30, selectedElement == 4 ? 0xAA00FF00 : 0xAA8A2BE2);
            this.fontRenderer.drawStringWithShadow("Scythe", scX, scY - 10, 0xFFFFFF);
        }
        if (selectedElement == 4 || draggingElement == 4) { selName = "Scythe Essence"; selCoords = ClientConfig.hudScytheX + ", " + ClientConfig.hudScytheY; }
        this.fontRenderer.drawStringWithShadow("Selected:", sbLeft + 10, 100, 0xAAAAAA);
        this.fontRenderer.drawStringWithShadow(selName, sbLeft + 10, 115, 0xFFFFFF);
        this.fontRenderer.drawStringWithShadow(selCoords, sbLeft + 10, 130, 0xFFFFAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton == 0) {
            ScaledResolution res = new ScaledResolution(mc);
            int cx = res.getScaledWidth() / 2;
            int cy = res.getScaledHeight() / 2;
            int cbMainX = cx + ClientConfig.hudChainBladeX;
            int cbMainY = cy + ClientConfig.hudChainBladeY;
            int cbOffX = cx - ClientConfig.hudChainBladeX - 16;
            int cbOffY = cy + ClientConfig.hudChainBladeY;
            int bpX = cx + ClientConfig.hudBloodPactX;
            int bpY = cy + ClientConfig.hudBloodPactY;
            int whX = cx + ClientConfig.hudWarHammerX;
            int whY = cy + ClientConfig.hudWarHammerY;
            int scX = cx + ClientConfig.hudScytheX;
            int scY = cy + ClientConfig.hudScytheY;
            if (mouseX >= cbMainX && mouseX <= cbMainX + 16 && mouseY >= cbMainY && mouseY <= cbMainY + 16) {
                draggingElement = 0; selectedElement = 0;
                dragOffsetX = mouseX - cbMainX; dragOffsetY = mouseY - cbMainY;
            } else if (mouseX >= cbOffX && mouseX <= cbOffX + 16 && mouseY >= cbOffY && mouseY <= cbOffY + 16) {
                draggingElement = 1; selectedElement = 1;
                dragOffsetX = cbOffX + 16 - mouseX; dragOffsetY = mouseY - cbOffY;
            } else if (mouseX >= bpX && mouseX <= bpX + 16 && mouseY >= bpY && mouseY <= bpY + 16) {
                draggingElement = 2; selectedElement = 2;
                dragOffsetX = mouseX - bpX; dragOffsetY = mouseY - bpY;
            } else if (mouseX >= whX && mouseX <= whX + 52 && mouseY >= whY && mouseY <= whY + 24) {
                draggingElement = 3; selectedElement = 3;
                dragOffsetX = mouseX - whX; dragOffsetY = mouseY - whY;
            } else if (mouseX >= scX && mouseX <= scX + 8 && mouseY >= scY && mouseY <= scY + 30) {
                draggingElement = 4; selectedElement = 4;
                dragOffsetX = mouseX - scX; dragOffsetY = mouseY - scY;
            } else {
                int sbLeft = this.width - 120;
                if (mouseX < sbLeft) {
                    selectedElement = -1;
                }
            }
        }
    }
    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (state == 0) {
            draggingElement = -1;
        }
    }
    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        ConfigManager.save();
    }
}