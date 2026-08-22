package com.x4yi.lethalweaponry.enchantment;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.config.EnchantmentConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import com.x4yi.lethalweaponry.item.katana.KatanaItem;
public class EnchantmentHemophilia extends Enchantment {
    public EnchantmentHemophilia() {
        super(Rarity.RARE, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
        this.setName("lethalweaponry.hemophilia");
        this.setRegistryName(LethalWeaponry.MODID, "hemophilia");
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
        return EnchantmentConfig.hemophiliaMaxLevel;
    }
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return stack.getItem() instanceof KatanaItem;
    }
    @Override
    public boolean canApply(ItemStack stack) {
        return stack.getItem() instanceof KatanaItem;
    }
    @Override
    public boolean isTreasureEnchantment() {
        return false;
    }
}