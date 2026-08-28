package com.x4yi.lethalweaponry.network;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;
import com.x4yi.lethalweaponry.item.scythe.ScytheItem;
import com.x4yi.lethalweaponry.item.katana.KatanaItem;
import java.util.List;
public class PacketHitSlash implements IMessage {
    private boolean isOffhand;
    public PacketHitSlash() {}
    public PacketHitSlash(boolean isOffhand) {
        this.isOffhand = isOffhand;
    }
    @Override
    public void fromBytes(ByteBuf buf) {
        this.isOffhand = buf.readBoolean();
    }
    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.isOffhand);
    }
    public static class Handler implements IMessageHandler<PacketHitSlash, IMessage> {
        @Override
        public IMessage onMessage(PacketHitSlash message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                boolean canAttack = true;
                if (!message.isOffhand) {
                    canAttack = player.getCooledAttackStrength(0.5F) >= 0.9F;
                } else {
                    if (com.x4yi.lethalweaponry.compat.BetterCombatCompat.isLoaded()) {
                        ItemStack offhandStack = player.getHeldItemOffhand();
                        float attackSpeed = 0.0f;
                        if (!offhandStack.isEmpty()) {
                            if (offhandStack.getItem() instanceof ScytheItem) {
                                attackSpeed = ((ScytheItem) offhandStack.getItem()).getAttackSpeed();
                            } else if (offhandStack.getItem() instanceof KatanaItem) {
                                attackSpeed = ((KatanaItem) offhandStack.getItem()).getAttackSpeed();
                            }
                        }
                        float realSpeed = 4.0f + attackSpeed;
                        int maxTicks = (int) (20.0f / realSpeed);
                        long currentTime = player.world.getTotalWorldTime();
                        long lastOffhandAttack = player.getEntityData().getLong("HitscanLastOffhand");
                        if (currentTime < lastOffhandAttack || currentTime - lastOffhandAttack >= maxTicks * 0.9f) {
                            canAttack = true;
                            player.getEntityData().setLong("HitscanLastOffhand", currentTime);
                        } else {
                            canAttack = false;
                        }
                    } else {
                        canAttack = true;
                    }
                }
                if (canAttack) {
                    ItemStack stack = message.isOffhand ? player.getHeldItemOffhand() : player.getHeldItemMainhand();
                    if (!stack.isEmpty()) {
                        float damage = 0;
                        boolean isKatana = false;
                        boolean valid = false;
                        if (stack.getItem() instanceof ScytheItem) {
                            damage = ((ScytheItem) stack.getItem()).getAttackDamage();
                            valid = true;
                        } else if (stack.getItem() instanceof KatanaItem) {
                            damage = ((KatanaItem) stack.getItem()).getAttackDamage();
                            isKatana = true;
                            valid = true;
                        }
                        if (valid) {
                            List<EntityLivingBase> targets = com.x4yi.lethalweaponry.util.HitscanSlashHandler.executeSlash(player, 3.5, 2.5, 0.25, damage, 0.4f, -1);
                            for (EntityLivingBase target : targets) {
                                if (isKatana && com.x4yi.lethalweaponry.config.ServerConfig.katanaEnableBleeding) {
                                    int hemophiliaLevel = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(com.x4yi.lethalweaponry.init.ModEnchantments.HEMOPHILIA, stack);
                                    ((KatanaItem) stack.getItem()).applyBleeding(target, com.x4yi.lethalweaponry.config.ServerConfig.katanaBleedingDurationMultiplier, com.x4yi.lethalweaponry.config.ServerConfig.katanaBleedingDamageMultiplier, hemophiliaLevel, 1);
                                }
                                if (isKatana && com.x4yi.lethalweaponry.config.ServerConfig.katanaEnableBloodPact) {
                                    ((KatanaItem) stack.getItem()).applyBloodPactDamage(target, player);
                                }
                            }
                            AxisAlignedBB blockBreakAABB = player.getEntityBoundingBox().grow(2.5, 1.0, 2.5);
                            int minX = MathHelper.floor(blockBreakAABB.minX);
                            int maxX = MathHelper.floor(blockBreakAABB.maxX);
                            int minY = MathHelper.floor(blockBreakAABB.minY);
                            int maxY = MathHelper.floor(blockBreakAABB.maxY);
                            int minZ = MathHelper.floor(blockBreakAABB.minZ);
                            int maxZ = MathHelper.floor(blockBreakAABB.maxZ);
                            int blocksBroken = 0;
                            for (int x = minX; x <= maxX; x++) {
                                for (int y = minY; y <= maxY; y++) {
                                    for (int z = minZ; z <= maxZ; z++) {
                                        if (blocksBroken >= 15) break;
                                        BlockPos pos = new BlockPos(x, y, z);
                                        IBlockState state = player.world.getBlockState(pos);
                                        Block block = state.getBlock();
                                        if (!block.isAir(state, player.world, pos)) {
                                            Material mat = state.getMaterial();
                                            if (mat == Material.VINE || mat == Material.PLANTS || mat == Material.WEB || state.getBlockHardness(player.world, pos) == 0.0F) {
                                                if (player.interactionManager.tryHarvestBlock(pos)) {
                                                    blocksBroken++;
                                                }
                                            }
                                        }
                                    }
                                    if (blocksBroken >= 15) break;
                                }
                                if (blocksBroken >= 15) break;
                            }
                            player.world.playSound(null, player.posX, player.posY, player.posZ, net.minecraft.init.SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, net.minecraft.util.SoundCategory.PLAYERS, 1.0F, 1.2F);
                            player.spawnSweepParticles();
                            player.resetCooldown();
                            if (message.isOffhand && com.x4yi.lethalweaponry.compat.BetterCombatCompat.isLoaded()) {
                            }
                        }
                    }
                }
            });
            return null;
        }
    }
}