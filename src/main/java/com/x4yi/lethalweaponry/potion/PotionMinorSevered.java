package com.x4yi.lethalweaponry.potion;

import com.x4yi.lethalweaponry.LethalWeaponry;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

public class PotionMinorSevered extends Potion {
    public PotionMinorSevered() {
        super(true, 0x666666);
        this.setRegistryName(new ResourceLocation(LethalWeaponry.MODID, "minor_severed"));
        this.setPotionName("effect.lethalweaponry.minor_severed");
        this.setIconIndex(0, 0);
        this.registerPotionAttributeModifier(SharedMonsterAttributes.ARMOR, "e4b3e6c0-6b6f-4c12-a7d5-d81b9b4a4c5f", -0.15D, 2);
        this.registerPotionAttributeModifier(SharedMonsterAttributes.ARMOR_TOUGHNESS, "b2a1a4c0-6b6f-4c12-a7d5-d81b9b4a4c5f", -0.15D, 2);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return false;
    }
}
