package com.x4yi.lethalweaponry.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.entity.player.EntityPlayer;
import com.x4yi.lethalweaponry.config.ChainBladeConfig;
import net.minecraft.util.DamageSource;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;

import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;

public class EntityChainBlade extends EntityThrowable implements IEntityAdditionalSpawnData {
    private static final DataParameter<Integer> HOOKED_ENTITY_ID = EntityDataManager.createKey(EntityChainBlade.class, DataSerializers.VARINT);

    private static final double HOMING_SEARCH_RADIUS = 8.0;
    private static final double GROUND_HOOK_RADIUS = 2.0;
    private static final double HOMING_ANGLE_TOLERANCE = 0.9;
    private static final double HOMING_CORRECTION_STRENGTH = 0.40;
    private static final float ANCHOR_HEIGHT_PERCENTAGE = 0.5f;
    private static final int HOOK_SUSPENSION_TICKS = 5;
    private static final int HOOK_TOTAL_TICKS = 10;
    private static final double LIFT_VELOCITY = 0.85;

    private String materialName = "iron";
    private boolean isOffhand = false;
    private boolean returning = false;
    private EntityLivingBase hookedTarget = null;
    private int hookTicks = 0;
    
    public float initialYaw = 0.0f;
    public float initialPitch = 0.0f;
    private int throwerId = -1;
    public boolean isJumpHitMain = false;
    public boolean isJumpHitOffhand = false;

    @Override
    public EntityLivingBase getThrower() {
        EntityLivingBase t = super.getThrower();
        if (t != null) return t;
        if (this.world.isRemote && this.throwerId != -1) {
            net.minecraft.entity.Entity e = this.world.getEntityByID(this.throwerId);
            if (e instanceof EntityLivingBase) {
                return (EntityLivingBase) e;
            }
        }
        return null;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(HOOKED_ENTITY_ID, 0);
    }

    public EntityChainBlade(World worldIn) {
        super(worldIn);
    }

    public EntityChainBlade(World worldIn, EntityLivingBase throwerIn, String materialName, boolean isOffhand) {
        super(worldIn, throwerIn);
        this.materialName = materialName;
        this.isOffhand = isOffhand;
        this.initialYaw = throwerIn.rotationYaw;
        this.initialPitch = throwerIn.rotationPitch;
    }

    public boolean isOffhand() {
        return this.isOffhand;
    }

