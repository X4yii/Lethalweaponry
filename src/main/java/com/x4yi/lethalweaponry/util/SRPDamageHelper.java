package com.x4yi.lethalweaponry.util;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.fml.common.Loader;
public class SRPDamageHelper {
    public static final String SRP_DAMAGE_TYPE = "srparasites:bleed";
    public static boolean isParasite(EntityLivingBase entity) {
        if (entity == null) return false;
        if (Loader.isModLoaded("srparasites")) {
            return entity.getClass().getName().contains("scapeandrunparasites");
        }
        return false;
    }
    public static DamageSource getKatanaDamageSource(EntityPlayer player, EntityLivingBase target) {
        if (com.x4yi.lethalweaponry.config.ServerConfig.katanaIgnoresAdaptation && isParasite(target)) {
            return new EntityDamageSource(SRP_DAMAGE_TYPE, player).setDamageBypassesArmor().setDamageIsAbsolute();
        }
        return DamageSource.causePlayerDamage(player);
    }
    public static DamageSource getKatanaFatalityDamageSource(EntityPlayer player, EntityLivingBase target) {
        if (com.x4yi.lethalweaponry.config.ServerConfig.katanaIgnoresAdaptation && isParasite(target)) {
            return new EntityDamageSource(SRP_DAMAGE_TYPE, player).setDamageBypassesArmor().setDamageIsAbsolute();
        }
        return new EntityDamageSource("player", player).setDamageBypassesArmor();
    }
    public static DamageSource getKatanaMagicSource(EntityPlayer player, EntityLivingBase target) {
        if (com.x4yi.lethalweaponry.config.ServerConfig.katanaIgnoresAdaptation && isParasite(target)) {
            if (player != null) {
                return new EntityDamageSource(SRP_DAMAGE_TYPE, player).setDamageBypassesArmor().setDamageIsAbsolute().setMagicDamage();
            } else {
                return new DamageSource(SRP_DAMAGE_TYPE).setDamageBypassesArmor().setDamageIsAbsolute().setMagicDamage();
            }
        }
        if (player != null) {
            return new EntityDamageSource("magic", player).setDamageBypassesArmor().setMagicDamage();
        }
        return DamageSource.MAGIC;
    }
    public static boolean isSRPDamage(DamageSource source) {
        return source != null && SRP_DAMAGE_TYPE.equals(source.getDamageType());
    }
}