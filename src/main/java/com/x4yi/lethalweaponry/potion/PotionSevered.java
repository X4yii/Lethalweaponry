package com.x4yi.lethalweaponry.potion;
import com.x4yi.lethalweaponry.LethalWeaponry;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
public class PotionSevered extends Potion {
    public PotionSevered() {
        super(true, 0x555555);
        this.setRegistryName(new ResourceLocation(LethalWeaponry.MODID, "severed"));
        this.setPotionName("effect.lethalweaponry.severed");
        this.setIconIndex(0, 0);
        this.registerPotionAttributeModifier(SharedMonsterAttributes.ARMOR, "e4b3e6c0-6b6f-4c12-a7d5-d81b9b4a4c5e", -0.25D, 2);
        this.registerPotionAttributeModifier(SharedMonsterAttributes.ARMOR_TOUGHNESS, "b2a1a4c0-6b6f-4c12-a7d5-d81b9b4a4c5e", -0.25D, 2);
    }
    @Override
    public boolean isReady(int duration, int amplifier) {
        return false;
    }
}