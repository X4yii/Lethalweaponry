package com.x4yi.lethalweaponry.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.List;

public class EntityScytheSlash extends Entity {
    
    private EntityPlayer caster;
    private float damage;
    private int lifeTime = 0;
    private final int MAX_LIFETIME = 10;
    
    public EntityScytheSlash(World worldIn) {
        super(worldIn);
        this.setSize(4.0F, 1.0F);
        this.ignoreFrustumCheck = true;
    }
    
    public EntityScytheSlash(World worldIn, EntityPlayer caster, float damage) {
        this(worldIn);
        this.caster = caster;
        this.damage = damage;
        this.setPosition(caster.posX, caster.posY + caster.height / 2.0F, caster.posZ);
        this.rotationYaw = caster.rotationYaw;
        this.rotationPitch = caster.rotationPitch;
        
        // Move it slightly forward
        double forwardX = -Math.sin(Math.toRadians(this.rotationYaw)) * 2.0;
        double forwardZ = Math.cos(Math.toRadians(this.rotationYaw)) * 2.0;
        this.setPosition(this.posX + forwardX, this.posY, this.posZ + forwardZ);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        lifeTime++;
        
        if (lifeTime == 2 && !world.isRemote && caster != null) {
            // Apply damage in the AABB
            AxisAlignedBB aabb = this.getEntityBoundingBox().grow(1.5, 1.0, 1.5);
            List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
            for (EntityLivingBase target : targets) {
                if (target != caster && !target.isDead) {
                    target.attackEntityFrom(DamageSource.causePlayerDamage(caster), damage);
                }
            }
            // Sweep sound
            world.playSound(null, this.posX, this.posY, this.posZ, net.minecraft.init.SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, net.minecraft.util.SoundCategory.PLAYERS, 1.0F, 1.2F);
        }
        
        if (lifeTime > MAX_LIFETIME) {
            this.setDead();
        }
    }

    public int getLifeTime() {
        return lifeTime;
    }
    
    public int getMaxLifeTime() {
        return MAX_LIFETIME;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        this.lifeTime = compound.getInteger("LifeTime");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("LifeTime", this.lifeTime);
    }
}
