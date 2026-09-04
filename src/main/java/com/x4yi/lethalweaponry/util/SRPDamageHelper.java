package com.x4yi.lethalweaponry.util;
import com.x4yi.lethalweaponry.compat.CompatManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
public class SRPDamageHelper {
    public static final String SRP_DAMAGE_TYPE = "srparasites:bleed";
    public static boolean isParasite(EntityLivingBase entity) {
        return CompatManager.parasites.isParasite(entity);
    }
    public static DamageSource getKatanaDamageSource(EntityPlayer player, EntityLivingBase target) {
        return CompatManager.parasites.getKatanaDamageSource(player, target);
    }
    public static DamageSource getKatanaFatalityDamageSource(EntityPlayer player, EntityLivingBase target) {
        return CompatManager.parasites.getKatanaFatalityDamageSource(player, target);
    }
    public static DamageSource getKatanaMagicSource(EntityPlayer player, EntityLivingBase target) {
        return CompatManager.parasites.getKatanaMagicSource(player, target);
    }
    public static boolean isSRPDamage(DamageSource source) {
        return CompatManager.parasites.isSRPDamage(source);
    }
}