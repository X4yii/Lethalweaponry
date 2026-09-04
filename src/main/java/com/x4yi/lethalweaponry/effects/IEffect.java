package com.x4yi.lethalweaponry.effects;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.EntityLivingBase;

public interface IEffect<T extends EntityLivingBase> {
    void tick(T target);
    boolean isActive();
    NBTTagCompound serializeNBT();
    void deserializeNBT(NBTTagCompound nbt);
}
