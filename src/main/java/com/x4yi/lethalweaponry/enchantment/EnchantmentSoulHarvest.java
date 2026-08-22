package com.x4yi.lethalweaponry.enchantment;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.config.EnchantmentConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
public class EnchantmentSoulHarvest extends Enchantment {
    public EnchantmentSoulHarvest() {
        super(Rarity.RARE, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
        this.setName("lethalweaponry.soul_harvest");
        this.setRegistryName(LethalWeaponry.MODID, "soul_harvest");
    }
    @Override
    public int getMinEnchantability(int enchantmentLevel) {
        return 15 + (enchantmentLevel - 1) * 10;
    }
    @Override
    public int getMaxEnchantability(int enchantmentLevel) {
        return super.getMinEnchantability(enchantmentLevel) + 50;
    }
    @Override
    public int getMaxLevel() {
        return EnchantmentConfig.soulHarvestMaxLevel;
    }
    @Override
    public boolean isTreasureEnchantment() {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(net.minecraft.item.ItemStack stack) {
        return this.canApply(stack);
    }

    @Override
    public boolean canApply(net.minecraft.item.ItemStack stack) {
        net.minecraft.item.Item item = stack.getItem();
        if (item instanceof net.minecraft.item.ItemPickaxe || item instanceof net.minecraft.item.ItemAxe || 
            item instanceof net.minecraft.item.ItemSpade || item instanceof net.minecraft.item.ItemHoe) {
            return false;
        }
        String itemName = item.getRegistryName() != null ? item.getRegistryName().getResourcePath().toLowerCase() : "";
        String className = item.getClass().getSimpleName().toLowerCase();
        if (itemName.contains("gun") || itemName.contains("rifle") || itemName.contains("pistol") || 
            itemName.contains("firearm") || itemName.contains("shotgun") || itemName.contains("revolver") ||
            className.contains("gun") || className.contains("rifle") || className.contains("pistol") || 
            className.contains("firearm") || className.contains("shotgun") || className.contains("revolver")) {
            return false;
        }
        if (item instanceof net.minecraft.item.ItemSword || item instanceof net.minecraft.item.ItemBow) {
            return true;
        }
        com.google.common.collect.Multimap<String, net.minecraft.entity.ai.attributes.AttributeModifier> modifiers = item.getItemAttributeModifiers(net.minecraft.inventory.EntityEquipmentSlot.MAINHAND);
        if (modifiers != null && modifiers.containsKey(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE.getName())) {
            return true;
        }
        return false;
    }
}