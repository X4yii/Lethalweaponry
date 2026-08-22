package com.x4yi.lethalweaponry.event.handler;
import com.x4yi.lethalweaponry.config.EnchantmentConfig;
import com.x4yi.lethalweaponry.init.ModEnchantments;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.Map;
public class EnchantmentClampHandler {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        EntityPlayer player = event.player;
        if (player.ticksExisted % 20 != 0) return;
        clampInventory(player.inventory.mainInventory);
        clampInventory(player.inventory.armorInventory);
        clampInventory(player.inventory.offHandInventory);
    }
    private void clampInventory(Iterable<ItemStack> inventory) {
        for (ItemStack stack : inventory) {
            if (stack == null || stack.isEmpty()) continue;
            if (stack.getItem() instanceof ItemEnchantedBook) {
                clampStoredEnchantments(stack);
            } else if (stack.isItemEnchanted()) {
                clampRegularEnchantments(stack);
            }
        }
    }
    private void clampRegularEnchantments(ItemStack stack) {
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
        boolean changed = false;
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            Enchantment ench = entry.getKey();
            int level = entry.getValue();
            int maxLevel = getMaxLevelForEnchantment(ench);
            if (maxLevel != -1 && level > maxLevel) {
                entry.setValue(maxLevel);
                changed = true;
            }
        }
        if (changed) {
            EnchantmentHelper.setEnchantments(enchants, stack);
        }
    }
    private void clampStoredEnchantments(ItemStack stack) {
        NBTTagList stored = ItemEnchantedBook.getEnchantments(stack);
        if (stored == null || stored.hasNoTags()) return;
        boolean changed = false;
        for (int i = 0; i < stored.tagCount(); i++) {
            NBTTagCompound tag = stored.getCompoundTagAt(i);
            int id = tag.getShort("id");
            int level = tag.getShort("lvl");
            Enchantment ench = Enchantment.getEnchantmentByID(id);
            if (ench != null) {
                int maxLevel = getMaxLevelForEnchantment(ench);
                if (maxLevel != -1 && level > maxLevel) {
                    tag.setShort("lvl", (short) maxLevel);
                    changed = true;
                }
            }
        }
    }
    private int getMaxLevelForEnchantment(Enchantment ench) {
        if (ench == ModEnchantments.DEVOLUTION) return EnchantmentConfig.devolutionMaxLevel;
        if (ench == ModEnchantments.HEMOPHILIA) return EnchantmentConfig.hemophiliaMaxLevel;
        if (ench == ModEnchantments.SOUL_HARVEST) return EnchantmentConfig.soulHarvestMaxLevel;
        if (ench == ModEnchantments.SEVERANCE) return EnchantmentConfig.severanceMaxLevel;
        return -1;
    }
}