package com.x4yi.lethalweaponry.item.chainblade;
import com.x4yi.lethalweaponry.config.HammerMaterialData;
import com.x4yi.lethalweaponry.config.ChainBladeConfig;
import com.x4yi.lethalweaponry.init.ModCreativeTabs;
import com.x4yi.lethalweaponry.item.base.ItemChainBladeBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EntityEquipmentSlot;
import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import java.util.UUID;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import java.util.List;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import com.x4yi.lethalweaponry.entity.EntityChainBlade;
import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import java.util.UUID;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import javax.annotation.Nullable;
public class ChainBladeItem extends ItemChainBladeBase {
    public ChainBladeItem(String materialName, HammerMaterialData data) {
        super(materialName, data);
        setCreativeTab(ModCreativeTabs.HAMMERS_UNBOUND);
        this.addPropertyOverride(new ResourceLocation("thrown"), new net.minecraft.item.IItemPropertyGetter() {
            @SideOnly(Side.CLIENT)
            public float apply(ItemStack stack, @Nullable World worldIn, @Nullable EntityLivingBase entityIn) {
                long lastThrowTime = getLastThrowTime(stack);
                if (lastThrowTime > 0) {
                    World w = worldIn != null ? worldIn : (entityIn != null ? entityIn.world : null);
                    if (w == null) w = net.minecraft.client.Minecraft.getMinecraft().world;
                    if (w != null) {
                        long currentTime = w.getTotalWorldTime();
                        if (currentTime - lastThrowTime < 100) {
                            return 1.0F;
                        }
                    }
                }
                return 0.0F;
            }
        });
    }
    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        return true;
    }
    @Override
    public boolean onEntitySwing(EntityLivingBase entityLiving, ItemStack stack) {
        if (entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entityLiving;
            if (!player.world.isRemote && !player.isSneaking()) {
                long currentTime = player.world.getTotalWorldTime();
                long lastThrowTime = getLastThrowTime(stack);
                if (currentTime >= lastThrowTime + 100 || lastThrowTime == 0) {
                    throwBlade(player.world, player, stack, false);
                    setLastThrowTime(stack, currentTime);
                }
            }
        }
        return false;
    }
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        boolean dualWielding = !player.getHeldItemMainhand().isEmpty() && player.getHeldItemMainhand().getItem() instanceof ChainBladeItem &&
                               !player.getHeldItemOffhand().isEmpty() && player.getHeldItemOffhand().getItem() instanceof ChainBladeItem;
        if (player.isSneaking() && dualWielding && com.x4yi.lethalweaponry.config.ServerConfig.chainBladeEnableJumpHit) {
            if (hand == EnumHand.MAIN_HAND) {
                long currentTime = world.getTotalWorldTime();
                ItemStack mainStack = player.getHeldItemMainhand();
                ItemStack offStack = player.getHeldItemOffhand();
                long lastThrowMain = getLastThrowTime(mainStack);
                long lastThrowOff = getLastThrowTime(offStack);
                if ((currentTime >= lastThrowMain + 100 || lastThrowMain == 0) && (currentTime >= lastThrowOff + 100 || lastThrowOff == 0)) {
                    performJumpHit(world, player);
                    setLastThrowTime(mainStack, currentTime);
                    setLastThrowTime(offStack, currentTime);
                    player.swingArm(EnumHand.MAIN_HAND);
                    player.swingArm(EnumHand.OFF_HAND);
                }
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        if (hand == EnumHand.MAIN_HAND && !player.isSneaking()) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        if (!player.isSneaking()) {
            long currentTime = world.getTotalWorldTime();
            long lastThrowTime = getLastThrowTime(stack);
            if (currentTime >= lastThrowTime + 100 || lastThrowTime == 0) {
                if (!world.isRemote) {
                    throwBlade(world, player, stack, hand == EnumHand.OFF_HAND);
                    setLastThrowTime(stack, currentTime);
                }
                player.swingArm(hand);
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
    private void throwBlade(World world, EntityPlayer player, ItemStack stack, boolean isOffhand) {
        EntityChainBlade blade = new EntityChainBlade(world, player, this.materialName, isOffhand);
        blade.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 2.5F, 1.0F);
        world.spawnEntity(blade);
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + 0.5F);
        world.playSound(null, player.posX, player.posY, player.posZ, com.x4yi.lethalweaponry.init.ModSounds.CHAIN_THROW, SoundCategory.PLAYERS, 1.0F, itemRand.nextFloat() * 0.2F + 0.9F);
    }
    private void performJumpHit(World world, EntityPlayer player) {
        ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(player);
        if (bestStats == null) return;
        if (!world.isRemote) {
            EntityChainBlade mainBlade = new EntityChainBlade(world, player, this.getMaterialName(), false);
            mainBlade.isJumpHitMain = true;
            mainBlade.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 2.5F, 1.0F);
            world.spawnEntity(mainBlade);
            net.minecraft.item.ItemStack offHand = player.getHeldItemOffhand();
            String offMat = this.getMaterialName();
            if (offHand.getItem() instanceof ChainBladeItem) {
                offMat = ((ChainBladeItem)offHand.getItem()).getMaterialName();
            }
            EntityChainBlade offBlade = new EntityChainBlade(world, player, offMat, true);
            offBlade.isJumpHitOffhand = true;
            offBlade.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 2.5F, 1.0F);
            world.spawnEntity(offBlade);
            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + 0.5F);
            world.playSound(null, player.posX, player.posY, player.posZ, com.x4yi.lethalweaponry.init.ModSounds.CHAIN_THROW, SoundCategory.PLAYERS, 1.0F, itemRand.nextFloat() * 0.2F + 0.9F);
        }
    }
    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot equipmentSlot) {
        return super.getItemAttributeModifiers(equipmentSlot);
    }

    @Override
    public void onLivingJump(net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(player);
            if (bestStats != null) {
                player.motionY = Math.sqrt(0.16 * (1.25 + bestStats.jumpHeightBonus));
            }
        }
    }

    @Override
    public void onPlayerTick(net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(player);
        java.util.UUID oldModId = java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33CB5CF");
        net.minecraft.entity.ai.attributes.IAttributeInstance speedAttr = player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.MOVEMENT_SPEED);
        if (speedAttr != null && speedAttr.getModifier(oldModId) != null) {
            speedAttr.removeModifier(oldModId);
        }
        if (bestStats != null && player.world.isRemote) {
            float strafe = player.moveStrafing;
            if (strafe != 0.0F) {
                float yaw = player.rotationYaw * ((float)Math.PI / 180F);
                float baseBoost = player.onGround ? 0.075F : 0.045F;
                float boost = baseBoost * bestStats.lateralSpeedBonus;
                player.motionX += strafe * net.minecraft.util.math.MathHelper.cos(yaw) * boost;
                player.motionZ += strafe * net.minecraft.util.math.MathHelper.sin(yaw) * boost;
                double speedSq = player.motionX * player.motionX + player.motionZ * player.motionZ;
                if (speedSq > 0.25) {
                    double factor = Math.sqrt(0.25 / speedSq);
                    player.motionX *= factor;
                    player.motionZ *= factor;
                }
            }
            if (player.motionY < 0 && !player.onGround && !player.isRiding()) {
                net.minecraft.util.math.AxisAlignedBB box = player.getEntityBoundingBox().offset(0, -0.4, 0).grow(1.0, 0.5, 1.0);
                java.util.List<net.minecraft.entity.EntityLivingBase> entities = player.world.getEntitiesWithinAABB(net.minecraft.entity.EntityLivingBase.class, box);
                for (net.minecraft.entity.EntityLivingBase e : entities) {
                    if (e != player && !e.isDead && e.height > 0) {
                        if (player.posY >= e.posY + e.height * 0.5) {
                            player.motionY = 0.65;
                            player.fallDistance = 0.0F;
                            player.onGround = true;
                            player.velocityChanged = true;
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onLivingAttack(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(player);
            if (bestStats != null && !player.onGround && !event.getSource().isProjectile()) {
                net.minecraft.entity.Entity attacker = event.getSource().getTrueSource();
                if (attacker instanceof EntityLivingBase) {
                    EntityLivingBase livingAttacker = (EntityLivingBase) attacker;
                    if (livingAttacker.posY + livingAttacker.height < player.posY - 0.3125) {
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    @Override
    public void onLivingFall(net.minecraftforge.event.entity.living.LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            boolean hasDualBlades = !player.getHeldItemMainhand().isEmpty() && player.getHeldItemMainhand().getItem() instanceof ChainBladeItem &&
                                    !player.getHeldItemOffhand().isEmpty() && player.getHeldItemOffhand().getItem() instanceof ChainBladeItem;
            if (hasDualBlades) {
                event.setCanceled(true);
            }
        }
    }

    @Override
    public boolean isDualWieldWeapon() {
        return true;
    }

    private long getLastThrowTime(ItemStack stack) {
        if (stack.hasTagCompound()) {
            return stack.getTagCompound().getLong("LastThrowTime");
        }
        return 0;
    }

    private void setLastThrowTime(ItemStack stack, long time) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        }
        stack.getTagCompound().setLong("LastThrowTime", time);
    }
}