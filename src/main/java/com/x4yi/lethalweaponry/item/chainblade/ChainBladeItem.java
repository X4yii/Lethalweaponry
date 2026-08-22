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
                if (stack.hasTagCompound()) {
                    long lastThrowTime = stack.getTagCompound().getLong("LastThrowTime");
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
                long lastThrowTime = stack.hasTagCompound() ? stack.getTagCompound().getLong("LastThrowTime") : 0;
                if (currentTime >= lastThrowTime + 100 || lastThrowTime == 0) {
                    throwBlade(player.world, player, stack, false);
                    if (!stack.hasTagCompound()) {
                        stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
                    }
                    stack.getTagCompound().setLong("LastThrowTime", currentTime);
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
                long lastThrowMain = mainStack.hasTagCompound() ? mainStack.getTagCompound().getLong("LastThrowTime") : 0;
                long lastThrowOff = offStack.hasTagCompound() ? offStack.getTagCompound().getLong("LastThrowTime") : 0;
                if ((currentTime >= lastThrowMain + 100 || lastThrowMain == 0) && (currentTime >= lastThrowOff + 100 || lastThrowOff == 0)) {
                    performJumpHit(world, player);
                    if (!mainStack.hasTagCompound()) mainStack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
                    if (!offStack.hasTagCompound()) offStack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
                    mainStack.getTagCompound().setLong("LastThrowTime", currentTime);
                    offStack.getTagCompound().setLong("LastThrowTime", currentTime);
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
            long lastThrowTime = stack.hasTagCompound() ? stack.getTagCompound().getLong("LastThrowTime") : 0;
            if (currentTime >= lastThrowTime + 100 || lastThrowTime == 0) {
                if (!world.isRemote) {
                    throwBlade(world, player, stack, hand == EnumHand.OFF_HAND);
                    if (!stack.hasTagCompound()) {
                        stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
                    }
                    stack.getTagCompound().setLong("LastThrowTime", currentTime);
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
}