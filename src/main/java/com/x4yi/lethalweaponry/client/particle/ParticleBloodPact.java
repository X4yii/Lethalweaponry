package com.x4yi.lethalweaponry.client.particle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.LinkedList;
public class ParticleBloodPact extends Particle {
    public static double interpPosX;
    public static double interpPosY;
    public static double interpPosZ;
    private final Entity targetPlayer;
    private Entity targetEnemy;
    private final float baseRadius;
    private float currentAngle;
    private float currentHeight;
    private final float orbitSpeed;
    private final float heightSpeed;
    private int madness;
    private int burstTimer;
    private boolean pingPongActive;
    private boolean isExplosion = false;
    public void setBurstTimer(int timer) { this.burstTimer = timer; }
    public void setTargetEnemy(Entity enemy) { this.targetEnemy = enemy; }
    public Entity getTargetPlayer() { return this.targetPlayer; }
    public final LinkedList<Vec3d> trailPositions = new LinkedList<>();
    public static final int MAX_TRAIL_LENGTH = 15;
    public ParticleBloodPact(World worldIn, Entity targetPlayer, Entity targetEnemy, float baseRadius, int madness, int burstTimer, boolean pingPongActive) {
        this(worldIn, targetPlayer, targetEnemy, baseRadius, madness, burstTimer, pingPongActive, false);
    }
    public ParticleBloodPact(World worldIn, Entity targetPlayer, Entity targetEnemy, float baseRadius, int madness, int burstTimer, boolean pingPongActive, boolean isExplosion) {
        super(worldIn, targetPlayer.posX, targetPlayer.posY + targetPlayer.height / 2.0D, targetPlayer.posZ);
        this.targetPlayer = targetPlayer;
        this.targetEnemy = targetEnemy;
        this.baseRadius = baseRadius;
        this.madness = madness;
        this.burstTimer = burstTimer;
        this.pingPongActive = pingPongActive;
        this.particleMaxAge = isExplosion ? 60 + rand.nextInt(20) : 999999;
        this.particleScale = 0.5f + rand.nextFloat() * 0.5f;
        this.currentAngle = rand.nextFloat() * (float) Math.PI * 2.0f;
        this.currentHeight = rand.nextFloat() * (float) Math.PI * 2.0f; // Use as phase offset for sine wave
        float madnessMult = 1.0f + (madness / 100.0f) * 2.0f;
        this.orbitSpeed = (0.05f + rand.nextFloat() * 0.1f) * madnessMult;
        this.heightSpeed = (0.05f + rand.nextFloat() * 0.1f) * (rand.nextBoolean() ? 1 : -1) * madnessMult;
        this.particleRed = 1.0f;
        this.particleGreen = 0.0f;
        this.particleBlue = 0.0f;
        this.particleAlpha = 0.9f;
        this.isExplosion = isExplosion;
        if (isExplosion) {
            this.particleGravity = 1.0f;
        }
    }
    public void setExplosionVelocity(double vx, double vy, double vz) {
        this.motionX = vx;
        this.motionY = vy;
        this.motionZ = vz;
    }
    public float getRed() { return this.particleRed; }
    public float getGreen() { return this.particleGreen; }
    public float getBlue() { return this.particleBlue; }
    public float getAlpha() { return this.particleAlpha; }
    public float getScale() { return this.particleScale; }
    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        trailPositions.addFirst(new Vec3d(this.posX, this.posY, this.posZ));
        if (trailPositions.size() > MAX_TRAIL_LENGTH) {
            trailPositions.removeLast();
        }
        if (this.particleAge++ >= this.particleMaxAge || this.targetPlayer.isDead) {
            this.setExpired();
            return;
        }
        if (pingPongActive) {
            this.particleRed = 1.0f;
            this.particleGreen = 0.5f;
            this.particleBlue = 0.0f;
        } else {
            this.particleRed = 1.0f;
            this.particleGreen = 0.0f;
            this.particleBlue = 0.0f;
        }
        if (this.isExplosion) {
            this.motionY -= 0.04D * (double)this.particleGravity;
            this.motionX *= 0.98D;
            this.motionY *= 0.98D;
            this.motionZ *= 0.98D;
        } else {
            double targetX, targetY, targetZ;
            if (burstTimer > 0) {
                if (targetEnemy != null && !targetEnemy.isDead) {
                    targetX = targetEnemy.posX;
                    targetY = targetEnemy.posY + targetEnemy.height / 2.0;
                    targetZ = targetEnemy.posZ;
                } else {
                    targetX = targetPlayer.posX;
                    targetY = targetPlayer.posY + targetPlayer.height / 2.0;
                    targetZ = targetPlayer.posZ;
                }
                this.motionX = (targetX - this.posX) * 0.3;
                this.motionY = (targetY - this.posY) * 0.3;
                this.motionZ = (targetZ - this.posZ) * 0.3;
                this.particleScale = 1.5f;
            } else {
                this.currentAngle += this.orbitSpeed;
                // currentHeight is now used as the phase for a sine wave to oscillate smoothly
                float oscillation = (float) Math.sin((this.particleAge * 0.05f) + this.currentHeight) * 2.0f; 
                float radius = baseRadius * (1.5f - Math.abs(oscillation) / 5.0f);
                targetX = targetPlayer.posX + Math.cos(currentAngle) * radius;
                targetZ = targetPlayer.posZ + Math.sin(currentAngle) * radius;
                targetY = targetPlayer.posY + (targetPlayer.height / 2.0) + oscillation;
                this.motionX = (targetX - this.posX) * 0.4;
                this.motionY = (targetY - this.posY) * 0.4;
                this.motionZ = (targetZ - this.posZ) * 0.4;
            }
        }
        this.move(this.motionX, this.motionY, this.motionZ);
    }
    @Override
    public int getFXLayer() {
        return 3;
    }
    @Override
    public void renderParticle(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
    }
}