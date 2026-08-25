package com.x4yi.lethalweaponry.init;
import com.x4yi.lethalweaponry.LethalWeaponry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
public class ModCreativeTabs {
    public static final CreativeTabs HAMMERS_UNBOUND = new CreativeTabs(LethalWeaponry.MODID + ".hammers") {
        @Override
        public ItemStack getTabIconItem() {
            Item warhammerDiamond = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation(LethalWeaponry.MODID, "warhammer_diamond"));
            return warhammerDiamond != null ? new ItemStack(warhammerDiamond) : ItemStack.EMPTY;
        }
        @Override
        @SideOnly(Side.CLIENT)
        public void displayAllRelevantItems(NonNullList<ItemStack> items) {
            addIfNotNull(items, "lethal_forge");
            addIfNotNull(items, "warhammer_wood");
            addIfNotNull(items, "warhammer_stone");
            addIfNotNull(items, "warhammer_iron");
            addIfNotNull(items, "warhammer_gold");
            addIfNotNull(items, "warhammer_diamond");
            addIfNotNull(items, "katana_wood");
            addIfNotNull(items, "katana_stone");
            addIfNotNull(items, "katana_iron");
            addIfNotNull(items, "katana_gold");
            addIfNotNull(items, "katana_diamond");
            addIfNotNull(items, "scythe_wood");
            addIfNotNull(items, "scythe_stone");
            addIfNotNull(items, "scythe_iron");
            addIfNotNull(items, "scythe_gold");
            addIfNotNull(items, "scythe_diamond");
            addIfNotNull(items, "chainblade_wood");
            addIfNotNull(items, "chainblade_stone");
            addIfNotNull(items, "chainblade_iron");
            addIfNotNull(items, "chainblade_gold");
            addIfNotNull(items, "chainblade_diamond");
        }
        private void addIfNotNull(NonNullList<ItemStack> items, String name) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(LethalWeaponry.MODID, name));
            if (item != null) {
                items.add(new ItemStack(item));
            }
        }
    };
}