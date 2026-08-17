package com.x4yi.lethalweaponry.init;

import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.entity.EntityChainBlade;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraft.util.ResourceLocation;

import com.x4yi.lethalweaponry.entity.EntityEssenceOrb;
import com.x4yi.lethalweaponry.entity.EntityScytheSlash;

public class ModEntities {
    private static int entityId = 0;

    public static void registerEntities() {
        EntityRegistry.registerModEntity(new ResourceLocation(LethalWeaponry.MODID, "chainblade_projectile"), EntityChainBlade.class, "ChainBladeProjectile", entityId++, LethalWeaponry.instance, 64, 3, true);
        EntityRegistry.registerModEntity(new ResourceLocation(LethalWeaponry.MODID, "scythe_slash"), EntityScytheSlash.class, "ScytheSlash", entityId++, LethalWeaponry.instance, 64, 3, true);
        EntityRegistry.registerModEntity(new ResourceLocation(LethalWeaponry.MODID, "essence_orb"), EntityEssenceOrb.class, "EssenceOrb", entityId++, LethalWeaponry.instance, 64, 3, true);
    }
}
