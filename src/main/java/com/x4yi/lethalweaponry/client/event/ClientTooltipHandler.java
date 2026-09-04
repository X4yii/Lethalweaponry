package com.x4yi.lethalweaponry.client.event;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public class ClientTooltipHandler {
    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        List<String> tooltip = event.getToolTip();
        java.util.Map<net.minecraft.enchantment.Enchantment, Integer> enchants = net.minecraft.enchantment.EnchantmentHelper.getEnchantments(stack);
        for (java.util.Map.Entry<net.minecraft.enchantment.Enchantment, Integer> entry : enchants.entrySet()) {
            net.minecraft.enchantment.Enchantment ench = entry.getKey();
            int lvl = entry.getValue();
            String translatedName = ench.getTranslatedName(lvl);
            for (int i = 0; i < tooltip.size(); i++) {
                String lineWithoutFormat = TextFormatting.getTextWithoutFormattingCodes(tooltip.get(i));
                String translatedWithoutFormat = TextFormatting.getTextWithoutFormattingCodes(translatedName);
                if (lineWithoutFormat != null && lineWithoutFormat.equals(translatedWithoutFormat)) {
                    if (ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentDevolution) {
                        int points = com.x4yi.lethalweaponry.config.EnchantmentConfig.getDevolutionPointsForLevel(lvl);
                        int chance = (int)(com.x4yi.lethalweaponry.config.EnchantmentConfig.devolutionChance * 100);
                        String suffix = String.format(" (-%d ADP / %d%%)", points, chance);
                        tooltip.set(i, TextFormatting.GOLD + translatedWithoutFormat + TextFormatting.GRAY + suffix);
                    } else if (ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentHemophilia) {
                        float dmg = com.x4yi.lethalweaponry.config.EnchantmentConfig.getHemophiliaDamagePercentForLevel(lvl) * 100;
                        float boss = com.x4yi.lethalweaponry.config.EnchantmentConfig.hemophiliaBossModifier * 100;
                        String suffix = String.format(" (%.1f%% HP / %.0f%% Boss)", dmg, boss);
                        tooltip.set(i, TextFormatting.GOLD + translatedWithoutFormat + TextFormatting.GRAY + suffix);
                    } else if (ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentSoulHarvest) {
                        float chance = com.x4yi.lethalweaponry.config.EnchantmentConfig.getSoulHarvestChanceForLevel(lvl);
                        float min = com.x4yi.lethalweaponry.config.EnchantmentConfig.soulHarvestMinHeal * 100;
                        float max = com.x4yi.lethalweaponry.config.EnchantmentConfig.soulHarvestMaxHeal * 100;
                        String suffix = String.format(" (%.0f%% / %.0f-%.0f%% HP)", chance * 100, min, max);
                        tooltip.set(i, TextFormatting.GOLD + translatedWithoutFormat + TextFormatting.GRAY + suffix);
                    } else if (ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentSeverance) {
                        float dur = com.x4yi.lethalweaponry.config.EnchantmentConfig.getSeveranceDurationForLevel(lvl);
                        String suffix = String.format(" (%.1fs)", dur);
                        tooltip.set(i, TextFormatting.GOLD + translatedWithoutFormat + TextFormatting.GRAY + suffix);
                    }
                    if (ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentDevolution ||
                        ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentHemophilia ||
                        ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentSoulHarvest ||
                        ench instanceof com.x4yi.lethalweaponry.enchantment.EnchantmentSeverance) {
                        boolean showDesc = stack.getItem() == net.minecraft.init.Items.ENCHANTED_BOOK || org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_LSHIFT) || org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_RSHIFT);
                        if (showDesc) {
                            String desc = net.minecraft.client.resources.I18n.format(ench.getName() + ".desc");
                            tooltip.add(i + 1, TextFormatting.DARK_GRAY + "" + TextFormatting.ITALIC + desc);
                        } else {
                            tooltip.add(i + 1, TextFormatting.DARK_GRAY + net.minecraft.client.resources.I18n.format("tooltip.lethalweaponry.hold_shift"));
                        }
                    }
                    break;
                }
            }
        }
        if (!(stack.getItem() instanceof com.x4yi.lethalweaponry.item.base.ItemHammer) &&
            !(stack.getItem() instanceof com.x4yi.lethalweaponry.item.base.ItemKatanaBase) &&
            !(stack.getItem() instanceof com.x4yi.lethalweaponry.item.base.ItemScytheBase) &&
            !(stack.getItem() instanceof com.x4yi.lethalweaponry.item.base.ItemChainBladeBase)) {
            return;
        }
        String mainHandHeader = net.minecraft.client.resources.I18n.format("item.modifiers.mainhand");
        int mainHandIndex = -1;
        for (int i = 0; i < tooltip.size(); i++) {
            String line = TextFormatting.getTextWithoutFormattingCodes(tooltip.get(i));
            if (line != null && (line.equals(mainHandHeader) || line.toLowerCase().contains("main hand") || line.toLowerCase().contains("mainhand"))) {
                mainHandIndex = i;
                break;
            }
        }
        if (mainHandIndex != -1) {
            int headerStart = mainHandIndex;
            if (mainHandIndex > 0 && TextFormatting.getTextWithoutFormattingCodes(tooltip.get(mainHandIndex - 1)).trim().isEmpty()) {
                headerStart = mainHandIndex - 1;
            }
            int removeCount = 0;
            for (int i = headerStart; i < tooltip.size(); i++) {
                String line = TextFormatting.getTextWithoutFormattingCodes(tooltip.get(i)).trim();
                if (i == headerStart || i == mainHandIndex || line.isEmpty() || line.startsWith("+") || line.startsWith("-") || line.contains("Attack Damage") || line.contains("Attack Speed") || line.contains("Daño") || line.contains("Velocidad")) {
                    removeCount++;
                } else {
                    break;
                }
            }
            for (int i = 0; i < removeCount; i++) {
                tooltip.remove(headerStart);
            }
        }
    }
}