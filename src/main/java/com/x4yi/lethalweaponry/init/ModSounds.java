package com.x4yi.lethalweaponry.init;
import com.x4yi.lethalweaponry.LethalWeaponry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid = LethalWeaponry.MODID)
public class ModSounds {
    public static SoundEvent FATALITY_TEAR;
    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        FATALITY_TEAR = registerSound("fatality_tear");
        event.getRegistry().registerAll(FATALITY_TEAR);
    }
    private static SoundEvent registerSound(String name) {
        ResourceLocation location = new ResourceLocation(LethalWeaponry.MODID, name);
        SoundEvent event = new SoundEvent(location);
        event.setRegistryName(location);
        return event;
    }
}