    public boolean isReturning() {
        return this.returning;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        EntityLivingBase thrower = this.getThrower();
        if (thrower == null || thrower.isDead) {
            if (!this.world.isRemote) this.setDead();
            return;
        }

        // Homing and other logic
        if (!this.world.isRemote) {
            // (Lógica de caída y retención de servidor eliminada de aquí)
        }

        // Sincronizar el target del cliente usando el DataManager
        if (this.world.isRemote) {
            int hookedId = this.dataManager.get(HOOKED_ENTITY_ID);
            if (hookedId > 0 && this.hookedTarget == null) {
                net.minecraft.entity.Entity e = this.world.getEntityByID(hookedId);
                if (e instanceof EntityLivingBase) {
                    this.hookedTarget = (EntityLivingBase) e;
                }
            } else if (hookedId == 0 && this.hookedTarget != null) {
                this.hookedTarget = null;
            }
        }

        // Lógica de Gancho: Se ejecuta en ambos lados (Cliente y Servidor) para sincronización visual
        if (this.hookedTarget != null) {
            int maxTicks = (isJumpHitMain || isJumpHitOffhand) ? 20 : HOOK_TOTAL_TICKS;
            if (this.hookedTarget.isDead || this.hookTicks >= maxTicks) {
                if (this.isJumpHitMain && this.hookedTarget != null && !this.hookedTarget.isDead && !this.world.isRemote) {
                    ChainBladeConfig.ChainBladeSpecificConfig bestStats = null;
                    if (thrower instanceof EntityPlayer) bestStats = ChainBladeConfig.getBestDualWieldStats((EntityPlayer) thrower);
                    int stunTicks = bestStats != null ? bestStats.stunDurationTicks : 20;
                    if (com.x4yi.lethalweaponry.init.ModPotions.STUN != null) {
                        this.hookedTarget.addPotionEffect(new net.minecraft.potion.PotionEffect(com.x4yi.lethalweaponry.init.ModPotions.STUN, stunTicks, 0));
                    }
                }
                this.hookedTarget = null;
                if (!this.world.isRemote) {
                    this.dataManager.set(HOOKED_ENTITY_ID, 0);
                }
                this.returning = true;
                this.setNoGravity(false);
            } else {
                // Sincronización visual en Cliente y Servidor (estilo caña de pescar)
                // Centramos en el porcentaje de altura para compensar el tamaño del modelo en Blockbench
                this.setPosition(this.hookedTarget.posX, this.hookedTarget.posY + this.hookedTarget.height * ANCHOR_HEIGHT_PERCENTAGE, this.hookedTarget.posZ);
                this.motionX = 0;
                this.motionY = 0;
                this.motionZ = 0;

                // Las físicas y el daño sólo se aplican en el Servidor
                if (!this.world.isRemote && !(isJumpHitMain || isJumpHitOffhand)) {
                    if (this.hookTicks == HOOK_SUSPENSION_TICKS) {
                        // Fase 2: Latigazo (Vuela hacia el jugador)
                        ChainBladeConfig.ChainBladeMaterialEntry entry = ChainBladeConfig.getMaterial(materialName);
                        if (entry != null) {
                            net.minecraft.util.math.Vec3d throwerLook = thrower.getLookVec();
                            net.minecraft.util.math.Vec3d rightVec = throwerLook.crossProduct(new net.minecraft.util.math.Vec3d(0, 1, 0)).normalize();
                            net.minecraft.util.math.Vec3d pullDir = thrower.getPositionVector().subtract(this.hookedTarget.getPositionVector()).normalize();
                            
                            double sideForce = 1.0; // Reducido para que sea más directo
                            if (isOffhand) {
                                pullDir = pullDir.addVector(-rightVec.x * sideForce, 0, -rightVec.z * sideForce).normalize();
                            } else {
                                pullDir = pullDir.addVector(rightVec.x * sideForce, 0, rightVec.z * sideForce).normalize();
                            }
                            
                            float pullForce = entry.chainblade.pullForce;
                            this.hookedTarget.motionX = pullDir.x * pullForce * 1.8;
                            this.hookedTarget.motionY = 0.2; // Arco suave
                            this.hookedTarget.motionZ = pullDir.z * pullForce * 1.8;
                            this.hookedTarget.velocityChanged = true;
                            
                            // Sonido de latigazo
                            this.world.playSound(null, this.posX, this.posY, this.posZ, net.minecraft.init.SoundEvents.ENTITY_ENDERDRAGON_FLAP, net.minecraft.util.SoundCategory.PLAYERS, 1.0f, 2.0f);
                        }
                    } else if (this.hookTicks < HOOK_SUSPENSION_TICKS) {
                        // Suspensión en el aire mientras se levanta
                        this.hookedTarget.motionX *= 0.8;
                        this.hookedTarget.motionZ *= 0.8;
                        this.hookedTarget.velocityChanged = true;
                    }
                }
                this.hookTicks++;
                return;
            }
        }

            double maxDistanceSq = 36.0; // Fallback (6.0 reach)
            ChainBladeConfig.ChainBladeMaterialEntry reachEntry = ChainBladeConfig.getMaterial(materialName);
            if (reachEntry != null) {
                maxDistanceSq = reachEntry.chainblade.reach * reachEntry.chainblade.reach;
            }

            if (!this.returning && this.hookedTarget == null && (this.ticksExisted > 60 || this.getDistanceSq(thrower) >= maxDistanceSq)) {
                this.returning = true;
            }

            if (!this.returning && this.hookedTarget == null) {
                // Auto-aim (Homing) inteligente hacia el enemigo en la mira
                java.util.List<EntityLivingBase> targets = this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(HOMING_SEARCH_RADIUS));
                EntityLivingBase bestTarget = null;
                double bestScore = -Double.MAX_VALUE;
                
                net.minecraft.util.math.Vec3d currentMotion = new net.minecraft.util.math.Vec3d(this.motionX, this.motionY, this.motionZ).normalize();
                
                for (EntityLivingBase e : targets) {
                    if (e != thrower && e.isEntityAlive()) {
                        net.minecraft.util.math.Vec3d toEntity = e.getPositionVector().addVector(0, e.height / 2.0, 0).subtract(this.getPositionVector()).normalize();
                        double dot = currentMotion.dotProduct(toEntity);
                        
                        // Solo considerar entidades que están aproximadamente frente al proyectil
                        if (dot > HOMING_ANGLE_TOLERANCE) {
                            double dist = this.getDistance(e);
                            // Score: Prioriza estar más centrado en la mira (dot cercano a 1.0) y más cerca en distancia
                            double score = (dot * 100.0) - dist;
                            if (score > bestScore) {
                                bestScore = score;
                                bestTarget = e;
                            }
                        }
                    }
                }
                
                if (bestTarget != null) {
                    double targetX = bestTarget.posX;
                    double targetY = bestTarget.posY + bestTarget.height / 2.0;
                    net.minecraft.util.math.Vec3d currentDir = new net.minecraft.util.math.Vec3d(this.motionX, this.motionY, this.motionZ);
                    net.minecraft.util.math.Vec3d targetDir = bestTarget.getPositionVector().addVector(0, bestTarget.height / 2, 0).subtract(this.getPositionVector()).normalize();
                    
                    // Mezclar direcciones para suavidad
                    net.minecraft.util.math.Vec3d newDir = currentDir.normalize().scale(1.0 - HOMING_CORRECTION_STRENGTH).add(targetDir.scale(HOMING_CORRECTION_STRENGTH)).normalize().scale(currentDir.lengthVector());
                    
                    this.motionX = newDir.x;
                    this.motionY = newDir.y;
                    this.motionZ = newDir.z;
                }
            }

