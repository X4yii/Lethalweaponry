package com.x4yi.lethalweaponry.potion;
import com.x4yi.lethalweaponry.LethalWeaponry;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
public class TornPotion extends Potion {
    public TornPotion() {
        super(true, 0x8A0303);
        setPotionName("effect.lethalweaponry.torn");
        setRegistryName(new ResourceLocation(LethalWeaponry.MODID, "torn"));
    }
    @Override
    public boolean hasStatusIcon() {
        return false;
    }
    @Override
    public boolean shouldRender(PotionEffect effect) {
        return false;
    }
    @Override
    public boolean shouldRenderInvText(PotionEffect effect) {
        return false;
    }
    @Override
    public boolean shouldRenderHUD(PotionEffect effect) {
        return false;
    }
}