package com.x4yi.lethalweaponry.client.gui;
import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.lethalweaponry.config.ConfigManager;
import com.x4yi.lethalweaponry.client.gui.overlay.GuiChainBladeCooldown;
import com.x4yi.lethalweaponry.client.gui.overlay.GuiSkillOverlay;
import com.x4yi.x4ui.client.gui.base.GuiBaseScreen;
import com.x4yi.x4ui.client.gui.component.GuiButton;
import com.x4yi.x4ui.client.gui.component.GuiPanel;
import com.x4yi.x4ui.client.gui.component.GuiComponent;
import com.x4yi.x4ui.client.gui.component.GuiToggle;
import com.x4yi.x4ui.client.gui.component.GuiSlider;
import com.x4yi.x4ui.client.gui.component.layout.FlexDirection;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import java.util.ArrayList;
import java.util.List;
public class GuiHUDEditor extends GuiBaseScreen {
    private boolean snapToGrid = false;
    private HudElementComponent selectedElement = null;
    private final List<HudElementComponent> elements = new ArrayList<>();
    private GuiPanel sidebar;
    private GuiPanel propertiesPanel;
    private int sidebarWidth = 140;
    public GuiHUDEditor() {
        super(null, "HUD Editor");
    }
    @Override
    protected void drawTitle() {
    }
    @Override
    protected void initComponents() {
        components.clear();
        if (rootPanel != null) rootPanel.clearChildren();
        elements.clear();
        ScaledResolution res = new ScaledResolution(mc);
        int cx = res.getScaledWidth() / 2;
        int cy = res.getScaledHeight() / 2;
        int sbLeft = width - sidebarWidth;
        elements.add(new HudElementComponent("ChainBlade (Main)", 16, 16,
            () -> cx + ClientConfig.hudChainBladeX,
            () -> cy + ClientConfig.hudChainBladeY,
            (x, y) -> {
                ClientConfig.hudChainBladeX = x - cx;
                ClientConfig.hudChainBladeY = y - cy;
            }) {
            @Override
            public void drawPreview(int x, int y) {
                GuiChainBladeCooldown.renderDummyCooldown(x, y);
            }
        });
        elements.add(new HudElementComponent("ChainBlade (Off)", 16, 16,
            () -> cx - ClientConfig.hudChainBladeX - 16,
            () -> cy + ClientConfig.hudChainBladeY,
            (x, y) -> {
                ClientConfig.hudChainBladeX = cx - x - 16;
                ClientConfig.hudChainBladeY = y - cy;
            }) {
            @Override
            public void drawPreview(int x, int y) {
                GuiChainBladeCooldown.renderDummyCooldown(x, y);
            }
        });
        elements.add(new HudElementComponent("Blood Pact", 16, 16,
            () -> cx + ClientConfig.hudBloodPactX,
            () -> cy + ClientConfig.hudBloodPactY,
            (x, y) -> {
                ClientConfig.hudBloodPactX = x - cx;
                ClientConfig.hudBloodPactY = y - cy;
            }) {
            @Override
            public void drawPreview(int x, int y) {
                GuiSkillOverlay.renderDummyBloodPact(x, y);
            }
        });
        elements.add(new HudElementComponent("WarHammer", 52, 24,
            () -> cx + ClientConfig.hudWarHammerX,
            () -> cy + ClientConfig.hudWarHammerY,
            (x, y) -> {
                ClientConfig.hudWarHammerX = x - cx;
                ClientConfig.hudWarHammerY = y - cy;
            }) {
            @Override
            public void drawPreview(int x, int y) {
                GuiSkillOverlay.renderDummyWarhammer(x, y);
            }
        });
        elements.add(new HudElementComponent("Scythe", 8, 30,
            () -> cx + ClientConfig.hudScytheX,
            () -> cy + ClientConfig.hudScytheY,
            (x, y) -> {
                ClientConfig.hudScytheX = x - cx;
                ClientConfig.hudScytheY = y - cy;
            }) {
            @Override
            public void drawPreview(int x, int y) {
                GuiSkillOverlay.renderDummyScytheEssence(x, y);
            }
        });
        for (HudElementComponent el : elements) {
            rootPanel.addChild(el);
        }
        sidebar = new GuiPanel(sbLeft, 0, sidebarWidth, height) {
            @Override
            protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
                drawRect(getAbsoluteX(), getAbsoluteY(), getAbsoluteX() + width, getAbsoluteY() + height, 0xDD0B0B0D);
                drawRect(getAbsoluteX(), getAbsoluteY(), getAbsoluteX() + 1, getAbsoluteY() + height, 0xFF00C853);
                drawString("HUD Editor", getAbsoluteX() + 10, 10, 0xFFFFFFFF);
            }
        };
        sidebar.setLayer(10);
        rootPanel.addChild(sidebar);
        SidebarResizer resizer = new SidebarResizer();
        resizer.setLayer(11);
        rootPanel.addChild(resizer);
        GuiButton btnReset = new GuiButton(10, 30, sidebarWidth - 20, 20, "Reset Positions", () -> {
            playClickSound();
            ClientConfig.hudChainBladeX = 14;
            ClientConfig.hudChainBladeY = 5;
            ClientConfig.hudBloodPactX = -151;
            ClientConfig.hudBloodPactY = 108;
            ClientConfig.hudWarHammerX = 208;
            ClientConfig.hudWarHammerY = 119;
            ClientConfig.hudScytheX = -4;
            ClientConfig.hudScytheY = 80;
        }) {
            @Override
            protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
                boolean hovered = isMouseOver(mouseX, mouseY);
                int absX = getAbsoluteX(); int absY = getAbsoluteY();
                drawRect(absX, absY, absX + width, absY + height, hovered ? 0xFFFF3D00 : 0xFF16161E);
                drawBorder(absX, absY, absX + width, absY + height, hovered ? 0xFFFFFFFF : 0xFF2C2C36);
                drawString(getText(), absX + (width - mc.fontRenderer.getStringWidth(getText())) / 2, absY + 6, hovered ? 0xFFFFFFFF : 0xFFFF3D00);
            }
        };
        sidebar.addChild(btnReset);
        GuiButton btnSnap = new GuiButton(10, 55, sidebarWidth - 20, 20, "Snap to Grid: " + (snapToGrid ? "ON" : "OFF"), null);
        btnSnap.setOnClick(() -> {
            playClickSound();
            snapToGrid = !snapToGrid;
            btnSnap.setText("Snap to Grid: " + (snapToGrid ? "ON" : "OFF"));
        });
        sidebar.addChild(btnSnap);
        propertiesPanel = new GuiPanel(10, 85, sidebarWidth - 20, height - 90);
        propertiesPanel.setFlexDirection(FlexDirection.VERTICAL);
        propertiesPanel.setGap(8);
        sidebar.addChild(propertiesPanel);
        if (selectedElement != null) {
            for (HudElementComponent el : elements) {
                if (el.name.equals(selectedElement.name)) {
                    selectedElement = el;
                    break;
                }
            }
        }
        updatePropertiesPanel();
    }
    private void updatePropertiesPanel() {
        propertiesPanel.clearChildren();
        if (selectedElement != null) {
            GuiPanel title = new GuiPanel(0, 0, propertiesPanel.getWidth(), 12) {
                @Override
                protected void renderSelf(int mx, int my, float pt) {
                    drawString("Selected: " + selectedElement.name, getAbsoluteX(), getAbsoluteY(), 0xFF00C853);
                }
            };
            propertiesPanel.addChild(title);
            GuiPanel coords = new GuiPanel(0, 0, propertiesPanel.getWidth(), 12) {
                @Override
                protected void renderSelf(int mx, int my, float pt) {
                    ScaledResolution res = new ScaledResolution(mc);
                    int cx = res.getScaledWidth() / 2;
                    int cy = res.getScaledHeight() / 2;
                    int dx = selectedElement.getX() - cx;
                    int dy = selectedElement.getY() - cy;
                    drawString("X: " + dx + "  Y: " + dy, getAbsoluteX(), getAbsoluteY(), 0xFFFFFFFF);
                }
            };
            propertiesPanel.addChild(coords);
            addContextualTweaks();
        } else {
            GuiPanel title = new GuiPanel(0, 0, propertiesPanel.getWidth(), 12) {
                @Override
                protected void renderSelf(int mx, int my, float pt) {
                    drawString("No element selected", getAbsoluteX(), getAbsoluteY(), 0xFFAAAAAA);
                }
            };
            propertiesPanel.addChild(title);
        }
    }
    private void addContextualTweaks() {
        int w = propertiesPanel.getWidth();
        if (selectedElement.name.contains("Blood Pact")) {
            GuiToggle togglePact = new GuiToggle(0, 0, w, 12, "Enabled", ClientConfig.bloodPactEnabled, (val) -> {
                playClickSound(); ClientConfig.bloodPactEnabled = val;
            }) {
                @Override
                protected void renderSelf(int mx, int my, float pt) {
                    int absX = getAbsoluteX();
                    int absY = getAbsoluteY();
                    boolean hovered = isMouseOver(mx, my);
                    drawString(label, absX, absY + 2, hovered ? 0xFFFFFFFF : 0xFFB0B0BB);
                    int badgeW = 24;
                    int badgeX = absX + width - badgeW;
                    if (state) {
                        drawRect(badgeX, absY, badgeX + badgeW, absY + height, 0xFF00C853);
                        drawString("ON", badgeX + 6, absY + 2, 0xFFFFFFFF);
                    } else {
                        drawRect(badgeX, absY, badgeX + badgeW, absY + height, 0xFF424248);
                        drawString("OFF", badgeX + 4, absY + 2, 0xFFFFFFFF);
                    }
                }
            };
            propertiesPanel.addChild(togglePact);
        } else if (selectedElement.name.contains("Scythe")) {
            GuiToggle toggleSkull = new GuiToggle(0, 0, w, 12, "Skull Indicator", ClientConfig.scytheEnableSkullIndicator, (val) -> {
                playClickSound(); ClientConfig.scytheEnableSkullIndicator = val;
            }) {
                @Override
                protected void renderSelf(int mx, int my, float pt) {
                    int absX = getAbsoluteX();
                    int absY = getAbsoluteY();
                    boolean hovered = isMouseOver(mx, my);
                    drawString(label, absX, absY + 2, hovered ? 0xFFFFFFFF : 0xFFB0B0BB);
                    int badgeW = 24;
                    int badgeX = absX + width - badgeW;
                    if (state) {
                        drawRect(badgeX, absY, badgeX + badgeW, absY + height, 0xFF00C853);
                        drawString("ON", badgeX + 6, absY + 2, 0xFFFFFFFF);
                    } else {
                        drawRect(badgeX, absY, badgeX + badgeW, absY + height, 0xFF424248);
                        drawString("OFF", badgeX + 4, absY + 2, 0xFFFFFFFF);
                    }
                }
            };
            propertiesPanel.addChild(toggleSkull);
        }
    }
    private void drawBorder(int left, int top, int right, int bottom, int color) {
        drawRect(left, top, right, top + 1, color);
        drawRect(left, bottom - 1, right, bottom, color);
        drawRect(left, top + 1, left + 1, bottom - 1, color);
        drawRect(right - 1, top + 1, right, bottom - 1, color);
    }
    private void playClickSound() {
        mc.getSoundHandler().playSound(
            net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(
                net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F
            )
        );
    }
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        ScaledResolution res = new ScaledResolution(mc);
        int cx = res.getScaledWidth() / 2;
        int cy = res.getScaledHeight() / 2;
        drawRect(cx - 1, cy - 5, cx + 2, cy + 6, 0x88FFFFFF);
        drawRect(cx - 5, cy - 1, cx + 6, cy + 2, 0x88FFFFFF);
        if (snapToGrid) {
            GlStateManager.enableBlend();
            for (int x = cx % 10; x < width - sidebarWidth; x += 10) {
                drawRect(x, 0, x + 1, height, 0x22FFFFFF);
            }
            for (int y = cy % 10; y < height; y += 10) {
                drawRect(0, y, width - sidebarWidth, y + 1, 0x22FFFFFF);
            }
            GlStateManager.disableBlend();
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        boolean showPreview = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
        if (!showPreview) {
            fontRenderer.drawStringWithShadow("Hold SHIFT to Preview", 10, 10, 0xAAAAAA);
        }
    }
    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        ConfigManager.save();
    }
    public class SidebarResizer extends GuiComponent {
        private boolean isDragging = false;
        private int dragOffsetX = 0;
        public SidebarResizer() {
            super(GuiHUDEditor.this.width - sidebarWidth - 4, 0, 8, GuiHUDEditor.this.height);
        }
        @Override
        public boolean onMouseClick(int mouseX, int mouseY, int mouseButton) {
            if (mouseButton == 0 && isMouseOver(mouseX, mouseY)) {
                isDragging = true;
                dragOffsetX = mouseX - getAbsoluteX();
                return true;
            }
            return super.onMouseClick(mouseX, mouseY, mouseButton);
        }
        @Override
        public boolean onMouseRelease(int mouseX, int mouseY, int state) {
            if (state == 0) {
                isDragging = false;
            }
            return super.onMouseRelease(mouseX, mouseY, state);
        }
        @Override
        public void tick(float deltaTime) {
            super.tick(deltaTime);
            this.height = GuiHUDEditor.this.height;
            if (!isDragging) {
                this.setX(GuiHUDEditor.this.width - sidebarWidth - 4);
            }
        }
        @Override
        public boolean onMouseDrag(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
            if (isDragging) {
                int newWidth = GuiHUDEditor.this.width - (mouseX - dragOffsetX) - 4;
                if (newWidth < 120) newWidth = 120;
                if (newWidth > GuiHUDEditor.this.width / 2) newWidth = GuiHUDEditor.this.width / 2;
                if (sidebarWidth != newWidth) {
                    sidebarWidth = newWidth;
                    this.setX(GuiHUDEditor.this.width - sidebarWidth - 4);
                    sidebar.setX(GuiHUDEditor.this.width - sidebarWidth);
                    sidebar.setWidth(sidebarWidth);
                    for (GuiComponent c : sidebar.getChildren()) {
                        c.setWidth(sidebarWidth - 20);
                        if (c instanceof GuiPanel) {
                            for (GuiComponent subC : ((GuiPanel) c).getChildren()) {
                                subC.setWidth(c.getWidth());
                            }
                        }
                    }
                }
                return true;
            }
            return super.onMouseDrag(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        }
        @Override
        protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
            boolean hovered = isMouseOver(mouseX, mouseY);
            if (hovered || isDragging) {
                drawRect(getAbsoluteX() + 3, getAbsoluteY(), getAbsoluteX() + 5, getAbsoluteY() + height, 0x88FFFFFF);
            }
        }
    }
    public abstract class HudElementComponent extends GuiComponent {
        private String name;
        private boolean isDragging = false;
        private int dragOffsetX = 0;
        private int dragOffsetY = 0;
        private java.util.function.Supplier<Integer> getX;
        private java.util.function.Supplier<Integer> getY;
        private java.util.function.BiConsumer<Integer, Integer> setXY;
        public HudElementComponent(String name, int w, int h, java.util.function.Supplier<Integer> getX, java.util.function.Supplier<Integer> getY, java.util.function.BiConsumer<Integer, Integer> setXY) {
            super(getX.get(), getY.get(), w, h);
            this.name = name;
            this.getX = getX;
            this.getY = getY;
            this.setXY = setXY;
        }
        public abstract void drawPreview(int x, int y);
        public void setPos(int nx, int ny) {
            setXY.accept(nx, ny);
            updatePropertiesPanel();
        }
        @Override
        public void tick(float deltaTime) {
            super.tick(deltaTime);
            if (!isDragging) {
                this.x = getX.get();
                this.y = getY.get();
            }
        }
        @Override
        public boolean onMouseDrag(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
            if (isDragging) {
                int nx = mouseX - dragOffsetX;
                int ny = mouseY - dragOffsetY;
                if (snapToGrid) {
                    ScaledResolution res = new ScaledResolution(mc);
                    int cx = res.getScaledWidth() / 2;
                    int cy = res.getScaledHeight() / 2;
                    nx = Math.round((nx - cx) / 10.0f) * 10 + cx;
                    ny = Math.round((ny - cy) / 10.0f) * 10 + cy;
                } else {
                    for (HudElementComponent other : elements) {
                        if (other == this) continue;
                        if (Math.abs(nx - other.x) < 5) nx = other.x;
                        else if (Math.abs(nx + this.width - other.x) < 5) nx = other.x - this.width;
                        else if (Math.abs(nx - (other.x + other.width)) < 5) nx = other.x + other.width;
                        else if (Math.abs(nx + this.width - (other.x + other.width)) < 5) nx = other.x + other.width - this.width;
                        if (Math.abs(ny - other.y) < 5) ny = other.y;
                        else if (Math.abs(ny + this.height - other.y) < 5) ny = other.y - this.height;
                        else if (Math.abs(ny - (other.y + other.height)) < 5) ny = other.y + other.height;
                        else if (Math.abs(ny + this.height - (other.y + other.height)) < 5) ny = other.y + other.height - this.height;
                    }
                }
                setXY.accept(nx, ny);
                this.x = getX.get();
                this.y = getY.get();
                return true;
            }
            return super.onMouseDrag(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        }
        @Override
        public boolean onMouseClick(int mouseX, int mouseY, int mouseButton) {
            boolean handled = super.onMouseClick(mouseX, mouseY, mouseButton);
            if (!handled && mouseButton == 0 && isMouseOver(mouseX, mouseY)) {
                isDragging = true;
                dragOffsetX = mouseX - getAbsoluteX();
                dragOffsetY = mouseY - getAbsoluteY();
                handled = true;
            }
            if (handled && isDragging) {
                selectedElement = this;
                updatePropertiesPanel();
            }
            return handled;
        }
        @Override
        public boolean onMouseRelease(int mouseX, int mouseY, int state) {
            if (state == 0) {
                isDragging = false;
            }
            return super.onMouseRelease(mouseX, mouseY, state);
        }
        @Override
        protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
            boolean showPreview = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
            int ax = getAbsoluteX();
            int ay = getAbsoluteY();
            if (showPreview) {
                drawPreview(ax, ay);
            } else {
                boolean hovered = isMouseOver(mouseX, mouseY);
                boolean selected = (selectedElement == this);
                int color = selected ? 0xAA00FF00 : (hovered ? 0xAA00AAFF : 0x66FFFFFF);
                drawRect(ax, ay, ax + width, ay + height, color);
                drawBorder(ax, ay, ax + width, ay + height, selected ? 0xFF00FF00 : 0xFFFFFFFF);
                GlStateManager.pushMatrix();
                GlStateManager.scale(0.8f, 0.8f, 1.0f);
                int txtW = mc.fontRenderer.getStringWidth(name);
                int txtX = (int)((ax + width/2) / 0.8f) - txtW/2;
                int txtY = (int)((ay - 8) / 0.8f);
                mc.fontRenderer.drawStringWithShadow(name, txtX, txtY, 0xFFFFFFFF);
                GlStateManager.popMatrix();
                if (isDragging) {
                    for (HudElementComponent other : elements) {
                        if (other == this) continue;
                        if (ax == other.x || ax + width == other.x || ax == other.x + other.width || ax + width == other.x + other.width ||
                            ay == other.y || ay + height == other.y || ay == other.y + other.height || ay + height == other.y + other.height) {
                            if (ax == other.x) drawRect(ax, 0, ax + 1, mc.displayHeight, 0xFF00FF00);
                            if (ay == other.y) drawRect(0, ay, mc.displayWidth, ay + 1, 0xFF00FF00);
                        }
                    }
                }
            }
        }
    }
}