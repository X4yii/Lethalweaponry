package com.x4yi.lethalweaponry.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.EntityDamageSource;

public class DamageSourceBloodPactParticle extends EntityDamageSource {
    public DamageSourceBloodPactParticle(Entity source) {
        super("bloodPactParticle", source);
        this.setDamageBypassesArmor();
        this.setDamageIsAbsolute();
        this.setMagicDamage();
    }
}