            if (this.returning) {
                this.noClip = true;
                
                double dx = thrower.posX - this.posX;
                double dy = (thrower.posY + thrower.height / 2.0) - this.posY;
                double dz = thrower.posZ - this.posZ;
                net.minecraft.util.math.Vec3d dir = new net.minecraft.util.math.Vec3d(dx, dy, dz);
                
                if (dir.lengthVector() < 2.0) {
                    if (thrower instanceof EntityPlayer) {
                        EntityPlayer player = (EntityPlayer) thrower;
                        net.minecraft.item.ItemStack stack = isOffhand ? player.getHeldItemOffhand() : player.getHeldItemMainhand();
                        if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) {
                            if (stack.hasTagCompound()) {
                                stack.getTagCompound().setLong("LastThrowTime", 0);
                            }
                        }
                    }
                    this.setDead();
                    return;
                }
                
                dir = dir.normalize().scale(1.5);
                this.motionX = dir.x;
                this.motionY = dir.y;
                this.motionZ = dir.z;
                
                if (!this.world.isRemote) {
                    java.util.List<net.minecraft.entity.Entity> list = this.world.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().grow(1.0));
                    for (net.minecraft.entity.Entity e : list) {
                        if (e instanceof EntityLivingBase && e != thrower) {
                            ChainBladeConfig.ChainBladeMaterialEntry entry = ChainBladeConfig.getMaterial(materialName);
                            if (entry != null) {
                                e.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), entry.data.baseDamage);
                                damageItem(thrower);
                                if (thrower instanceof EntityPlayer) {
                                    applyBleedingChainBlade((EntityLivingBase) e, (EntityPlayer) thrower);
                                }
                            }
                        }
                    }
                }
            }
        // Eliminada la llave extra que cerraba el onUpdate prematuramente
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (!this.world.isRemote && !this.returning && this.hookedTarget == null) {
            if (result.entityHit != null && result.entityHit instanceof EntityLivingBase && result.entityHit != this.getThrower()) {
                EntityLivingBase target = (EntityLivingBase) result.entityHit;
                EntityLivingBase thrower = this.getThrower();

                if (thrower != null) {
                    ChainBladeConfig.ChainBladeMaterialEntry entry = ChainBladeConfig.getMaterial(materialName);
                    if (entry != null) {
                        // Asignar gancho y sincronizar con DataManager
                        this.hookedTarget = target;
                        this.dataManager.set(HOOKED_ENTITY_ID, target.getEntityId());
                        this.hookTicks = 0;
                        this.setNoGravity(true);
                        
                        if (isJumpHitMain || isJumpHitOffhand) {
                            if (isJumpHitMain && thrower instanceof EntityPlayer) {
                                EntityPlayer playerThrower = (EntityPlayer) thrower;
                                ChainBladeConfig.ChainBladeSpecificConfig bestStats = ChainBladeConfig.getBestDualWieldStats(playerThrower);
                                if (bestStats != null) {
                                    // Player jumps
                                    playerThrower.motionY = Math.sqrt(0.16 * (1.25 + bestStats.jumpHeightBonus));
                                    playerThrower.velocityChanged = true;
                                    
                                    // Damage x2
                                    if (!this.world.isRemote) {
                                        float damage = entry.data.baseDamage * bestStats.damageMultiplier;
                                        target.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), damage);
                                    }
                                }
                            }
                            
                            // Pull the target towards the player but downwards (-5)
                            net.minecraft.util.math.Vec3d throwerPos = thrower.getPositionVector();
                            net.minecraft.util.math.Vec3d pullDir = throwerPos.subtract(target.getPositionVector()).normalize();
                            
                            target.motionX = pullDir.x * 2.0;
                            target.motionY = -1.5; // Brutalmente jalado hacia abajo
                            target.motionZ = pullDir.z * 2.0;
                            target.velocityChanged = true;
                            
                            if (!this.world.isRemote) {
                                damageItem(thrower);
                                if (this.world instanceof net.minecraft.world.WorldServer) {
                                    ((net.minecraft.world.WorldServer) this.world).spawnParticle(net.minecraft.util.EnumParticleTypes.CRIT, target.posX, target.posY + target.height - 0.3, target.posZ, 30, 0.5, 0.5, 0.5, 0.2);
                                }
                                if (thrower instanceof EntityPlayer) {
                                    applyBleedingChainBlade(target, (EntityPlayer) thrower);
                                }
                            }
                        } else {
                            // Fase 1: Agarra y Levanta inmediatamente (Anula el knockback del arma)
                            target.motionY = LIFT_VELOCITY;
                            target.motionX *= 0.2;
                            target.motionZ *= 0.2;
                            target.velocityChanged = true;
                            
                            // Físicas, Daño y Partículas SOLO en el Servidor
                            if (!this.world.isRemote) {
                                float damage = entry.data.baseDamage;
                                target.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), damage);
                                damageItem(thrower);
                                
                                if (this.world instanceof net.minecraft.world.WorldServer) {
                                    ((net.minecraft.world.WorldServer) this.world).spawnParticle(net.minecraft.util.EnumParticleTypes.CRIT, target.posX, target.posY + target.height - 0.3, target.posZ, 15, 0.3, 0.3, 0.3, 0.1);
                                }

                                if (thrower instanceof EntityPlayer) {
                                    applyBleedingChainBlade(target, (EntityPlayer) thrower);
                                }
                            }
                        }
                    }
                }
            } else if (result.typeOfHit == RayTraceResult.Type.BLOCK) {
                // Si toca el suelo, buscar un enemigo cercano
                java.util.List<EntityLivingBase> nearby = this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(GROUND_HOOK_RADIUS));
                EntityLivingBase closest = null;
                double closestDistSq = GROUND_HOOK_RADIUS * GROUND_HOOK_RADIUS;
                for (EntityLivingBase e : nearby) {
                    if (e != this.getThrower() && e.isEntityAlive()) {
                        double d = this.getDistanceSq(e);
                        if (d < closestDistSq) {
                            closestDistSq = d;
                            closest = e;
                        }
                    }
                }
                
                if (closest != null) {
                    EntityLivingBase thrower = this.getThrower();
                    if (thrower != null) {
                        ChainBladeConfig.ChainBladeMaterialEntry entry = ChainBladeConfig.getMaterial(materialName);
                        if (entry != null) {
                            this.hookedTarget = closest;
                            this.dataManager.set(HOOKED_ENTITY_ID, closest.getEntityId());
                            this.hookTicks = 0;
                            this.setNoGravity(true);
                            
                            closest.motionY = LIFT_VELOCITY;
                            closest.motionX *= 0.2;
                            closest.motionZ *= 0.2;
                            closest.velocityChanged = true;
                            
                            float damage = entry.data.baseDamage;
                            closest.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), damage);
                            damageItem(thrower);
                            
                            if (this.world instanceof net.minecraft.world.WorldServer) {
                                ((net.minecraft.world.WorldServer) this.world).spawnParticle(net.minecraft.util.EnumParticleTypes.CRIT, closest.posX, closest.posY + closest.height - 0.3, closest.posZ, 15, 0.3, 0.3, 0.3, 0.1);
                            }
                            if (thrower instanceof EntityPlayer) {
                                applyBleedingChainBlade(closest, (EntityPlayer) thrower);
                            }
                        }
                    }
                } else {
                    this.returning = true;
                }
            } else {
                this.returning = true;
            }
        }
    }

    private void damageItem(EntityLivingBase thrower) {
        if (thrower instanceof EntityPlayer && !this.world.isRemote) {
            EntityPlayer player = (EntityPlayer) thrower;
            net.minecraft.item.ItemStack stack = isOffhand ? player.getHeldItemOffhand() : player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.chainblade.ChainBladeItem) {
                stack.damageItem(1, player);
            }
        }
    }

    private void applyBleedingChainBlade(EntityLivingBase target, EntityPlayer player) {
        if (com.x4yi.lethalweaponry.capability.IBleedingCapability.CAPABILITY != null) {
            com.x4yi.lethalweaponry.capability.IBleedingCapability cap = target.getCapability(com.x4yi.lethalweaponry.capability.IBleedingCapability.CAPABILITY, null);
            if (cap != null) {
                // Tracking hits could be done via NBT on the player or target. For simplicity, 50% chance to bleed or just apply 1 level of short bleeding.
                // Or use NBT on the target "ChainBladeHits".
                int hits = target.getEntityData().getInteger("ChainBladeHits");
                hits++;
                if (hits >= 2) {
                    hits = 0;
                    com.x4yi.lethalweaponry.config.BleedingConfig bc = new com.x4yi.lethalweaponry.config.BleedingConfig(3, 4, 1.0f, 20, 100);
                    cap.getBleedingEffect().apply(target, bc);
                    com.x4yi.lethalweaponry.event.handler.StatusEffectHandler.activeBleedingEntities.add(target);
                }
                target.getEntityData().setInteger("ChainBladeHits", hits);
            }
        }
    }

    @Override
    protected float getGravityVelocity() {
        return this.returning ? 0.0F : 0.03F;
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeBoolean(this.isOffhand);
        ByteBufUtils.writeUTF8String(buffer, this.materialName);
        buffer.writeFloat(this.initialYaw);
        buffer.writeFloat(this.initialPitch);
        buffer.writeInt(super.getThrower() == null ? -1 : super.getThrower().getEntityId());
        buffer.writeBoolean(this.isJumpHitMain);
        buffer.writeBoolean(this.isJumpHitOffhand);
    }

    @Override
    public void readSpawnData(ByteBuf additionalData) {
        this.isOffhand = additionalData.readBoolean();
        this.materialName = ByteBufUtils.readUTF8String(additionalData);
        this.initialYaw = additionalData.readFloat();
        this.initialPitch = additionalData.readFloat();
        this.throwerId = additionalData.readInt();
        this.isJumpHitMain = additionalData.readBoolean();
        this.isJumpHitOffhand = additionalData.readBoolean();
    }
}
