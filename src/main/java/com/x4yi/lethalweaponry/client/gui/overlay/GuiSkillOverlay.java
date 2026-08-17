package com.x4yi.lethalweaponry.client.gui.overlay;
import com.x4yi.lethalweaponry.config.ClientConfig;
import com.x4yi.lethalweaponry.item.base.ItemHammer;
import com.x4yi.lethalweaponry.item.warhammer.WarHammerItem;
import com.x4yi.lethalweaponry.capability.IBloodPactCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import com.x4yi.lethalweaponry.item.base.ItemScytheBase;

public class GuiSkillOverlay extends Gui {
    private static final net.minecraft.util.ResourceLocation VIGNETTE_TEX = new net.minecraft.util.ResourceLocation("textures/misc/vignette.png");
    private static final net.minecraft.util.ResourceLocation BLOOD_OVERLAY_TEX = new net.minecraft.util.ResourceLocation("lethalweaponry:textures/misc/blood_overlay.png");
    private static final net.minecraft.util.ResourceLocation MADNESS_HUD_TEX = new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/madness_hud.png");
    private static final net.minecraft.util.ResourceLocation BLOOD_CLOCK_TEX = new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/blood_clock.png");
    private float currentFade = 0.0f;
    private long lastTime = -1;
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
            renderBloodVignette(event.getResolution(), currentFade);
        }
    }
    private void renderBloodVignette(ScaledResolution sr, float fade) {
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        int width = sr.getScaledWidth();
        int height = sr.getScaledHeight();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        float baseAlpha = 0.2F;
        float alpha = baseAlpha * fade;
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha * 0.3F);
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().getTextureManager().bindTexture(BLOOD_OVERLAY_TEX);
        net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
        bufferbuilder.pos(0.0D, (double)height, -90.0D).tex(0.0D, 1.0D).endVertex();
        bufferbuilder.pos((double)width, (double)height, -90.0D).tex(1.0D, 1.0D).endVertex();
        bufferbuilder.pos((double)width, 0.0D, -90.0D).tex(1.0D, 0.0D).endVertex();
        bufferbuilder.pos(0.0D, 0.0D, -90.0D).tex(0.0D, 0.0D).endVertex();
        tessellator.draw();
        GlStateManager.color(1.0F, 0.2F, 0.2F, alpha * 1.5F);
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().getTextureManager().bindTexture(VIGNETTE_TEX);
        bufferbuilder.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
        bufferbuilder.pos(0.0D, (double)height, -90.0D).tex(0.0D, 1.0D).endVertex();
        bufferbuilder.pos((double)width, (double)height, -90.0D).tex(1.0D, 1.0D).endVertex();
        bufferbuilder.pos((double)width, 0.0D, -90.0D).tex(1.0D, 0.0D).endVertex();
        bufferbuilder.pos(0.0D, 0.0D, -90.0D).tex(0.0D, 0.0D).endVertex();
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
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
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR) return;
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.player == null) return;
        ItemStack heldItem = mc.player.getHeldItemMainhand();
        if (heldItem.isEmpty() || !(heldItem.getItem() instanceof ItemHammer)) return;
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
                float pct = (float)(skillEnd - currentTime) / 600.0f;
                cooldowns.add(new CooldownInfo(Math.min(1.0f, pct), 0xAAFF4444, new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/ground_slam_icon.png")));
            }
            long skyEnd = nbt.getLong("SkybreakerCooldown");
            if (skyEnd > currentTime) {
                float pct = (float)(skyEnd - currentTime) / 600.0f;
                cooldowns.add(new CooldownInfo(Math.min(1.0f, pct), 0xAA44AAFF, new net.minecraft.util.ResourceLocation("lethalweaponry:textures/gui/skybreaker_icon.png")));
            }
        }
        if (cooldowns.isEmpty()) {
            cooldowns.add(new CooldownInfo(0.0f, 0x00000000, null));
        }
        ScaledResolution sr = event.getResolution();
        int screenWidth = sr.getScaledWidth();
        int screenHeight = sr.getScaledHeight();
        final int SLOT_SIZE    = 24;
        final int SLOT_GAP     = 4;
        final int SLOT_PADDING = 10;
        final int HB_OFFSET    = 60;
        int size = SLOT_SIZE;
        int padding = SLOT_PADDING;
        int startX = 0;
        int startY = 0;
        switch (ClientConfig.uiOverlayPosition) {
            case 0:
                startX = screenWidth - padding - (size * cooldowns.size()) - ((cooldowns.size()-1)*SLOT_GAP);
                startY = screenHeight - size - padding;
                break;
            case 1:
                startX = screenWidth / 2 - (size * cooldowns.size() + (cooldowns.size()-1)*SLOT_GAP) / 2;
                startY = screenHeight - HB_OFFSET;
                break;
            case 2:
                startX = padding;
                startY = screenHeight - size - padding;
                break;
            case 3:
                startX = screenWidth - padding - (size * cooldowns.size()) - ((cooldowns.size()-1)*SLOT_GAP);
                startY = padding;
                break;
            case 4:
                startX = padding;
                startY = padding;
                break;
            default:
                startX = screenWidth - padding - (size * cooldowns.size()) - ((cooldowns.size()-1)*SLOT_GAP);
                startY = screenHeight - size - padding;
                break;
        }
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        for (int i = 0; i < cooldowns.size(); i++) {
            CooldownInfo cd = cooldowns.get(i);
            int x = startX + i * (size + SLOT_GAP);
            int y = startY;
            int borderColor = cd.percentage > 0 ? 0xAA222222 : 0xAAFFBB00;
            int bgColor = 0x88000000;
            drawRect(x - 2, y - 2, x + size + 2, y + size + 2, borderColor);
            drawRect(x, y, x + size, y + size, bgColor);
            if (cd.icon == null) {
                GlStateManager.pushMatrix();
                RenderHelper.enableGUIStandardItemLighting();
                GlStateManager.translate(x + 4, y + 4, 0);
                mc.getRenderItem().renderItemIntoGUI(heldItem, 0, 0);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.popMatrix();
            } else {
                GlStateManager.pushMatrix();
                mc.getTextureManager().bindTexture(cd.icon);
                GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, size, size, size, size);
                GlStateManager.popMatrix();
            }
            if (cd.percentage > 0) {
                int overlayHeight = (int) (size * cd.percentage);
                int overlayY = y + size - overlayHeight;
                drawRect(x, overlayY, x + size, y + size, cd.color);
            }
        }
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        
        // Restore vanilla GUI color and texture binding to prevent breaking hotbar
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(Gui.ICONS);
        
        // --- SCYTHE ESSENCE BAR (HOTBAR) ---
        for (int i = 0; i < 9; ++i) {
            ItemStack stackInSlot = mc.player.inventory.mainInventory.get(i);
            if (!stackInSlot.isEmpty() && stackInSlot.getItem() instanceof ItemScytheBase) {
                ItemScytheBase scythe = (ItemScytheBase) stackInSlot.getItem();
                int essence = scythe.getEssence(stackInSlot);
                if (essence > 0) {
                    int slotX = screenWidth / 2 - 90 + i * 20 + 2;
                    int slotY = screenHeight - 16 - 3;
                    drawVerticalEssenceBar(slotX, slotY, essence);
                }
            }
        }
    }
    
    private void drawVerticalEssenceBar(int x, int y, int essence) {
        float pct = Math.min(1.0f, (float)essence / 100.0f); // Default 100 max
        int barHeight = Math.round(13.0f * pct);
        int barY = y + 13 - barHeight;
        
        // Draw exactly at the right edge of the item (x + 14 is the right side of 16x16 slot)
        int drawX = x + 13; 
        
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        
        // Background (black)
        drawRect(drawX, y, drawX + 2, y + 13, 0xFF000000);
        
        // Foreground (Purple/Red)
        drawRect(drawX, barY, drawX + 2, y + 13, 0xFF8A2BE2); // Purple
        
        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
        // Do NOT enable lighting here, as the Hotbar expects lighting to be disabled.
    }

    @SubscribeEvent
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (event.getGui() instanceof GuiContainer) {
            GuiContainer gui = (GuiContainer) event.getGui();
            Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
            int guiLeft = 0;
            int guiTop = 0;
            try {
                java.lang.reflect.Field leftField = GuiContainer.class.getDeclaredField("guiLeft");
                leftField.setAccessible(true);
                guiLeft = leftField.getInt(gui);
                java.lang.reflect.Field topField = GuiContainer.class.getDeclaredField("guiTop");
                topField.setAccessible(true);
                guiTop = topField.getInt(gui);
            } catch (Exception e) {
                try {
                    java.lang.reflect.Field leftField = GuiContainer.class.getDeclaredField("field_147003_i");
                    leftField.setAccessible(true);
                    guiLeft = leftField.getInt(gui);
                    java.lang.reflect.Field topField = GuiContainer.class.getDeclaredField("field_147009_r");
                    topField.setAccessible(true);
                    guiTop = topField.getInt(gui);
                } catch (Exception ex) {}
            }
            
            for (Slot slot : gui.inventorySlots.inventorySlots) {
                if (slot.getHasStack()) {
                    ItemStack stack = slot.getStack();
                    if (stack.getItem() instanceof ItemScytheBase) {
                        int essence = ((ItemScytheBase) stack.getItem()).getEssence(stack);
                        if (essence > 0) {
                            int x = guiLeft + slot.xPos;
                            int y = guiTop + slot.yPos;
                            drawVerticalEssenceBar(x, y, essence);
                        }
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void onRenderMadnessHUD(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.CHAT) return;
        Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
        if (mc.player == null) return;
        if (mc.player.hasCapability(IBloodPactCapability.CAPABILITY, null)) {
            IBloodPactCapability cap = mc.player.getCapability(IBloodPactCapability.CAPABILITY, null);
            if (cap != null && cap.getBloodPactEffect() != null && cap.getBloodPactEffect().isActive()) {
                int madness = cap.getBloodPactEffect().getMadness();
                int width = event.getResolution().getScaledWidth();
                int height = event.getResolution().getScaledHeight();
                int left = width / 2 - 91;
                
                // Clock variables
                int remainingTicks = cap.getBloodPactEffect().getRemainingTicks();
                int maxTicks = (int) (com.x4yi.lethalweaponry.config.ServerConfig.katanaBloodPactBaseDurationSeconds * 20);
                float timePct = Math.min(1.0f, Math.max(0.0f, (float) remainingTicks / maxTicks));
                
                // Determine heights. The clock will sit directly above the madness bar.
                int texSize = 32;
                int clockRadius = texSize / 2;
                int clockDiameter = texSize;
                
                // We draw the Madness Bar just above the highest right-side vanilla HUD element (armor/food/air).
                // left_height already contains this offset by the time CHAT event runs.
                int top = height - net.minecraftforge.client.GuiIngameForge.left_height - 12; 
                
                // Clock Y is positioned exactly above the madness bar
                int clockCenterY = top - clockRadius - 2;
                int clockCenterX = left + 40; // 40 is center of the 81-pixel madness bar

                GlStateManager.pushMatrix();
                GlStateManager.disableDepth(); // Prevent Z-fighting with GUI elements
                GlStateManager.enableBlend();
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                mc.getTextureManager().bindTexture(BLOOD_CLOCK_TEX);
                
                int drawX = clockCenterX - clockRadius;
                int drawY = clockCenterY - clockRadius;
                
                // Draw empty orb background using custom sized texture
                net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(drawX, drawY, 0, 0, texSize, texSize, 64, 32);
                
                if (timePct > 0) {
                    // Draw full orb foreground as a radial pie slice (Osu! legacy timer style)
                    float uCenter = 0.75f; // Center of the full orb in the 64x32 texture
                    float vCenter = 0.5f;
                    float uRadius = 0.25f; // 16 / 64
                    float vRadius = 0.5f;  // 16 / 32

                    net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
                    net.minecraft.client.renderer.BufferBuilder buffer = tessellator.getBuffer();
                    
                    GlStateManager.disableCull(); // Fix for backface culling issues due to GUI coordinate winding!
                    buffer.begin(org.lwjgl.opengl.GL11.GL_TRIANGLE_FAN, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
                    
                    // Center vertex
                    buffer.pos(clockCenterX, clockCenterY, 0).tex(uCenter, vCenter).endVertex();

                    // Osu! legacy timer starts full and drains clockwise. 
                    // To do this, the drawn pie (filled part) should shrink.
                    // The empty part grows from 12 o'clock clockwise.
                    // So the filled part is from `(360 * (1 - timePct))` to 360.
                    int startAngle = (int) (360 * (1.0f - timePct));
                    for (int i = startAngle; i <= 360; i += 5) {
                        double angle = Math.toRadians(i - 90); // 12 o'clock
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
                
                // Draw text in center
                String timeStr = String.format("%.1f", remainingTicks / 20.0f);
                int textWidth = mc.fontRenderer.getStringWidth(timeStr);
                // Scale text down a bit to fit inside nicely
                GlStateManager.pushMatrix();
                GlStateManager.translate(clockCenterX, clockCenterY, 0);
                float textScale = 0.65f;
                GlStateManager.scale(textScale, textScale, 1.0f);
                mc.fontRenderer.drawStringWithShadow(timeStr, -textWidth / 2f, -3.5f, 0xFF3333);
                GlStateManager.popMatrix();
                
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
                GlStateManager.enableDepth(); // Re-enable depth testing

                // Now draw Madness Bar
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                mc.getTextureManager().bindTexture(MADNESS_HUD_TEX);
                this.drawTexturedModalRect(left, top, 0, 0, 81, 9);
                float fillPct = Math.min(1.0f, madness / 100.0f);
                int fillWidth = (int)(fillPct * 81);
                if (fillWidth > 0) {
                    this.drawTexturedModalRect(left, top, 0, 10, fillWidth, 9);
                }
                int markerX = (int)(81 * 0.60f);
                this.drawTexturedModalRect(left + markerX - 1, top, markerX - 1, 20, 4, 9);
                mc.getTextureManager().bindTexture(Gui.ICONS);
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }
    }
}