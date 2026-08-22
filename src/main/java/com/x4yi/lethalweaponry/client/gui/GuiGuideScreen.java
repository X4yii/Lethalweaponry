package com.x4yi.lethalweaponry.client.gui;
import com.x4yi.x4ui.client.gui.base.GuiBaseScreen;
import com.x4yi.x4ui.client.gui.component.GuiButton;
import com.x4yi.x4ui.client.gui.component.GuiMarkdown;
import com.x4yi.x4ui.client.gui.component.GuiPanel;
import com.x4yi.x4ui.client.gui.component.GuiScrollPanel;
import com.x4yi.x4ui.client.gui.component.layout.FlexDirection;
import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.lethalweaponry.config.ConfigManager;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
public class GuiGuideScreen extends GuiBaseScreen {
    private enum GuideSection {
        WARHAMMER("WarHammer", "warhammer"),
        KATANA("Katana", "katana"),
        SCYTHE("Scythe", "scythe"),
        CHAINBLADE("Chain Blade", "chainblade"),
        CONFIGURATION("Configuration", "configuration"),
        ENCHANTS("Enchantments", "enchants");
        public final String displayName;
        public final String fileId;
        GuideSection(String displayName, String fileId) {
            this.displayName = displayName;
            this.fileId = fileId;
        }
    }
    private static final ResourceLocation FLAG_US = new ResourceLocation("lethalweaponry", "textures/gui/flag_us.png");
    private static final ResourceLocation FLAG_MX = new ResourceLocation("lethalweaponry", "textures/gui/flag_mx.png");
    private float langPillProgress = 0f;
    private GuideSection currentSection = GuideSection.WARHAMMER;
    private final Map<GuideSection, String> cachedMarkdown = new HashMap<>();
    private GuiScrollPanel contentScroll;
    
