package com.x4yi.lethalweaponry.compat;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

public interface IParasiteCompat {
    boolean isParasite(EntityLivingBase entity);
    DamageSource getKatanaDamageSource(EntityPlayer player, EntityLivingBase target);
    DamageSource getKatanaFatalityDamageSource(EntityPlayer player, EntityLivingBase target);
    DamageSource getKatanaMagicSource(EntityPlayer player, EntityLivingBase target);
    boolean isSRPDamage(DamageSource source);
}
