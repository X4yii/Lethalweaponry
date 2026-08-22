package com.x4yi.lethalweaponry.init;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.enchantment.EnchantmentDevolution;
import net.minecraft.enchantment.Enchantment;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.List;
@Mod.EventBusSubscriber(modid = LethalWeaponry.MODID)
public class ModEnchantments {
    public static final List<Enchantment> ENCHANTMENTS = new ArrayList<>();
    public static Enchantment DEVOLUTION;
    public static final Enchantment HEMOPHILIA = new com.x4yi.lethalweaponry.enchantment.EnchantmentHemophilia();
    public static final Enchantment SOUL_HARVEST = new com.x4yi.lethalweaponry.enchantment.EnchantmentSoulHarvest();
    public static final Enchantment SEVERANCE = new com.x4yi.lethalweaponry.enchantment.EnchantmentSeverance();
    static {
        ENCHANTMENTS.add(HEMOPHILIA);
        ENCHANTMENTS.add(SOUL_HARVEST);
        ENCHANTMENTS.add(SEVERANCE);
        if (Loader.isModLoaded("srparasites")) {
            DEVOLUTION = new EnchantmentDevolution();
            ENCHANTMENTS.add(DEVOLUTION);
        }
    }
    @SubscribeEvent
    public static void onEnchantmentRegister(RegistryEvent.Register<Enchantment> event) {
        ENCHANTMENTS.forEach(event.getRegistry()::register);
    }
}