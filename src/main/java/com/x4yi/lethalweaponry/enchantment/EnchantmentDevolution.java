package com.x4yi.lethalweaponry.enchantment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import com.x4yi.lethalweaponry.item.warhammer.WarHammerItem;
import com.x4yi.lethalweaponry.item.katana.KatanaItem;
import com.x4yi.lethalweaponry.item.scythe.ScytheItem;
import com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem;
public class EnchantmentDevolution extends Enchantment {
    public EnchantmentDevolution() {
        super(Rarity.RARE, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
        this.setRegistryName("devolution");
        this.setName("devolution");
    }
    @Override
    public int getMinLevel() {
        return 1;
    }
    @Override
    public int getMaxLevel() {
        return com.x4yi.lethalweaponry.config.EnchantmentConfig.devolutionMaxLevel;
    }
    @Override
    public int getMinEnchantability(int enchantmentLevel) {
        return 1 + (enchantmentLevel - 1) * 11;
    }
    @Override
    public int getMaxEnchantability(int enchantmentLevel) {
        return this.getMinEnchantability(enchantmentLevel) + 20;
    }
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return this.canApply(stack);
    }
    @Override
    public boolean canApply(ItemStack stack) {
        if (stack.getItem() instanceof ItemSword ||
            stack.getItem() instanceof WarHammerItem ||
            stack.getItem() instanceof KatanaItem ||
            stack.getItem() instanceof ScytheItem ||
            stack.getItem() instanceof ChainBladeItem) {
            return true;
        }
        return false;
    }
}