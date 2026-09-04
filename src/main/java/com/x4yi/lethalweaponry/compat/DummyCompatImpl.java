package com.x4yi.lethalweaponry.compat;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;

public class DummyCompatImpl implements IParasiteCompat {
    @Override
    public boolean isParasite(EntityLivingBase entity) {
        return false;
    }

    @Override
    public DamageSource getKatanaDamageSource(EntityPlayer player, EntityLivingBase target) {
        return DamageSource.causePlayerDamage(player);
    }

    @Override
    public DamageSource getKatanaFatalityDamageSource(EntityPlayer player, EntityLivingBase target) {
        return new EntityDamageSource("player", player).setDamageBypassesArmor();
    }

    @Override
    public DamageSource getKatanaMagicSource(EntityPlayer player, EntityLivingBase target) {
        if (player != null) {
            return new EntityDamageSource("magic", player).setDamageBypassesArmor().setMagicDamage();
        }
        return DamageSource.MAGIC;
    }

    @Override
    public boolean isSRPDamage(DamageSource source) {
        return false;
    }
}
