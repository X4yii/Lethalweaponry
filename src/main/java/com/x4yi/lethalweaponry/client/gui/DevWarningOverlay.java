package com.x4yi.lethalweaponry.client.gui;
import com.x4yi.x4ui.client.gui.base.GuiBaseScreen;
import com.x4yi.x4ui.client.gui.component.GuiButton;
import com.x4yi.x4ui.client.gui.component.GuiMarkdown;
import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.lethalweaponry.config.ConfigManager;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
public class DevWarningOverlay extends GuiBaseScreen {
    private static final String POPUP_MD_PATH = "/assets/lethalweaponry/dev/popup.md";
    private static final String ISSUES_URL = "https://github.com/X4yii/Lethalweaponry/issues";
    private static final ResourceLocation FLAG_US = new ResourceLocation("lethalweaponry", "textures/gui/flag_us.png");
    private static final ResourceLocation FLAG_ES = new ResourceLocation("lethalweaponry", "textures/gui/flag_mx.png");
    private final List<String> contentLines = new ArrayList<>();
    private String currentLanguage = "en";
    private GuiButton btnOk;
    private GuiButton btnExit;
    private GuiMarkdown markdownPanel;
    public DevWarningOverlay(GuiScreen parent) {
        super(parent, "LethalWeaponry");
    }
    @Override
    protected void initComponents() {
        components.clear();
        currentLanguage = ClientConfig.language;
        if (currentLanguage == null || (!currentLanguage.equals("es") && !currentLanguage.equals("en"))) {
            currentLanguage = mc.getLanguageManager().getCurrentLanguage().getLanguageCode().startsWith("es") ? "es" : "en";
            ClientConfig.language = currentLanguage;
        }
        contentLines.clear();
        contentLines.addAll(loadLocalizedLines(currentLanguage));
        int boxW = 380;
        int boxH = 200;
        int x1 = width / 2 - boxW / 2;
        int y1 = height / 2 - boxH / 2 + 10;
        
        com.x4yi.x4ui.client.gui.component.GuiPanel windowPanel = new com.x4yi.x4ui.client.gui.component.GuiPanel(x1, y1, boxW, boxH) {
            @Override
            protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX - 2, absY - 2, absX + width + 2, absY + height + 2, 0x55000000);
                drawRect(absX, absY, absX + width, absY + height, 0xFF0B0B0D);
                drawRect(absX, absY, absX + width, absY + 24, 0xFF08080A);
                drawRect(absX, absY + 23, absX + width, absY + 24, 0xFF222228);
                String title = currentLanguage.equals("es") ? "Aviso de desarrollo" : "Development Notice";
                drawString(title, absX + 8, absY + 8, 0xFFFFFFFF);
            }
        };
        addComponent(windowPanel);
        
        int maxW = boxW - 24;
        String fullText = String.join("\n", contentLines);
        markdownPanel = new GuiMarkdown(10, 34, maxW, fullText);
        windowPanel.addChild(markdownPanel);
        
        int x2 = x1 + boxW;
        int y2 = y1 + boxH;
        int btnY1 = boxH - 34;
        int btnH = 24;
        String hideText = currentLanguage.equals("es") ? "No volver a mostrar" : "Don't show again";
        String okText = currentLanguage.equals("es") ? "Aceptar" : "OK";
        btnOk = new GuiButton(boxW - 212, btnY1, 128, btnH, hideText, () -> {
            ClientConfig.showDevWarning = false;
            ConfigManager.save();
            closeScreen();
        });
        btnExit = new GuiButton(boxW - 78, btnY1, 68, btnH, okText, this::closeScreen);
        windowPanel.addChild(btnOk);
        windowPanel.addChild(btnExit);
        
        com.x4yi.x4ui.client.gui.component.GuiComponent flagSelector = new com.x4yi.x4ui.client.gui.component.GuiComponent(x1 + 10, y2 + 4, 52, 16) {
            @Override
            protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                ResourceLocation flagTex = currentLanguage.equals("es") ? FLAG_ES : FLAG_US;
                String langLabel = currentLanguage.equals("es") ? "ES" : "EN";
                
                com.x4yi.x4ui.client.gui.component.GuiImage flagImg = new com.x4yi.x4ui.client.gui.component.GuiImage(getAbsoluteX(), getAbsoluteY(), 22, 16);
                flagImg.setResource(flagTex);
                flagImg.render(mouseX, mouseY, partialTicks);
                
                drawString(langLabel, getAbsoluteX() + 26, getAbsoluteY() + 4, hovered ? 0xFFFFFFFF : 0xFF888892);
            }
            
            @Override
            public boolean onMouseClick(int mouseX, int mouseY, int mouseButton) {
                if (isMouseOver(mouseX, mouseY)) {
                    toggleLanguage();
                    return true;
                }
                return false;
            }
        };
        addComponent(flagSelector);

    }
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (parentScreen != null) {
            if (parentScreen.mc == null || parentScreen.width != this.width || parentScreen.height != this.height) {
                parentScreen.setWorldAndResolution(this.mc, this.width, this.height);
            }
            parentScreen.drawScreen(mouseX, mouseY, partialTicks);
        }
        drawRect(0, 0, width, height, 0x88000000);
        updateAnimation();
        int boxW = 380;
        int boxH = 200;
        int x1 = width / 2 - boxW / 2;
        int y1 = height / 2 - boxH / 2 + 10;
        int x2 = x1 + boxW;
        int y2 = y1 + boxH;

        int linkY = y2 - 54;
        boolean linkHovered = mouseX >= x1 + 10 && mouseX <= x2 - 10 && mouseY >= linkY && mouseY <= linkY + 10;
        String linkText = "GitHub Issues: " + ISSUES_URL;
        fontRenderer.drawString(linkText, x1 + 10, linkY, linkHovered ? 0xFF4FC3F7 : 0xFF90CAF9);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        int boxW = 380;
        int boxH = 200;
        int x1 = width / 2 - boxW / 2;
        int y1 = height / 2 - boxH / 2 + 10;
        int x2 = x1 + boxW;
        int y2 = y1 + boxH;
        int linkY = y2 - 54;
        if (mouseX >= x1 + 10 && mouseX <= x2 - 10 && mouseY >= linkY && mouseY <= linkY + 10) {
            openBrowser(ISSUES_URL);
            return;
        }
        
        int flagX = x1 + 10;
        int flagY = y2 + 4;
        if (mouseX >= flagX && mouseX <= flagX + 52 && mouseY >= flagY && mouseY <= flagY + 16) {
            return;
        }
        if (!isWithin(mouseX, mouseY, x1, y1, x2, y2)) {
            closeScreen();
        }
    }
    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            closeScreen();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }
    @Override
    public void closeScreen() {
        mc.displayGuiScreen(parentScreen);
    }
    private void toggleLanguage() {
        currentLanguage = currentLanguage.equals("es") ? "en" : "es";
        ClientConfig.language = currentLanguage;
        ConfigManager.save();
        contentLines.clear();
        contentLines.addAll(loadLocalizedLines(currentLanguage));
        String fullText = String.join("\n", contentLines);
        if (markdownPanel != null) {
            markdownPanel.setText(fullText);
        }
        btnOk.setText(currentLanguage.equals("es") ? "No volver a mostrar" : "Don't show again");
        btnExit.setText(currentLanguage.equals("es") ? "Aceptar" : "OK");
    }
    private boolean isWithin(int mouseX, int mouseY, int x1, int y1, int x2, int y2) {
        return mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
    }
    private List<String> loadLocalizedLines(String lang) {
        List<String> lines = new ArrayList<>();
        String body = readPopupBody();
        if (body.isEmpty()) return lines;
        String startTag = "[" + lang.toUpperCase() + "]";
        String endTag = "[/" + lang.toUpperCase() + "]";
        if (body.contains(startTag) && body.contains(endTag)) {
            int startIdx = body.indexOf(startTag) + startTag.length();
            int endIdx = body.indexOf(endTag);
            if (endIdx > startIdx) {
                body = body.substring(startIdx, endIdx);
            }
        }
        String[] split = body.split("\\r?\\n");
        for (String s : split) {
            lines.add(s);
        }
        return lines;
    }
    private String readPopupBody() {
        InputStream in = DevWarningOverlay.class.getResourceAsStream(POPUP_MD_PATH);
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (IOException ignored) {
            return "";
        }
        return sb.toString();
    }
    private void openBrowser(String url) {
        new Thread(() -> {
            try {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
            } catch (Exception ignored) {
            }
        }).start();
    }
}