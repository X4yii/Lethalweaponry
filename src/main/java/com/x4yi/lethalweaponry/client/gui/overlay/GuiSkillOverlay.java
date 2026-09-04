package com.x4yi.lethalweaponry.client.gui.overlay;

import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.lethalweaponry.item.base.ItemHammer;
import com.x4yi.lethalweaponry.item.warhammer.WarHammerItem;
import com.x4yi.lethalweaponry.capability.IBloodPactCapability;
import com.x4yi.x4ui.client.gui.component.GuiComponent;
import com.x4yi.x4ui.client.gui.component.GuiImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import com.x4yi.lethalweaponry.item.base.ItemScytheBase;

public class GuiSkillOverlay {
    private static final net.minecraft.util.ResourceLocation VIGNETTE_TEX = new net.minecraft.util.ResourceLocation("textures/misc/vignette.png");
    private static final net.minecraft.util.ResourceLocation BLOOD_OVERLAY_TEX = new net.minecraft.util.ResourceLocation("lethalweaponry:textures/misc/blood_overlay.png");
    private static final net.minecraft.util.ResourceLocation MADNESS_HUD_TEX = new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/madness_hud.png");
    private static final net.minecraft.util.ResourceLocation BLOOD_CLOCK_TEX = new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/blood_clock.png");

    private float currentFade = 0.0f;
    private long lastTime = -1;

    private final VignetteComponent vignetteComponent = new VignetteComponent();
    private final WarhammerComponent warhammerComponent = new WarhammerComponent();
    private final ScytheComponent scytheComponent = new ScytheComponent();
    private final BloodPactComponent bloodPactComponent = new BloodPactComponent();

