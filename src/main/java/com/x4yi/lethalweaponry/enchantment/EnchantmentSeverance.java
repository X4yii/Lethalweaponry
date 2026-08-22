package com.x4yi.lethalweaponry.enchantment;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.config.EnchantmentConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
public class EnchantmentSeverance extends Enchantment {
    public EnchantmentSeverance() {
        super(Rarity.UNCOMMON, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
        this.setName("lethalweaponry.severance");
        this.setRegistryName(LethalWeaponry.MODID, "severance");
    }
    @Override
    public int getMinEnchantability(int enchantmentLevel) {
        return 10 + (enchantmentLevel - 1) * 10;
    }
    @Override
    public int getMaxEnchantability(int enchantmentLevel) {
        return super.getMinEnchantability(enchantmentLevel) + 50;
    }
    @Override
    public int getMaxLevel() {
        return EnchantmentConfig.severanceMaxLevel;
    }
    @Override
    public boolean isTreasureEnchantment() {
        return false;
    }
}