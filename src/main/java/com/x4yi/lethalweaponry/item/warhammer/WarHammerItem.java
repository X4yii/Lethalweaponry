package com.x4yi.lethalweaponry.item.warhammer;
import com.x4yi.lethalweaponry.config.HammerMaterialData;
import com.x4yi.lethalweaponry.config.ServerConfig;
import com.x4yi.lethalweaponry.config.WarHammerConfig;
import com.x4yi.lethalweaponry.init.ModCreativeTabs;
import com.x4yi.lethalweaponry.item.base.ItemHammer;
import com.x4yi.lethalweaponry.network.ModNetworkHandler;
import com.x4yi.lethalweaponry.network.PacketAOEParticleSpawn;
import com.x4yi.lethalweaponry.network.PacketSkybreaker;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumActionResult;
import net.minecraft.world.World;
import net.minecraft.util.SoundCategory;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import java.util.List;
public class WarHammerItem extends ItemHammer {
    public WarHammerItem(String materialName, HammerMaterialData data) {
        super(materialName, data);
        setCreativeTab(ModCreativeTabs.HAMMERS_UNBOUND);
    }
    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        return true;
    }
    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack itemstack = playerIn.getHeldItem(handIn);
        if (playerIn.isSneaking() && playerIn.rotationPitch > 45.0f) {
            NBTTagCompound nbt = itemstack.getTagCompound();
            if (nbt == null) {
                nbt = new NBTTagCompound();
                itemstack.setTagCompound(nbt);
            }
            long currentTime = worldIn.getTotalWorldTime();
            long cooldownEnd = nbt.getLong("SkybreakerCooldown");
            if (currentTime >= cooldownEnd) {
                if (worldIn.isRemote) {
                    prepareSkybreakerLeap(playerIn);
                    ModNetworkHandler.INSTANCE.sendToServer(new PacketSkybreaker());
                }
                return new ActionResult<>(EnumActionResult.SUCCESS, itemstack);
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, itemstack);
    }
    public void performSkybreaker(EntityPlayer playerIn, ItemStack itemstack) {
        if (playerIn.world.isRemote) return;
        NBTTagCompound nbt = itemstack.getTagCompound();
        if (nbt == null) {
            nbt = new NBTTagCompound();
            itemstack.setTagCompound(nbt);
        }
        long currentTime = playerIn.world.getTotalWorldTime();
        long cooldownEnd = nbt.getLong("SkybreakerCooldown");
        if (currentTime >= cooldownEnd) {
            prepareSkybreakerLeap(playerIn);
            playerIn.velocityChanged = true;
            WarHammerConfig.WarHammerMaterialEntry entry = WarHammerConfig.getMaterial(materialName);
            long maxCooldown = (entry != null) ? entry.abilities.skybreakerCooldown : 600;
            nbt.setLong("SkybreakerCooldown", currentTime + maxCooldown);
        }
    }
    private void prepareSkybreakerLeap(EntityPlayer playerIn) {
        if (playerIn.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
            com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = playerIn.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
            if (cap != null) {
                cap.setSkybreakerJumpBuff(true);
                cap.setSkybreakerImmunity(true);
            }
        }
        Vec3d look = playerIn.getLookVec();
        playerIn.motionX = look.x * 1.5;
        playerIn.motionY = 2.0;
        playerIn.motionZ = look.z * 1.5;
        playerIn.isAirBorne = true;
        playerIn.fallDistance = 0;
        playerIn.world.playSound(null, playerIn.posX, playerIn.posY, playerIn.posZ, SoundEvents.ENTITY_ENDERDRAGON_FLAP, SoundCategory.PLAYERS, 1.0F, 0.8F);
    }
    @Override
    public void onCriticalHit(EntityLivingBase target, EntityLivingBase attacker, ItemStack stack) {
        if (!(attacker instanceof EntityPlayer)) return;
        if (attacker.world.isRemote) return;
        EntityPlayer player = (EntityPlayer) attacker;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null) {
            nbt = new NBTTagCompound();
            stack.setTagCompound(nbt);
        }
        long currentTime = player.world.getTotalWorldTime();
        long cooldownEnd = nbt.getLong("SkillCooldown");
        if (currentTime < cooldownEnd) return;
        WarHammerConfig.WarHammerMaterialEntry entry = WarHammerConfig.getMaterial(materialName);
        if (entry == null) return;
        if (entry.data.skillCooldown > 0) {
            nbt.setLong("SkillCooldown", currentTime + entry.data.skillCooldown);
        }
        float fallDistance = Math.max(0, player.fallDistance);
        float extraDamage = fallDistance * 1.0f;
        float extraRadius = fallDistance * 0.5f;
        int extraStun = (int) (fallDistance * 10);
        if (fallDistance > 1.5f) {
            player.fallDistance = 0;
            player.getEntityData().setBoolean("SkybreakerImmunity", true);
        }
        applyMinorSeverance(target);
        if (ServerConfig.warhammerEnableStun) {
            int stunDuration = (int) (entry.abilities.stunDuration * ServerConfig.warhammerStunDurationMultiplier) + extraStun;
            applyStunToTarget(target, stunDuration, entry.abilities.stunAmplifier);
        }
        if (ServerConfig.warhammerEnableAOE) {
            float aoeRadius = entry.abilities.aoeRadius + extraRadius;
            float aoeDamage = entry.abilities.aoeDamage + extraDamage;
            int scaledAoeStun = (int) (entry.abilities.aoeStunDuration * ServerConfig.warhammerStunDurationMultiplier) + extraStun;
            applyAOEDamage(player, target, aoeRadius, aoeDamage, scaledAoeStun, entry.abilities.aoeStunAmplifier);
        }
        spawnAOEParticles(player, target, entry.abilities.aoeRadius + extraRadius);
    }
    private void applyStunToTarget(EntityLivingBase target, int duration, int amplifier) {
        if (target == null || target.isDead) return;
        if (target instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) target;
            if (player.capabilities.isCreativeMode) return;
            duration = duration / 2;
        }
        if (com.x4yi.lethalweaponry.init.ModPotions.STUN != null) {
            target.addPotionEffect(new PotionEffect(com.x4yi.lethalweaponry.init.ModPotions.STUN, duration, amplifier));
        }
    }
    private void applyAOEDamage(EntityPlayer attacker, EntityLivingBase primaryTarget,
                                float radius, float aoeDamage, int aoeStunDuration, int aoeStunAmplifier) {
        if (attacker == null || attacker.world == null || attacker.world.isRemote) return;
        Vec3d center = new Vec3d(primaryTarget.posX, primaryTarget.posY, primaryTarget.posZ);
        if (attacker.world instanceof net.minecraft.world.WorldServer) {
            net.minecraft.util.math.AxisAlignedBB aabb = new net.minecraft.util.math.AxisAlignedBB(
                    center.x - radius, center.y - radius, center.z - radius,
                    center.x + radius, center.y + radius, center.z + radius
            );
            com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendToAllTracking(new com.x4yi.lethalweaponry.network.PacketDebugAABB(aabb, 0xFFFFAA00, 20), attacker);
            if (attacker instanceof EntityPlayerMP) {
                com.x4yi.lethalweaponry.network.ModNetworkHandler.INSTANCE.sendTo(new com.x4yi.lethalweaponry.network.PacketDebugAABB(aabb, 0xFFFFAA00, 20), (EntityPlayerMP)attacker);
            }
        }
        List<EntityLivingBase> entities = getEntitiesInRadius(attacker.world, center, radius, primaryTarget, attacker);
        for (EntityLivingBase entity : entities) {
            if (entity == primaryTarget) continue;
            entity.hurtResistantTime = 0;
            entity.attackEntityFrom(DamageSource.causePlayerDamage(attacker), aoeDamage);
            if (aoeStunDuration > 0 && ServerConfig.warhammerEnableStun) {
                if (com.x4yi.lethalweaponry.init.ModPotions.STUN != null) {
                    entity.addPotionEffect(new PotionEffect(com.x4yi.lethalweaponry.init.ModPotions.STUN, aoeStunDuration, aoeStunAmplifier));
                }
            }
            applyMinorSeverance(entity);
        }
    }
    private void spawnAOEParticles(EntityPlayer player, EntityLivingBase target, float radius) {
        if (player.world == null || player.world.isRemote) return;
        player.world.playSound(null, target.posX, target.posY, target.posZ,
                net.minecraft.init.SoundEvents.ENTITY_GENERIC_EXPLODE, net.minecraft.util.SoundCategory.PLAYERS,
                1.0F, 1.5F + player.world.rand.nextFloat() * 0.2F);
        net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(target.posX, target.posY - 0.2, target.posZ);
        net.minecraft.block.state.IBlockState state = player.world.getBlockState(pos);
        if (state.getBlock() != net.minecraft.init.Blocks.AIR) {
            net.minecraft.util.SoundEvent breakSound = state.getBlock().getSoundType(state, player.world, pos, null).getBreakSound();
            player.world.playSound(null, target.posX, target.posY, target.posZ,
                    breakSound, net.minecraft.util.SoundCategory.BLOCKS,
                    2.0F, 0.8F + player.world.rand.nextFloat() * 0.2F);
        }
        int particleCount = (int) (radius * radius * (player == target ? 15.0f : 30.0f));
        particleCount = Math.max(48, particleCount);
        particleCount = Math.min(particleCount, 200);
        PacketAOEParticleSpawn packet = new PacketAOEParticleSpawn(
                target.posX, target.posY, target.posZ,
                radius, particleCount
        );
        double range = ServerConfig.serverAoeParticleSyncDistance;
        for (EntityPlayerMP nearby : player.world.getEntitiesWithinAABB(EntityPlayerMP.class,
                new net.minecraft.util.math.AxisAlignedBB(
                        target.posX - range, target.posY - range, target.posZ - range,
                        target.posX + range, target.posY + range, target.posZ + range
                ))) {
            ModNetworkHandler.INSTANCE.sendTo(packet, nearby);
        }
    }
    public void performGroundSlam(EntityPlayer player, float fallDistance) {
        if (player.world.isRemote) return;
        WarHammerConfig.WarHammerMaterialEntry entry = WarHammerConfig.getMaterial(materialName);
        if (entry == null) return;
        float baseRadius = entry.abilities.aoeRadius;
        float baseDamage = entry.abilities.aoeDamage;
        int baseStun = entry.abilities.aoeStunDuration;
        float slamRadius = baseRadius * 0.5f;
        float slamDamage = baseDamage * 0.5f;
        int slamStun = (int)(baseStun * 0.5f);
        slamRadius += (fallDistance * 0.5f) * 0.5f;
        slamDamage += (fallDistance * 1.0f) * 0.5f;
        slamStun += (int)((fallDistance * 10) * 0.5f);
        if (ServerConfig.warhammerEnableAOE) {
            applyAOEDamage(player, player, slamRadius, slamDamage, slamStun, entry.abilities.aoeStunAmplifier);
        }
        spawnAOEParticles(player, player, slamRadius);
    }
    private void applyMinorSeverance(EntityLivingBase entity) {
        if (com.x4yi.lethalweaponry.init.ModPotions.MINOR_SEVERED != null) {
            if (com.x4yi.lethalweaponry.init.ModPotions.SEVERED == null || !entity.isPotionActive(com.x4yi.lethalweaponry.init.ModPotions.SEVERED)) {
                entity.addPotionEffect(new PotionEffect(com.x4yi.lethalweaponry.init.ModPotions.MINOR_SEVERED, 30, 0));
            }
        }
    }
    @Override
    public String getHammerType() {
        return "warhammer";
    }

    @Override
    public void onLivingAttack(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer && event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();
            EntityPlayer target = (EntityPlayer) event.getEntityLiving();
            ItemStack heldItem = attacker.getHeldItemMainhand();
            if (!heldItem.isEmpty() && heldItem.getItem() == this) {
                if (target.isActiveItemStackBlocking() && !target.getActiveItemStack().isEmpty() && target.getActiveItemStack().getItem() instanceof net.minecraft.item.ItemShield) {
                    float efficiency = 0.25f + (float)net.minecraft.enchantment.EnchantmentHelper.getEfficiencyModifier(attacker) * 0.05f;
                    if (attacker.isSprinting()) {
                        efficiency += 0.75f;
                    }
                    if (attacker.getRNG().nextFloat() < efficiency) {
                        target.getCooldownTracker().setCooldown(target.getActiveItemStack().getItem(), 100);
                        attacker.world.setEntityState(target, (byte)30);
                    }
                }
            }
        }
    }

    @Override
    public void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() == this) {
                float expectedSweep = 1.0F + net.minecraft.enchantment.EnchantmentHelper.getSweepingDamageRatio(player) * (float)player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                if (Math.abs(event.getAmount() - expectedSweep) < 0.1F) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @Override
    public void onCriticalHit(net.minecraftforge.event.entity.player.CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        net.minecraft.entity.Entity target = event.getTarget();
        if (player == null || target == null || !(target instanceof net.minecraft.entity.EntityLivingBase)) return;
        ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty() || stack.getItem() != this) return;
        
        boolean isFalling = player.fallDistance > 0.0F && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(net.minecraft.init.MobEffects.BLINDNESS) && !player.isRiding();
        if (isFalling) {
            event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW);
            if (event.getDamageModifier() <= 1.0f) event.setDamageModifier(1.5f);
        } else {
            event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.DENY);
        }
        boolean isCrit = (event.isVanillaCritical() && event.getResult() != net.minecraftforge.fml.common.eventhandler.Event.Result.DENY) || event.getResult() == net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW;
        if (isCrit) {
            this.onCriticalHit((net.minecraft.entity.EntityLivingBase) target, player, stack);
        }
    }

    @Override
    public void onLivingKnockBack(net.minecraftforge.event.entity.living.LivingKnockBackEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            if (player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerImmunity()) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @Override
    public void onLivingJump(net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            if (player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerJumpBuff()) {
                    net.minecraft.util.math.Vec3d look = player.getLookVec();
                    player.motionX = look.x * 1.5;
                    player.motionY = 2.0;
                    player.motionZ = look.z * 1.5;
                    player.isAirBorne = true;
                    cap.setSkybreakerJumpBuff(false);
                }
            }
        }
    }

    @Override
    public void onPlayerTick(net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent event) {
        if (event.phase == net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END) {
            if (event.player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = event.player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerJumpBuff()) {
                    int ticks = cap.getSkybreakerJumpTicks();
                    if (ticks > 10) {
                        cap.setSkybreakerJumpBuff(false);
                        cap.setSkybreakerJumpTicks(0);
                    } else {
                        cap.setSkybreakerJumpTicks(ticks + 1);
                    }
                }
            }
        }
    }

    @Override
    public void onLivingFall(net.minecraftforge.event.entity.living.LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            boolean hasImmunity = false;
            com.x4yi.lethalweaponry.capability.ICombatStateCapability cap = null;
            if (player.hasCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null)) {
                cap = player.getCapability(com.x4yi.lethalweaponry.capability.ICombatStateCapability.CAPABILITY, null);
                if (cap != null && cap.hasSkybreakerImmunity()) {
                    hasImmunity = true;
                }
            }
            boolean isGroundSlam = player.isSneaking();
            
            float f = 0.0F;
            if (player.isPotionActive(net.minecraft.init.MobEffects.JUMP_BOOST)) {
                f = (float)(player.getActivePotionEffect(net.minecraft.init.MobEffects.JUMP_BOOST).getAmplifier() + 1);
            }
            int expectedDamage = net.minecraft.util.math.MathHelper.ceil((event.getDistance() - 3.0F - f) * event.getDamageMultiplier());
            boolean wouldTakeDamage = expectedDamage > 0;
            boolean canSlam = isGroundSlam && wouldTakeDamage;
            if (hasImmunity || canSlam) {
                if (wouldTakeDamage) {
                    event.setCanceled(true);
                }
                if (hasImmunity && cap != null) {
                    cap.setSkybreakerImmunity(false);
                }
                if (canSlam) {
                    this.performGroundSlam(player, event.getDistance());
                }
            }
        }
    }
}