    @SubscribeEvent
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.player == null) return;
        boolean isActive = false;
        int remainingTicks = 0;
        if (mc.player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = mc.player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect() != null) {
                isActive = cap.getBloodPactEffect().isActive();
                remainingTicks = cap.getBloodPactEffect().getRemainingTicks();
            }
        }
        long now = System.currentTimeMillis();
        if (lastTime == -1) lastTime = now;
        float dt = (now - lastTime) / 1000.0f;
        lastTime = now;
        if (isActive) {
            if (remainingTicks < 20) {
                currentFade -= dt;
            } else {
                currentFade += dt;
            }
        } else {
            currentFade -= dt * 2.0f;
        }
        currentFade = Math.max(0.0f, Math.min(1.0f, currentFade));
        if (currentFade > 0) {
            ScaledResolution sr = event.getResolution();
            vignetteComponent.setWidth(sr.getScaledWidth());
            vignetteComponent.setHeight(sr.getScaledHeight());
            vignetteComponent.fade = currentFade;
            vignetteComponent.render(0, 0, event.getPartialTicks());
        }
    }

    private static class CooldownInfo {
        float percentage;
        int color;
        net.minecraft.util.ResourceLocation icon;

        public CooldownInfo(float percentage, int color, net.minecraft.util.ResourceLocation icon) {
            this.percentage = percentage;
            this.color = color;
            this.icon = icon;
        }
    }

    public static void renderDummyWarhammer(int startX, int startY) {
        final int SLOT_SIZE = 24;
        final int SLOT_GAP = 4;
        List<CooldownInfo> cooldowns = new ArrayList<>();
        cooldowns.add(new CooldownInfo(0.5f, 0xAAFF4444, new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/ground_slam_icon.png")));
        cooldowns.add(new CooldownInfo(0.8f, 0xAA44AAFF, new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/skybreaker_icon.png")));

        WarhammerComponent dummy = new WarhammerComponent();
        dummy.setX(startX);
        dummy.setY(startY);
        dummy.cooldowns.clear();
        dummy.cooldowns.addAll(cooldowns);
        dummy.slotSize = SLOT_SIZE;
        dummy.slotGap = SLOT_GAP;
        dummy.render(0, 0, 1.0f);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR) return;
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.player == null) return;
        ItemStack heldItem = mc.player.getHeldItemMainhand();
        ScaledResolution sr = event.getResolution();
        int cx = sr.getScaledWidth() / 2;
        int cy = sr.getScaledHeight() / 2;
        if (!heldItem.isEmpty() && heldItem.getItem() instanceof ItemHammer) {
            ItemHammer hammer = (ItemHammer) heldItem.getItem();
            List<CooldownInfo> cooldowns = new ArrayList<>();
            float vanillaCooldown = mc.player.getCooldownTracker().getCooldown(hammer, event.getPartialTicks());
            if (vanillaCooldown > 0) {
                cooldowns.add(new CooldownInfo(vanillaCooldown, 0xBB000000, null));
            }
            if (hammer instanceof WarHammerItem && heldItem.hasTagCompound()) {
                NBTTagCompound nbt = heldItem.getTagCompound();
                long currentTime = mc.world.getTotalWorldTime();
                long skillEnd = nbt.getLong("SkillCooldown");
                if (skillEnd > currentTime) {
                    float pct = (float) (skillEnd - currentTime) / 600.0f;
                    cooldowns.add(new CooldownInfo(Math.min(1.0f, pct), 0xAAFF4444, new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/ground_slam_icon.png")));
                }
                long skyEnd = nbt.getLong("SkybreakerCooldown");
                if (skyEnd > currentTime) {
                    float pct = (float) (skyEnd - currentTime) / 600.0f;
                    cooldowns.add(new CooldownInfo(Math.min(1.0f, pct), 0xAA44AAFF, new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/skybreaker_icon.png")));
                }
            }
            if (cooldowns.isEmpty()) {
                cooldowns.add(new CooldownInfo(0.0f, 0x00000000, null));
            }
            final int SLOT_SIZE = 24;
            final int SLOT_GAP = 4;
            int whX = cx + ClientConfig.hudWarHammerX;
            int whY = cy + ClientConfig.hudWarHammerY;
            warhammerComponent.setX(whX);
            warhammerComponent.setY(whY);
            warhammerComponent.cooldowns.clear();
            warhammerComponent.cooldowns.addAll(cooldowns);
            warhammerComponent.slotSize = SLOT_SIZE;
            warhammerComponent.slotGap = SLOT_GAP;
            warhammerComponent.render(0, 0, event.getPartialTicks());
        }
        if (!heldItem.isEmpty() && heldItem.getItem() instanceof ItemScytheBase) {
            ItemScytheBase scythe = (ItemScytheBase) heldItem.getItem();
            int essence = scythe.getEssence(heldItem);
            int scX = cx + ClientConfig.hudScytheX;
            int scY = cy + ClientConfig.hudScytheY;
            scytheComponent.setX(scX);
            scytheComponent.setY(scY);
            scytheComponent.essence = essence;
            scytheComponent.render(0, 0, event.getPartialTicks());
        }
    }

    public static void renderDummyScytheEssence(int x, int y) {
        ScytheComponent dummy = new ScytheComponent();
        dummy.setX(x);
        dummy.setY(y);
        dummy.essence = 75;
        dummy.render(0, 0, 1.0f);
    }

    @SubscribeEvent
    public void onRenderMadnessHUD(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.CHAT) return;
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.player == null) return;
        if (mc.player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = mc.player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect() != null) {
                int width = event.getResolution().getScaledWidth();
                int height = event.getResolution().getScaledHeight();
                int cx = width / 2;
                int cy = height / 2;
                int bpX = cx + ClientConfig.hudBloodPactX;
                int bpY = cy + ClientConfig.hudBloodPactY;

                if (cap.getBloodPactEffect().isActive()) {
                    int madness = cap.getBloodPactEffect().getMadness();
                    int remainingTicks = cap.getBloodPactEffect().getRemainingTicks();
                    int maxTicks = cap.getBloodPactEffect().getMaxDurationTicks();
                    float timePct = Math.min(1.0f, Math.max(0.0f, (float) remainingTicks / maxTicks));
                    bloodPactComponent.setX(bpX);
                    bloodPactComponent.setY(bpY);
                    bloodPactComponent.madness = madness;
                    bloodPactComponent.remainingTicks = remainingTicks;
                    bloodPactComponent.timePct = timePct;
                    bloodPactComponent.isCooldown = false;
                    bloodPactComponent.render(0, 0, event.getPartialTicks());
                } else if (cap.getBloodPactEffect().getCooldownTicks() > 0) {
                    int cd = cap.getBloodPactEffect().getCooldownTicks();
                    int maxCd = cap.getBloodPactEffect().getMaxCooldownTicks();
                    float pct = Math.min(1.0f, Math.max(0.0f, (float) cd / maxCd));
                    bloodPactComponent.setX(bpX);
                    bloodPactComponent.setY(bpY);
                    bloodPactComponent.madness = 0;
                    bloodPactComponent.remainingTicks = cd;
                    bloodPactComponent.timePct = pct;
                    bloodPactComponent.isCooldown = true;
                    bloodPactComponent.render(0, 0, event.getPartialTicks());
                }
            }
        }
    }

    public static void renderDummyBloodPact(int bpX, int bpY) {
        BloodPactComponent dummy = new BloodPactComponent();
        dummy.setX(bpX);
        dummy.setY(bpY);
        dummy.madness = 65;
        dummy.remainingTicks = 400;
        dummy.timePct = 0.5f;
        dummy.isCooldown = false;
        dummy.render(0, 0, 1.0f);
    }

    // --- Inner Components ---

    private static class VignetteComponent extends GuiComponent {
        public float fade;
        public VignetteComponent() { super(0, 0, 0, 0); }
        
        @Override
        protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            float baseAlpha = 0.2F;
            float alpha = baseAlpha * fade;
            
            GuiImage image = new GuiImage(getAbsoluteX(), getAbsoluteY(), width, height);
            image.setResource(BLOOD_OVERLAY_TEX).setAlpha(alpha * 0.3F);
            image.render(mouseX, mouseY, partialTicks);
            
            GuiImage vignette = new GuiImage(getAbsoluteX(), getAbsoluteY(), width, height);
            vignette.setResource(VIGNETTE_TEX).setColor(1.0F, 0.2F, 0.2F).setAlpha(alpha * 1.5F);
            vignette.render(mouseX, mouseY, partialTicks);
            
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }
    }

    private static class WarhammerComponent extends GuiComponent {
        public List<CooldownInfo> cooldowns = new ArrayList<>();
        public int slotSize;
        public int slotGap;
        public WarhammerComponent() { super(0, 0, 0, 0); }
        
        @Override
        protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            
            for (int i = 0; i < cooldowns.size(); i++) {
                CooldownInfo cd = cooldowns.get(i);
                int x = getAbsoluteX() + i * (slotSize + slotGap);
                int y = getAbsoluteY();
                int borderColor = cd.percentage > 0 ? 0xAA222222 : 0xAAFFBB00;
                int bgColor = 0x88000000;
                
                drawRect(x - 2, y - 2, x + slotSize + 2, y + slotSize + 2, borderColor);
                drawRect(x, y, x + slotSize, y + slotSize, bgColor);
                
                if (cd.icon != null) {
                    GuiImage img = new GuiImage(x, y, slotSize, slotSize);
                    img.setResource(cd.icon);
                    img.render(mouseX, mouseY, partialTicks);
                }
                if (cd.percentage > 0) {
                    int overlayHeight = (int) (slotSize * cd.percentage);
                    int overlayY = y + slotSize - overlayHeight;
                    drawRect(x, overlayY, x + slotSize, y + slotSize, cd.color);
                }
            }
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }

    private static class ScytheComponent extends GuiComponent {
        public int essence;
        public ScytheComponent() { super(0, 0, 0, 0); }
        
        @Override
        protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
            int x = getAbsoluteX();
            int y = getAbsoluteY();
            float pct = Math.min(1.0f, (float)essence / 100.0f);
            int barHeight = Math.round(30.0f * pct);
            int barY = y + 30 - barHeight;
            
            GlStateManager.disableDepth();
            GlStateManager.disableLighting();
            GlStateManager.disableTexture2D();
            
            drawRect(x, y, x + 6, y + 30, 0x88000000);
            drawRect(x + 1, barY, x + 5, y + 30, 0xFF8A2BE2);
            drawRect(x - 1, y - 1, x + 7, y, 0xFF222228);
            drawRect(x - 1, y + 30, x + 7, y + 31, 0xFF222228);
            drawRect(x - 1, y, x, y + 30, 0xFF222228);
            drawRect(x + 6, y, x + 7, y + 30, 0xFF222228);
            
            GlStateManager.enableTexture2D();
            GlStateManager.enableDepth();
            
            GlStateManager.pushMatrix();
            float textScale = 0.5f;
            GlStateManager.scale(textScale, textScale, 1.0f);
            String text = essence + "%";
            mc.fontRenderer.drawStringWithShadow(text, (x + 3) / textScale - mc.fontRenderer.getStringWidth(text) / 2f, (y + 32) / textScale, 0xFFB580D8);
            GlStateManager.popMatrix();
        }
    }

    private static class BloodPactComponent extends GuiComponent {
        public int madness;
        public int remainingTicks;
        public float timePct;
        public boolean isCooldown;
        public BloodPactComponent() { super(0, 0, 0, 0); }
        
        @Override
        protected void renderSelf(int mouseX, int mouseY, float partialTicks) {
            int bpX = getAbsoluteX();
            int bpY = getAbsoluteY();
            int texSize = 32;
            int clockRadius = texSize / 2;
            int clockCenterX = bpX + clockRadius;
            int clockCenterY = bpY + clockRadius;
            int top = clockCenterY + clockRadius + 2;
            int left = clockCenterX - 40;
            
            GlStateManager.pushMatrix();
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
            
            if (isCooldown) {
                GlStateManager.color(0.5F, 0.5F, 0.5F, 0.8F);
            } else {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            }
            
            int drawX = clockCenterX - clockRadius;
            int drawY = clockCenterY - clockRadius;
            GuiImage clockImg = new GuiImage(drawX, drawY, texSize, texSize);
            clockImg.setResource(BLOOD_CLOCK_TEX);
            clockImg.setUV(0f, 0f, 32f/64f, 32f/32f);
            clockImg.render(mouseX, mouseY, partialTicks);
            
            if (timePct > 0) {
                float uCenter = 0.75f;
                float vCenter = 0.5f;
                float uRadius = 0.25f;
                float vRadius = 0.5f;
                net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
                net.minecraft.client.renderer.BufferBuilder buffer = tessellator.getBuffer();
                GlStateManager.disableCull();
                mc.getTextureManager().bindTexture(BLOOD_CLOCK_TEX);
                buffer.begin(org.lwjgl.opengl.GL11.GL_TRIANGLE_FAN, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
                buffer.pos(clockCenterX, clockCenterY, 0).tex(uCenter, vCenter).endVertex();
                int startAngle = (int) (360 * (1.0f - timePct));
                for (int i = startAngle; i <= 360; i += 5) {
                    double angle = Math.toRadians(i - 90);
                    double dx = Math.cos(angle);
                    double dy = Math.sin(angle);
                    buffer.pos(clockCenterX + dx * clockRadius, clockCenterY + dy * clockRadius, 0)
                          .tex(uCenter + dx * uRadius, vCenter + dy * vRadius).endVertex();
                }
                if (360 % 5 != 0) {
                    double angle = Math.toRadians(360 - 90);
                    double dx = Math.cos(angle);
                    double dy = Math.sin(angle);
                    buffer.pos(clockCenterX + dx * clockRadius, clockCenterY + dy * clockRadius, 0)
                          .tex(uCenter + dx * uRadius, vCenter + dy * vRadius).endVertex();
                }
                tessellator.draw();
                GlStateManager.enableCull();
            }
            
            String timeStr = String.format("%.1f", remainingTicks / 20.0f);
            int textWidth = mc.fontRenderer.getStringWidth(timeStr);
            GlStateManager.pushMatrix();
            GlStateManager.translate(clockCenterX, clockCenterY, 0);
            float textScale = 0.65f;
            GlStateManager.scale(textScale, textScale, 1.0f);
            mc.fontRenderer.drawStringWithShadow(timeStr, -textWidth / 2f, -3.5f, isCooldown ? 0xAAAAAA : 0xFF3333);
            GlStateManager.popMatrix();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            GlStateManager.enableDepth();
            
            if (isCooldown) return;
            
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            
            GuiImage hudBg = new GuiImage(left, top, 81, 9);
            hudBg.setResource(MADNESS_HUD_TEX);
            hudBg.setUV(0, 0, 81f/256f, 9f/256f);
            hudBg.render(mouseX, mouseY, partialTicks);
            
            float fillPct = Math.min(1.0f, madness / 100.0f);
            int fillWidth = (int)(fillPct * 81);
            if (fillWidth > 0) {
                GuiImage hudFill = new GuiImage(left, top, fillWidth, 9);
                hudFill.setResource(MADNESS_HUD_TEX);
                hudFill.setUV(0, 10f/256f, fillWidth/256f, 19f/256f);
                hudFill.render(mouseX, mouseY, partialTicks);
            }
            
            int markerX = (int)(81 * 0.60f);
            GuiImage marker = new GuiImage(left + markerX - 1, top, 4, 9);
            marker.setResource(MADNESS_HUD_TEX);
            marker.setUV((markerX - 1)/256f, 20f/256f, (markerX - 1 + 4)/256f, 29f/256f);
            marker.render(mouseX, mouseY, partialTicks);
            
            mc.getTextureManager().bindTexture(net.minecraft.client.gui.Gui.ICONS);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }
}