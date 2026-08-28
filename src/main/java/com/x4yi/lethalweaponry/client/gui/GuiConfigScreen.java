package com.x4yi.lethalweaponry.client.gui;
import com.x4yi.x4ui.client.gui.base.GuiBaseScreen;
import com.x4yi.x4ui.client.gui.component.*;
import com.x4yi.x4ui.client.gui.component.layout.FlexDirection;
import com.x4yi.lethalweaponry.config.*;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import java.util.ArrayList;
import java.util.List;
public class GuiConfigScreen extends GuiBaseScreen {
    private ConfigSection.Section currentSection = ConfigSection.Section.ITEMS;
    private final List<String> expandedSubSections = new ArrayList<>();
    private GuiScrollPanel contentScroll;
    private float savedScrollY = 0;
    private float savedTargetScrollY = 0;
    public String hoveredTooltip = null;
    private boolean resetConfirm = false;
    private net.minecraft.client.gui.GuiTextField searchBox;
    private boolean pendingStructureChange = false;
    private String searchQuery = "";
    private java.util.Map<String, Float> subSectionHeights = new java.util.HashMap<>();
    private java.util.Map<String, Float> targetSubSectionHeights = new java.util.HashMap<>();
    public GuiConfigScreen(GuiScreen parent) {
        super(parent, "LethalWeaponry - Configuration");
        ConfigSection.onStructureChanged = this::onStructureChanged;
        ConfigSection.buildSections();
    }
    private void onStructureChanged() {
        this.pendingStructureChange = true;
    }
    @Override
    protected void drawTitle() {
    }
    @Override
    protected void initComponents() {
        components.clear();
        if (rootPanel != null) rootPanel.clearChildren();
        int scale = mc.gameSettings.guiScale;
        int initialTotalWidth = 460;
        int initialTotalHeight = 240;
        if (scale == 0 || scale >= 4) {
            initialTotalWidth = width - 8;
            initialTotalHeight = height - 8;
        } else if (scale <= 3) {
            initialTotalWidth = width - 40;
            initialTotalHeight = height - 40;
        }
        final int totalWidth = Math.max(300, initialTotalWidth);
        final int totalHeight = Math.max(200, initialTotalHeight);
        final int startX = (width - totalWidth) / 2;
        final int startY = (height - totalHeight) / 2;
        int headerHeight = 22;
        int footerHeight = 26;
        int sidebarWidth = 110;
        int panelWidth = totalWidth - sidebarWidth;
        int panelHeight = totalHeight - headerHeight - footerHeight;
        GuiPanel windowPanel = new GuiPanel(startX, startY, totalWidth, totalHeight) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX - 2, absY - 2, absX + width + 2, absY + height + 2, 0x55000000);
                drawRect(absX, absY, absX + width, absY + height, 0xFF0B0B0D);
                drawRect(absX, absY, absX + width, absY + headerHeight, 0xFF08080A);
                drawRect(absX, absY + headerHeight - 1, absX + width, absY + headerHeight, 0xFF222228);
                drawString(net.minecraft.client.resources.I18n.format("gui.lethalweaponry.title"), absX + 8, absY + 7, 0xFFFFFFFF);
                drawString(com.x4yi.lethalweaponry.LethalWeaponry.VERSION, absX + 105, absY + 7, 0xFF707077);
                drawRect(absX, absY + height - footerHeight, absX + width, absY + height, 0xFF0E0E12);
                drawRect(absX, absY + height - footerHeight, absX + width, absY + height - footerHeight + 1, 0xFF222228);
                drawRect(absX, absY + headerHeight, absX + sidebarWidth, absY + height - footerHeight, 0xFF0F0F12);
                drawRect(absX + sidebarWidth - 1, absY + headerHeight, absX + sidebarWidth, absY + height - footerHeight, 0xFF222228);
                drawRect(absX + sidebarWidth, absY + headerHeight, absX + width, absY + height - footerHeight, 0xFF070708);
                int searchW = 100;
                int searchX = absX + width - searchW - 24;
                drawRect(searchX - 2, absY + 2, searchX + searchW + 2, absY + 20, 0xFF14141A);
                drawRect(searchX - 2, absY + 19, searchX + searchW + 2, absY + 20, 0xFF30303D);
                if (searchBox != null && searchBox.getText().isEmpty() && !searchBox.isFocused()) {
                    drawString("Search...", searchX + 2, absY + 6, 0xFF60606B);
                }
            }
        };
        rootPanel.addChild(windowPanel);
        GuiButton closeBtn = new GuiButton(totalWidth - 18, 4, 12, 12, "x", () -> closeScreen()) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                int textColor = isMouseOver(mouseX, mouseY) ? 0xFFFF3D00 : 0xFF888892;
                drawString(getText(), getAbsoluteX() + 4, getAbsoluteY() + 2, textColor);
            }
        };
        windowPanel.addChild(closeBtn);
        int saveY = totalHeight - footerHeight + 4;
        GuiButton saveBtn = new GuiButton(8, saveY, 100, 18, net.minecraft.client.resources.I18n.format("gui.lethalweaponry.save_close"), () -> saveAndClose()) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFF00C853 : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : 0xFF2C2C36);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFFFFFFFF : 0xFF00C853);
            }
        };
        windowPanel.addChild(saveBtn);
        GuiButton cancelBtn = new GuiButton(115, saveY, 70, 18, net.minecraft.client.resources.I18n.format("gui.lethalweaponry.cancel"), () -> closeScreen()) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFFFF3D00 : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : 0xFF2C2C36);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFFFFFFFF : 0xFFFF3D00);
            }
        };
        windowPanel.addChild(cancelBtn);
        GuiButton resetBtn = new GuiButton(190, saveY, 110, 18, "Reset to Defaults", () -> {
            if (!resetConfirm) {
                resetConfirm = true;
                playClickSound();
            } else {
                playClickSound();
                ConfigManager.resetAll();
                resetConfirm = false;
                ConfigSection.buildSections();
                initComponents();
            }
        }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                String display = resetConfirm ? "Are you sure?" : getText();
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFFFF1744 : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : (resetConfirm ? 0xFFFF1744 : 0xFF2C2C36));
                drawString(display, absX + (width - mc.fontRenderer.getStringWidth(display)) / 2, absY + 5, hovered ? 0xFFFFFFFF : (resetConfirm ? 0xFFFF1744 : 0xFFFF5252));
            }
        };
        windowPanel.addChild(resetBtn);
        boolean searchWasFocused = false;
        if (searchBox != null) searchWasFocused = searchBox.isFocused();
        int searchW = 100;
        int searchX = startX + totalWidth - searchW - 24;
        searchBox = new net.minecraft.client.gui.GuiTextField(0, mc.fontRenderer, searchX, startY + 4, searchW, 14);
        searchBox.setMaxStringLength(30);
        searchBox.setEnableBackgroundDrawing(false);
        searchBox.setTextColor(0xFFFFFFFF);
        searchBox.setText(searchQuery);
        searchBox.setFocused(searchWasFocused);
        GuiPanel sidebarPanel = new GuiPanel(0, headerHeight + 6, sidebarWidth, totalHeight - headerHeight - footerHeight - 6);
        sidebarPanel.setFlexDirection(FlexDirection.VERTICAL);
        sidebarPanel.setGap(2);
        windowPanel.addChild(sidebarPanel);
        for (ConfigSection.Section section : ConfigSection.Section.values()) {
            boolean active = section == currentSection;
            GuiButton tabBtn = new GuiButton(0, 0, sidebarWidth, 22, net.minecraft.client.resources.I18n.format("gui.lethalweaponry.section." + section.name().toLowerCase()), () -> {
                playClickSound();
                currentSection = section;
                expandedSubSections.clear();
                savedScrollY = 0;
                savedTargetScrollY = 0;
                initComponents();
            }) {
                @Override
                protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                    int absX = getAbsoluteX();
                    int absY = getAbsoluteY();
                    boolean hovered = isMouseOver(mouseX, mouseY);
                    if (active) {
                        drawRect(absX, absY, absX + width - 1, absY + height, 0xFF18181F);
                        drawRect(absX, absY, absX + 2, absY + height, 0xFF00C853);
                        drawString(getText(), absX + 12, absY + 7, 0xFFFFFFFF);
                    } else {
                        if (hovered) {
                            drawRect(absX, absY, absX + width - 1, absY + height, 0xFF121217);
                        }
                        drawString(getText(), absX + 12, absY + 7, hovered ? 0xFFE0E0E6 : 0xFF888892);
                    }
                }
            };
            sidebarPanel.addChild(tabBtn);
        }
        int sidebarAreaHeight = totalHeight - headerHeight - footerHeight;
        GuiButton guideBtn = new GuiButton(8, headerHeight + sidebarAreaHeight - 68, sidebarWidth - 16, 18, "Guide", () -> { playClickSound(); mc.displayGuiScreen(new GuiGuideScreen(parentScreen)); }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFF00796B : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : 0xFF2C2C36);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFFFFFFFF : 0xFF4DB6AC);
            }
        };
        windowPanel.addChild(guideBtn);
        GuiButton changeBtn = new GuiButton(8, headerHeight + sidebarAreaHeight - 46, sidebarWidth - 16, 18, net.minecraft.client.resources.I18n.format("gui.lethalweaponry.changelog"), () -> { playClickSound(); mc.displayGuiScreen(new GuiChangelogScreen(parentScreen)); }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFF6A1B9A : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : 0xFF2C2C36);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFFFFFFFF : 0xFFB580D8);
            }
        };
        windowPanel.addChild(changeBtn);
        GuiButton hudEditorBtn = new GuiButton(8, headerHeight + sidebarAreaHeight - 24, sidebarWidth - 16, 18, "HUD Editor", () -> { playClickSound(); mc.displayGuiScreen(new GuiHUDEditor()); }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFF0088AA : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : 0xFF2C2C36);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFFFFFFFF : 0xFF0088AA);
            }
        };
        windowPanel.addChild(hudEditorBtn);
        GuiButton debugBtn = new GuiButton(width - 120, 10, 110, 18, "Modo Debug: " + (ClientConfig.debugModeEnabled ? "ON" : "OFF"), () -> {
            playClickSound();
            ClientConfig.debugModeEnabled = !ClientConfig.debugModeEnabled;
        }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                if (!org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_RCONTROL)) return;
                setText("Modo Debug: " + (ClientConfig.debugModeEnabled ? "ON" : "OFF"));
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? (ClientConfig.debugModeEnabled ? 0xFF00C853 : 0xFFFF3D00) : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : 0xFF2C2C36);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 5, hovered ? 0xFFFFFFFF : (ClientConfig.debugModeEnabled ? 0xFF00C853 : 0xFFFF3D00));
            }
            @Override
            public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
                if (!org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_RCONTROL)) return false;
                return super.mouseClicked(mouseX, mouseY, mouseButton);
            }
        };
        rootPanel.addChild(debugBtn);
        contentScroll = new GuiScrollPanel(sidebarWidth, headerHeight, panelWidth, panelHeight) {
            @Override
            public void drawComponent(int mouseX, int mouseY, float partialTicks) {
                if (!isMouseOver(mouseX, mouseY)) {
                    super.drawComponent(-1, -1, partialTicks);
                } else {
                    super.drawComponent(mouseX, mouseY, partialTicks);
                }
            }
            @Override
            public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
                if (!isMouseOver(mouseX, mouseY)) return false;
                return super.mouseClicked(mouseX, mouseY, mouseButton);
            }
        };
        contentScroll.setScrollY(savedScrollY);
        contentScroll.setTargetScrollY(savedTargetScrollY);
        windowPanel.addChild(contentScroll);
        contentScroll.getContentPanel().setGap(2);
        for (ConfigSection.SubSection sub : ConfigSection.getSubSections(currentSection)) {
            boolean hasMatchingFields = false;
            String query = searchQuery.toLowerCase().trim();
            for (ConfigSection.ConfigGroup group : sub.getGroups()) {
                for (ConfigSection.ConfigField field : group.getFields()) {
                    if (query.isEmpty() || field.getLabel().toLowerCase().contains(query) || net.minecraft.client.resources.I18n.format(field.getTooltip()).toLowerCase().contains(query)) {
                        hasMatchingFields = true;
                        break;
                    }
                }
                if (hasMatchingFields) break;
            }
            if (!query.isEmpty() && !hasMatchingFields) continue;
            if (query.isEmpty()) {
                boolean expanded = expandedSubSections.contains(sub.getId());
                GuiPanel subHeader = new GuiPanel(0, 0, panelWidth, 20) {
                    @Override
                    protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                        boolean hovered = isMouseOver(mouseX, mouseY);
                        int absX = getAbsoluteX();
                        int absY = getAbsoluteY();
                        drawRect(absX + 4, absY, absX + width - 8, absY + height, hovered ? 0xFF282835 : 0xFF1A1A22);
                        drawBorder(absX + 4, absY, absX + width - 8, absY + height, 0xFF2C2C38);
                        float currentH = subSectionHeights.getOrDefault(sub.getId(), 0f);
                        boolean isExp = currentH > 5;
                        drawString(isExp ? "v" : ">", absX + 12, absY + 6, 0xFF00C853);
                        drawString(sub.getDisplayName(), absX + 24, absY + 6, 0xFFFFFFFF);
                    }
                    @Override
                    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
                        if (super.mouseClicked(mouseX, mouseY, mouseButton)) return true;
                        if (mouseButton == 0 && isMouseOver(mouseX, mouseY) && mouseX >= getAbsoluteX() + 4 && mouseX <= getAbsoluteX() + width - 15) {
                            playClickSound();
                            if (expandedSubSections.contains(sub.getId())) expandedSubSections.remove(sub.getId());
                            else expandedSubSections.add(sub.getId());
                            return true;
                        }
                        return false;
                    }
                };
                GuiButton subReset = new GuiButton(panelWidth - 25, 5, 12, 10, "R", () -> {
                    playClickSound();
                    for (ConfigSection.ConfigGroup group : sub.getGroups()) {
                        for (ConfigSection.ConfigField field : group.getFields()) field.resetToDefault();
                    }
                    if (contentScroll != null) {
                        GuiConfigScreen.this.savedScrollY = contentScroll.getScrollY();
                        GuiConfigScreen.this.savedTargetScrollY = contentScroll.getTargetScrollY();
                    }
                    initComponents();
                }) {
                    @Override
                    protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                        boolean hovered = isMouseOver(mouseX, mouseY);
                        int absX = getAbsoluteX();
                        int absY = getAbsoluteY();
                        drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFFFF3D00 : 0xFF2A2A35);
                        drawString("R", absX + 3, absY + 1, 0xFFFFFFFF);
                    }
                };
                subHeader.addChild(subReset);
                contentScroll.addChild(subHeader);
                GuiPanel fieldsWrapper = new GuiPanel(0, 0, panelWidth, 0) {
                    @Override
                    public void update() {
                        super.update();
                        boolean isExpanded = expandedSubSections.contains(sub.getId());
                        int totalH = 0;
                        for (com.x4yi.x4ui.client.gui.component.GuiComponent child : children) {
                            totalH += child.getHeight() + 2;
                        }
                        if (totalH > 0) totalH -= 2;
                        targetSubSectionHeights.put(sub.getId(), (float)totalH);
                        float target = isExpanded ? totalH : 0;
                        float current = subSectionHeights.getOrDefault(sub.getId(), target);
                        if (Math.abs(current - target) > 0.5f) {
                            current += (target - current) * 0.2f;
                        } else {
                            current = target;
                        }
                        subSectionHeights.put(sub.getId(), current);
                        this.setHeight(Math.round(current));
                    }
                    @Override
                    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
                        if (this.getHeight() <= 0) return false;
                        int absY = getAbsoluteY();
                        if (mouseY < absY || mouseY > absY + this.getHeight()) return false;
                        return super.mouseClicked(mouseX, mouseY, mouseButton);
                    }
                    @Override
                    public boolean mouseReleased(int mouseX, int mouseY, int state) {
                        if (this.getHeight() <= 0) return false;
                        return super.mouseReleased(mouseX, mouseY, state);
                    }
                    @Override
                    public void drawComponent(int mouseX, int mouseY, float partialTicks) {
                        if (this.getHeight() <= 0) return;
                        java.nio.IntBuffer box = org.lwjgl.BufferUtils.createIntBuffer(16);
                        org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_SCISSOR_BOX, box);
                        int px = box.get(0);
                        int py = box.get(1);
                        int pw = box.get(2);
                        int ph = box.get(3);
                        int scaleFactor = com.x4yi.x4ui.client.gui.base.GuiBaseScreen.currentScaleFactor;
                        int absX = getAbsoluteX();
                        int absY = getAbsoluteY();
                        int sx = absX * scaleFactor;
                        int sy = mc.displayHeight - (absY + getHeight()) * scaleFactor;
                        int sw = getWidth() * scaleFactor;
                        int sh = getHeight() * scaleFactor;
                        int nx = Math.max(px, sx);
                        int ny = Math.max(py, sy);
                        int nw = Math.min(px + pw, sx + sw) - nx;
                        int nh = Math.min(py + ph, sy + sh) - ny;
                        if (nw > 0 && nh > 0) {
                            org.lwjgl.opengl.GL11.glScissor(nx, ny, nw, nh);
                            super.drawComponent(mouseX, mouseY, partialTicks);
                        }
                        org.lwjgl.opengl.GL11.glScissor(px, py, pw, ph);
                    }
                };
                fieldsWrapper.setFlexDirection(FlexDirection.VERTICAL);
                fieldsWrapper.setGap(2);
                contentScroll.addChild(fieldsWrapper);
                for (ConfigSection.ConfigGroup group : sub.getGroups()) {
                    for (ConfigSection.ConfigField field : group.getFields()) {
                        fieldsWrapper.addChild(createFieldRow(field, panelWidth));
                    }
                }
            } else {
                GuiPanel flatHeader = new GuiPanel(0, 0, panelWidth, 14) {
                    @Override
                    protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                        int absX = getAbsoluteX();
                        int absY = getAbsoluteY();
                        drawRect(absX + 16, absY + 6, absX + width - 16, absY + 7, 0xFF222228);
                        int textWidth = mc.fontRenderer.getStringWidth(sub.getDisplayName());
                        drawRect(absX + (width - textWidth)/2 - 4, absY, absX + (width + textWidth)/2 + 4, absY + 14, 0xFF070708);
                        drawString(sub.getDisplayName(), absX + (width - textWidth)/2, absY + 3, 0xFF00C853);
                    }
                };
                contentScroll.addChild(flatHeader);
                for (ConfigSection.ConfigGroup group : sub.getGroups()) {
                    for (ConfigSection.ConfigField field : group.getFields()) {
                        if (field.getLabel().toLowerCase().contains(query) || net.minecraft.client.resources.I18n.format(field.getTooltip()).toLowerCase().contains(query)) {
                            contentScroll.addChild(createFieldRow(field, panelWidth));
                        }
                    }
                }
            }
        }
    }
    private GuiPanel createFieldRow(ConfigSection.ConfigField field, int panelWidth) {
        GuiPanel fieldRow = new GuiPanel(0, 0, panelWidth, 20);
        GuiButton fReset = new GuiButton(panelWidth - 15, 4, 10, 10, "R", () -> {
            playClickSound();
            field.resetToDefault();
            if (contentScroll != null) {
                GuiConfigScreen.this.savedScrollY = contentScroll.getScrollY();
                GuiConfigScreen.this.savedTargetScrollY = contentScroll.getTargetScrollY();
            }
            initComponents();
        }) {
            @Override
            protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX();
                int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFFFF3D00 : 0xFF202027);
                drawString("R", absX + 2, absY + 1, 0xFFFFFFFF);
            }
        };
        fieldRow.addChild(fReset);
        if (field.getActionLabel() != null && field.getAction() != null) {
            String actLbl = field.getActionLabel();
            int actW = fontRenderer.getStringWidth(actLbl) + 8;
            GuiButton actBtn = new GuiButton(panelWidth - 15 - 4 - actW, 2, actW, 14, actLbl, () -> {
                playClickSound();
                field.getAction().run();
            });
            actBtn.setBgColor(0xFF16161E);
            actBtn.setHoverBgColor(0xFF2E7D32);
            fieldRow.addChild(actBtn);
        }
        String displayLabel = field.getLabel();
        if (field.getRestartReq() != ConfigSection.ConfigField.RequiresRestart.NONE) {
            displayLabel += net.minecraft.util.text.TextFormatting.RED + " [*]";
        }
        if (field.getType() == ConfigSection.ConfigField.Type.BOOLEAN) {
            GuiToggle toggle = new GuiToggle(24, 4, panelWidth - 52 - 24, 12, displayLabel, field.getBoolValue(), (val) -> {
                playClickSound();
                field.setBoolValue(val);
            }) {
                @Override
                protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                    int absX = getAbsoluteX();
                    int absY = getAbsoluteY();
                    boolean hovered = isMouseOver(mouseX, mouseY);
                    if (hovered) {
                        String t = "";
                        if (field.getTooltip() != null && !field.getTooltip().isEmpty()) {
                            t = net.minecraft.client.resources.I18n.format(field.getTooltip());
                        }
                        if (field.getRestartReq() != ConfigSection.ConfigField.RequiresRestart.NONE) {
                            if (!t.isEmpty()) t += "\n\n";
                            t += net.minecraft.util.text.TextFormatting.RED + net.minecraft.client.resources.I18n.format(field.getRestartReq().getLangKey());
                        }
                        if (!t.isEmpty()) GuiConfigScreen.this.hoveredTooltip = t;
                    }
                    drawString(label, absX, absY + 2, hovered ? 0xFFFFFFFF : 0xFFB0B0BB);
                    int badgeW = 24;
                    int badgeX = absX + width - badgeW;
                    if (state) {
                        drawRect(badgeX, absY, badgeX + badgeW, absY + height, 0xFF00C853);
                        drawString("ON", badgeX + 6, absY + 2, 0xFFFFFFFF);
                    } else {
                        drawRect(badgeX, absY, badgeX + badgeW, absY + height, 0xFF424248);
                        drawString("OFF", badgeX + 4, absY + 2, 0xFFA0A0A5);
                    }
                }
            };
            fieldRow.addChild(toggle);
        } else {
            GuiSlider slider = new GuiSlider(24, 2, panelWidth - 45, 16, displayLabel, field.getMinValue(), field.getMaxValue(), field.getFloatValue(), field.getType() == ConfigSection.ConfigField.Type.INT, (val) -> {
                field.setFloatValue(val);
            }) {
                @Override
                protected void drawSelf(int mouseX, int mouseY, float partialTicks) {
                    super.drawSelf(mouseX, mouseY, partialTicks);
                    if (isMouseOver(mouseX, mouseY)) {
                        String t = "";
                        if (field.getTooltip() != null && !field.getTooltip().isEmpty()) {
                            t = net.minecraft.client.resources.I18n.format(field.getTooltip());
                        }
                        if (field.getRestartReq() != ConfigSection.ConfigField.RequiresRestart.NONE) {
                            if (!t.isEmpty()) t += "\n\n";
                            t += net.minecraft.util.text.TextFormatting.RED + net.minecraft.client.resources.I18n.format(field.getRestartReq().getLangKey());
                        }
                        if (!t.isEmpty()) GuiConfigScreen.this.hoveredTooltip = t;
                    }
                }
            };
            fieldRow.addChild(slider);
        }
        return fieldRow;
    }
    private void drawBorder(int left, int top, int right, int bottom, int color) {
        drawRect(left, top, right, top + 1, color);
        drawRect(left, bottom - 1, right, bottom, color);
        drawRect(left, top + 1, left + 1, bottom - 1, color);
        drawRect(right - 1, top + 1, right, bottom - 1, color);
    }
    @Override
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {
        if (searchBox != null && searchBox.isFocused()) {
            searchBox.textboxKeyTyped(typedChar, keyCode);
            if (!searchBox.getText().equals(searchQuery)) {
                searchQuery = searchBox.getText();
                savedScrollY = 0;
                savedTargetScrollY = 0;
                initComponents();
            }
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws java.io.IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (searchBox != null) {
            searchBox.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.pendingStructureChange && !org.lwjgl.input.Mouse.isButtonDown(0)) {
            this.pendingStructureChange = false;
            ConfigSection.buildSections();
            if (contentScroll != null) {
                this.savedScrollY = contentScroll.getScrollY();
                this.savedTargetScrollY = contentScroll.getTargetScrollY();
            }
            initComponents();
        }
        this.hoveredTooltip = null;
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
        if (searchBox != null) {
            searchBox.drawTextBox();
        }
        GlStateManager.popMatrix();
        if (this.hoveredTooltip != null && !this.hoveredTooltip.isEmpty()) {
            int padding = 4;
            int lines = 0;
            int maxLineW = 0;
            String[] split = this.hoveredTooltip.split("\\n");
            for (String s : split) {
                int w = mc.fontRenderer.getStringWidth(s);
                if (w > maxLineW) maxLineW = w;
                lines++;
            }
            int boxW = maxLineW + padding*2;
            int boxH = lines * 10 + padding*2;
            GlStateManager.disableDepth();
            drawRect(mouseX + 12, mouseY - 12, mouseX + 12 + boxW, mouseY - 12 + boxH, 0xDD000000);
            drawBorder(mouseX + 12, mouseY - 12, mouseX + 12 + boxW, mouseY - 12 + boxH, 0xFF00C853);
            for (int i = 0; i < split.length; i++) {
                mc.fontRenderer.drawStringWithShadow(split[i], mouseX + 12 + padding, mouseY - 12 + padding + (i * 10), 0xFFFFFFFF);
            }
            GlStateManager.enableDepth();
        }
    }
    private void playClickSound() {
        mc.getSoundHandler().playSound(
            net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(
                net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F
            )
        );
    }
    private void saveAndClose() {
        new Thread(() -> {
            ConfigManager.save();
            if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
                ConfigManager.reload();
            }
        }).start();
        closeScreen();
    }
}