    public GuiGuideScreen(GuiScreen parent) {
        super(parent, "LethalWeaponry - Guide");
    }
    private void playClickSound() {
        mc.getSoundHandler().playSound(
            net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(
                net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F
            )
        );
    }
    private String getSectionText(GuideSection section) {
        if (cachedMarkdown.containsKey(section)) {
            return cachedMarkdown.get(section);
        }
        String lang = ClientConfig.language.toUpperCase();
        String path = "assets/lethalweaponry/guide/" + section.fileId + ".md";
        try {
            InputStream stream = getClass().getClassLoader().getResourceAsStream(path);
            if (stream != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();
                String body = sb.toString();
                String startTag = "[" + lang + "]";
                String endTag = "[/" + lang + "]";
                if (body.contains(startTag) && body.contains(endTag)) {
                    int startIdx = body.indexOf(startTag) + startTag.length();
                    int endIdx = body.indexOf(endTag);
                    if (endIdx > startIdx) {
                        body = body.substring(startIdx, endIdx);
                    }
                } else if (body.contains("[EN]") && body.contains("[/EN]")) {
                     int startIdx = body.indexOf("[EN]") + 4;
                     int endIdx = body.indexOf("[/EN]");
                     if (endIdx > startIdx) {
                         body = body.substring(startIdx, endIdx);
                     }
                }
                cachedMarkdown.put(section, body);
                return body;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Error loading guide for " + section.displayName;
    }
    @Override
    protected void drawTitle() {
    }
    @Override
    protected void initComponents() {
        components.clear();
        if (rootPanel != null) rootPanel.clearChildren();
        int totalWidth = 520;
        int totalHeight = 320;
        int startX = width / 2 - totalWidth / 2;
        int startY = height / 2 - totalHeight / 2;
        int headerHeight = 22;
        int footerHeight = 26;
        int sidebarWidth = 140;
        int panelWidth = totalWidth - sidebarWidth;
        int panelHeight = totalHeight - headerHeight - footerHeight;


        GuiButton langPill = new GuiButton(startX + totalWidth - 35, startY - 22, 35, 22, "", () -> {
            playClickSound();
            ClientConfig.language = ClientConfig.language.equals("es") ? "en" : "es";
            try { ConfigManager.save(); } catch (Exception ignored) {}
            cachedMarkdown.clear();
            initComponents();
        }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFF2C2C36 : 0xFF1E1E24);
                drawBorder(absX, absY, absX + width, absY + height, 0xFF101014);
                boolean isES = ClientConfig.language.equals("es");
                mc.getTextureManager().bindTexture(isES ? FLAG_MX : FLAG_US);
                GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                drawModalRectWithCustomSizedTexture(absX + 3, absY + 4, 0, 0, 29, 14, 32, 22);
            }
        };
        rootPanel.addChild(langPill);
        GuiPanel windowPanel = new GuiPanel(startX, startY, totalWidth, totalHeight) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, 0xFF0E0E12);
                drawBorder(absX, absY, absX + width, absY + height, 0xFF000000);
                drawBorder(absX + 1, absY + 1, absX + width - 1, absY + height - 1, 0xFF1C1C24);
                drawRect(absX + sidebarWidth - 1, absY, absX + sidebarWidth, absY + height, 0xFF000000);
                mc.fontRenderer.drawString("LethalWeaponry", absX + sidebarWidth + 10, absY + 8, 0xFF555566);
            }
        };
        rootPanel.addChild(windowPanel);
        GuiButton closeBtn = new GuiButton(totalWidth - 18, 4, 12, 12, "x", () -> {
            playClickSound();
            closeScreen();
        }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                mc.fontRenderer.drawString(getText(), getAbsoluteX() + 4, getAbsoluteY() + 2, hovered ? 0xFFFF3333 : 0xFF555566);
            }
        };
        windowPanel.addChild(closeBtn);
        int btnY = totalHeight - footerHeight + 4;
        GuiButton configBtn = new GuiButton(sidebarWidth + 10, btnY, 70, 18, "Config", () -> { playClickSound(); mc.displayGuiScreen(new GuiConfigScreen(parentScreen)); }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX(); int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFF1A1A24 : 0xFF111116);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFF444455 : 0xFF000000);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFF90CAF9 : 0xFF555566);
            }
        };
        windowPanel.addChild(configBtn);
        GuiButton changelogBtn = new GuiButton(sidebarWidth + 90, btnY, 70, 18, "Changelog", () -> { playClickSound(); mc.displayGuiScreen(new GuiChangelogScreen(parentScreen)); }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX(); int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFF1A1A24 : 0xFF111116);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFF444455 : 0xFF000000);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFFB580D8 : 0xFF555566);
            }
        };
        windowPanel.addChild(changelogBtn);
        GuiPanel sidebarPanel = new GuiPanel(0, 30, sidebarWidth, totalHeight - 30);
        sidebarPanel.setFlexDirection(FlexDirection.VERTICAL);
        sidebarPanel.setGap(0);
        windowPanel.addChild(sidebarPanel);
        for (GuideSection section : GuideSection.values()) {
            boolean active = section == currentSection;
            GuiButton tabBtn = new GuiButton(0, 0, sidebarWidth, 26, section.displayName, () -> {
                if (!active) {
                    playClickSound();

                    currentSection = section;
                    initComponents();
                }
            }) {
                @Override
                protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                    int absX = getAbsoluteX();
                    int absY = getAbsoluteY();
                    boolean hovered = isMouseOver(mouseX, mouseY);
                    if (active) {
                        drawRect(absX, absY, absX + width - 1, absY + height, 0xFF18181E);
                        drawRect(absX + width - 3, absY, absX + width - 1, absY + height, 0xFFE91E63);
                        drawString(getText(), absX + 16, absY + 9, 0xFFE0E0E6);
                    } else {
                        if (hovered) {
                            drawRect(absX, absY, absX + width - 1, absY + height, 0xFF111115);
                            drawRect(absX + width - 3, absY, absX + width - 1, absY + height, 0xFF555566);
                        }
                        drawString(getText(), absX + 16, absY + 9, hovered ? 0xFFCCCCCC : 0xFF555566);
                    }
                }
            };
            sidebarPanel.addChild(tabBtn);
        }
        contentScroll = new GuiScrollPanel(sidebarWidth, headerHeight, panelWidth, panelHeight);
        windowPanel.addChild(contentScroll);
        String text = getSectionText(currentSection);
        GuiMarkdown md = new GuiMarkdown(15, 10, panelWidth - 30, text);
        md.textColor = 0xFFCCCCCC;
        md.colorH1 = 0xFFFF4444;
        md.colorH2 = 0xFFFFAA00;
        md.colorH3 = 0xFF55FF55;
        md.onLinkClicked = (target) -> {
            if (target.startsWith("#")) {
                int anchorY = md.getAnchorY(target.substring(1));
                contentScroll.setTargetScrollY(anchorY);
            }
        };
        GuiPanel mdWrap = new GuiPanel(0, 0, panelWidth, panelHeight) {
            @Override
            public void update() {
                super.update();
                this.height = md.getHeight() + 20;
            }
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawPaperNoise(absX, absY, panelWidth, this.getHeight());
            }
        };
        mdWrap.setFlexDirection(FlexDirection.ABSOLUTE);
        mdWrap.addChild(md);
        contentScroll.addChild(mdWrap);
    }
    private void drawBorder(int left, int top, int right, int bottom, int color) {
        drawRect(left, top, right, top + 1, color);
        drawRect(left, bottom - 1, right, bottom, color);
        drawRect(left, top + 1, left + 1, bottom - 1, color);
        drawRect(right - 1, top + 1, right, bottom - 1, color);
    }
    
    private void drawPaperNoise(int x, int y, int width, int height) {
        com.x4yi.lethalweaponry.client.shader.ShaderHelper.init();
        if (com.x4yi.lethalweaponry.client.shader.ShaderHelper.paperNoiseProgram != 0) {
            int prog = com.x4yi.lethalweaponry.client.shader.ShaderHelper.paperNoiseProgram;
            com.x4yi.lethalweaponry.client.shader.ShaderHelper.useShader(prog);
            
            int timeLoc = net.minecraft.client.renderer.OpenGlHelper.glGetUniformLocation(prog, "time");
            int resLoc = net.minecraft.client.renderer.OpenGlHelper.glGetUniformLocation(prog, "resolution");
            int offsetLoc = net.minecraft.client.renderer.OpenGlHelper.glGetUniformLocation(prog, "offset");
            int scaleLoc = net.minecraft.client.renderer.OpenGlHelper.glGetUniformLocation(prog, "scale");
            
            long time = System.currentTimeMillis() % 1000000L;
            org.lwjgl.opengl.ARBShaderObjects.glUniform1fARB(timeLoc, time / 1000.0f);
            org.lwjgl.opengl.ARBShaderObjects.glUniform2fARB(resLoc, mc.displayWidth, mc.displayHeight);
            
            // Adjust offset to stay consistent as the panel scrolls
            float scrollOffset = contentScroll != null ? contentScroll.getScrollY() : 0;
            org.lwjgl.opengl.ARBShaderObjects.glUniform2fARB(offsetLoc, 0, scrollOffset * 2.0f);
            org.lwjgl.opengl.ARBShaderObjects.glUniform1fARB(scaleLoc, 1.0f);
            
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            
            net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
            net.minecraft.client.renderer.BufferBuilder buffer = tessellator.getBuffer();
            buffer.begin(org.lwjgl.opengl.GL11.GL_QUADS, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
            buffer.pos(x, y + height, 0).tex(0, 1).endVertex();
            buffer.pos(x + width, y + height, 0).tex(1, 1).endVertex();
            buffer.pos(x + width, y, 0).tex(1, 0).endVertex();
            buffer.pos(x, y, 0).tex(0, 0).endVertex();
            tessellator.draw();
            
            com.x4yi.lethalweaponry.client.shader.ShaderHelper.releaseShader();
        }
    }
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        updateAnimation();
        
        GlStateManager.pushMatrix();
        if (animationProgress < 1.0f) {
            float scale = 0.9f + (0.1f * animationProgress);
            GlStateManager.translate(width / 2.0f, height / 2.0f, 0);
            GlStateManager.scale(scale, scale, 1.0f);
            GlStateManager.translate(-width / 2.0f, -height / 2.0f, 0);
        }
        
        super.drawScreen(mouseX, mouseY, partialTicks);
        
        GlStateManager.popMatrix();
    }
    
    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
    }
}