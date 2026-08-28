package com.x4yi.lethalweaponry.client.gui;
import com.x4yi.x4ui.client.gui.base.GuiBaseScreen;
import com.x4yi.x4ui.client.gui.component.GuiButton;
import com.x4yi.x4ui.client.gui.component.GuiMarkdown;
import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.lethalweaponry.config.ConfigManager;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import org.lwjgl.input.Keyboard;
import java.io.IOException;
public class CompatWarningOverlay extends GuiBaseScreen {
    private static final ResourceLocation FLAG_US = new ResourceLocation("lethalweaponry", "textures/gui/flag_us.png");
    private static final ResourceLocation FLAG_ES = new ResourceLocation("lethalweaponry", "textures/gui/flag_mx.png");
    private String currentLanguage = "en";
    private GuiButton btnOk;
    private GuiButton btnExit;
    private String markdownText = "";
    public CompatWarningOverlay(GuiScreen parent) {
        super(parent, "LethalWeaponry Compat");
    }
    @Override
    protected void initComponents() {
        components.clear();
        currentLanguage = ClientConfig.language;
        if (currentLanguage == null || (!currentLanguage.equals("es") && !currentLanguage.equals("en"))) {
            currentLanguage = mc.getLanguageManager().getCurrentLanguage().getLanguageCode().startsWith("es") ? "es" : "en";
            ClientConfig.language = currentLanguage;
        }
        buildMarkdownText();
        int maxW = 380 - 24;
        GuiMarkdown markdownPanel = new GuiMarkdown(width / 2 - 380 / 2 + 10, height / 2 - 200 / 2 + 34, maxW, markdownText);
        addComponent(markdownPanel);
        int boxW = 380;
        int boxH = 200;
        int x1 = width / 2 - boxW / 2;
        int y1 = height / 2 - boxH / 2;
        int x2 = x1 + boxW;
        int y2 = y1 + boxH;
        int btnY1 = y2 - 34;
        int btnH = 24;
        String hideText = currentLanguage.equals("es") ? "No volver a mostrar" : "Don't show again";
        String okText = currentLanguage.equals("es") ? "Aceptar" : "OK";
        btnOk = new GuiButton(x2 - 212, btnY1, 128, btnH, hideText, () -> {
            ClientConfig.showCompatWarning = false;
            ConfigManager.save();
            closeScreen();
        });
        btnOk.setBgColor(0xFF16161E);
        btnOk.setHoverBgColor(0xFFE53935);
        btnExit = new GuiButton(x2 - 78, btnY1, 68, btnH, okText, this::closeScreen);
        btnExit.setBgColor(0xFF16161E);
        btnExit.setHoverBgColor(0xFF00C853);
        addComponent(btnOk);
        addComponent(btnExit);
    }
    private void buildMarkdownText() {
        StringBuilder sb = new StringBuilder();
        if (currentLanguage.equals("es")) {
            sb.append("# Compatibilidad de Mods\n\n");
        } else {
            sb.append("# Mod Compatibility\n\n");
        }
        if (Loader.isModLoaded("bettercombatmod")) {
            sb.append(String.join("\n", loadLocalizedLines(currentLanguage, "/assets/lethalweaponry/compat/bettercombatmod.md")));
            sb.append("\n\n");
        }
        if (Loader.isModLoaded("srparasites")) {
            sb.append(String.join("\n", loadLocalizedLines(currentLanguage, "/assets/lethalweaponry/compat/srparasites.md")));
            sb.append("\n\n");
        }
        markdownText = sb.toString();
    }
    private java.util.List<String> loadLocalizedLines(String lang, String path) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        String body = readPopupBody(path);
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
    private String readPopupBody(String path) {
        java.io.InputStream in = CompatWarningOverlay.class.getResourceAsStream(path);
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(in, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (IOException ignored) {
            return "";
        }
        return sb.toString();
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
        drawRect(x1 - 2, y1 - 2, x2 + 2, y2 + 2, 0x55000000);
        drawRect(x1, y1, x2, y2, 0xFF0B0B0D);
        drawRect(x1, y1, x2, y1 + 24, 0xFF08080A);
        drawRect(x1, y1 + 23, x2, y1 + 24, 0xFF222228);
        String title = currentLanguage.equals("es") ? "Aviso de Compatibilidad" : "Compatibility Notice";
        fontRenderer.drawString(title, x1 + 8, y1 + 8, 0xFFFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
        int flagX = x1 + 10;
        int flagY = y2 + 4;
        int flagSize = 16;
        boolean flagHovered = mouseX >= flagX && mouseX <= flagX + 22 && mouseY >= flagY && mouseY <= flagY + flagSize;
        ResourceLocation flagTex = currentLanguage.equals("es") ? FLAG_ES : FLAG_US;
        mc.getTextureManager().bindTexture(flagTex);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        drawModalRectWithCustomSizedTexture(flagX, flagY, 0, 0, 22, flagSize, 32, 22);
        String langLabel = currentLanguage.equals("es") ? "ES" : "EN";
        fontRenderer.drawString(langLabel, flagX + 26, flagY + 4, flagHovered ? 0xFFFFFFFF : 0xFF888892);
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
        int flagX = x1 + 10;
        int flagY = y2 + 4;
        int flagSize = 16;
        if (mouseX >= flagX && mouseX <= flagX + 22 + 30 && mouseY >= flagY && mouseY <= flagY + flagSize) {
            toggleLanguage();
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
        buildMarkdownText();
        initComponents();
    }
    private boolean isWithin(int mouseX, int mouseY, int x1, int y1, int x2, int y2) {
        return mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
    }
    public static boolean hasCompatNotices() {
        return Loader.isModLoaded("bettercombatmod") || Loader.isModLoaded("srparasites");
    }
}