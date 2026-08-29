package com.x4yi.lethalweaponry.init;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.potion.StunPotion;
import com.x4yi.lethalweaponry.potion.TornPotion;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;
@Mod.EventBusSubscriber(modid = LethalWeaponry.MODID)
public class ModPotions {
    public static Potion STUN;
    public static Potion TORN;
    public static Potion SEVERED;
    public static Potion MINOR_SEVERED;

    @SubscribeEvent
    public static void onPotionRegister(RegistryEvent.Register<Potion> event) {
        IForgeRegistry<Potion> registry = event.getRegistry();
        STUN = new StunPotion();
        TORN = new TornPotion();
        SEVERED = new com.x4yi.lethalweaponry.potion.PotionSevered();
        MINOR_SEVERED = new com.x4yi.lethalweaponry.potion.PotionMinorSevered();
        registry.register(STUN);
        registry.register(TORN);
        registry.register(SEVERED);
        registry.register(MINOR_SEVERED);
    }
}