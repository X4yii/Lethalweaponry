package com.x4yi.lethalweaponry.entity;

import com.x4yi.lethalweaponry.item.base.ItemScytheBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityEssenceOrb extends Entity {
    
    private int age = 0;
    private EntityPlayer targetPlayer;
    private int value = 5;
    
    public EntityEssenceOrb(World worldIn) {
        super(worldIn);
        this.setSize(0.5F, 0.5F);
    }
    
    public EntityEssenceOrb(World worldIn, double x, double y, double z, int value) {
        this(worldIn);
        this.setPosition(x, y, z);
        this.value = value;
        this.motionX = (Math.random() - 0.5) * 0.4;
        this.motionY = Math.random() * 0.4 + 0.2;
        this.motionZ = (Math.random() - 0.5) * 0.4;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        
        this.motionY -= 0.03D; // Gravity
        
        if (targetPlayer == null || targetPlayer.isDead) {
            targetPlayer = this.world.getClosestPlayerToEntity(this, 8.0D);
        }
        
        if (targetPlayer != null) {
            double dx = targetPlayer.posX - this.posX;
            double dy = targetPlayer.posY + (double)targetPlayer.getEyeHeight() / 2.0D - this.posY;
            double dz = targetPlayer.posZ - this.posZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            
            if (dist < 8.0D) {
                double speed = 1.0D - (dist / 8.0D);
                this.motionX += dx / dist * speed * 0.1D;
                this.motionY += dy / dist * speed * 0.1D;
                this.motionZ += dz / dist * speed * 0.1D;
            }
        }
        
        this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        
        this.motionX *= 0.98D;
        this.motionY *= 0.98D;
        this.motionZ *= 0.98D;
        
        if (this.onGround) {
            this.motionY *= -0.5D;
        }
        
        this.age++;
        if (this.age >= 6000) {
            this.setDead();
        }
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (!this.world.isRemote && this.age > 10) {
            ItemStack main = player.getHeldItemMainhand();
            if (main.getItem() instanceof ItemScytheBase) {
                ItemScytheBase scythe = (ItemScytheBase) main.getItem();
                scythe.addEssence(main, this.value);
                this.world.playSound(null, player.posX, player.posY, player.posZ, net.minecraft.init.SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, net.minecraft.util.SoundCategory.PLAYERS, 0.2F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
                this.setDead();
            }
        }
    }

    public int getAge() {
        return age;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        this.age = compound.getInteger("Age");
        this.value = compound.getInteger("Value");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("Age", this.age);
        compound.setInteger("Value", this.value);
    }
}
