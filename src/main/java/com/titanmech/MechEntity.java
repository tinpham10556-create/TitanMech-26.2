package com.titanmech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class MechEntity extends Mob {
    public static final int GATLING = 0, PLASMA = 1, SPEAR = 2, SHIELD = 3, OVERDRIVE = 4, SLAM = 5, JET = 6, DASH = 7;
    public static final int F_FIRE = 1, F_SHIELD = 2, F_JET = 4, F_OVER = 8, F_SPEAR = 16, F_PLASMA = 32, F_LAND = 64, F_DASH = 128;
    public static final int A_POWER = 0, A_FIRE = 1, A_JET = 2, A_SHIELD = 3, A_DASH = 4,
            A_SPIN = 5, A_KICK = 6, A_SPEAR = 7, A_LAND = 8, ANIMS = 9;
    public final float[] anim = new float[ANIMS];
    public final float[] animOld = new float[ANIMS];
    private float spinSpeed;
    private int lastFlags;
    private static final EntityDataAccessor<Integer> FLAGS =
            SynchedEntityData.defineId(MechEntity.class, EntityDataSerializers.INT);

    private final int[] cooldown = new int[8];
    private int fireTime, shieldTime, jetTime, overTime, spearTime;
    private int dashTime, plasmaTime, landTime, waveTime;
    private boolean dropping;

    void startDrop() { dropping = true; }

    public MechEntity(EntityType<? extends MechEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ARMOR, 12)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.CAMERA_DISTANCE, 9);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FLAGS, 0);
    }

    public int mechFlags() { return entityData.get(FLAGS); }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isVehicle()) return InteractionResult.PASS;
        if (level() instanceof ServerLevel level) {
            if (player.isSecondaryUseActive()) { spawnAtLocation(level, TitanMech.CORE); discard(); }
            else { player.startRiding(this); }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input);
        setRot(rider.getYRot(), rider.getXRot() * 0.3f);
        yRotO = yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 selfInput) {
        return new Vec3(rider.xxa * 0.6f, 0, rider.zza > 0 ? rider.zza : rider.zza * 0.5f);
    }

    @Override
    protected float getRiddenSpeed(Player rider) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED) * ((mechFlags() & F_OVER) != 0 ? 1.6f : 1f);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker != null && hasPassenger(attacker)) return false;
        if (source.is(DamageTypes.IN_WALL)) return false;
        if (shieldTime > 0) amount *= 0.2f;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        spawnAtLocation(level, TitanMech.CORE);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 1.2f, 0.6f);
        if (level() instanceof ServerLevel level) MechFx.debris(level, position(), 8, 0.6);
    }

    private Vec3 offset(double side, double up, double forward) {
        Vec3 front = Vec3.directionFromRotation(0, getYRot());
        Vec3 right = Vec3.directionFromRotation(0, getYRot() + 90);
        return position().add(right.scale(side)).add(front.scale(forward)).add(0, up, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            animate();
            return;
        }
        for (int i = 0; i < cooldown.length; i++) if (cooldown[i] > 0) cooldown[i]--;

        if (dropping) {
            MechFx.at(level, ParticleTypes.FLAME, offset(0, 4.8, 0), 12, 0.6, 0.05);
            MechFx.at(level, ParticleTypes.LARGE_SMOKE, offset(0, 5.8, 0), 6, 0.6, 0.02);
            if ((onGround() && tickCount > 2) || isInWater() || tickCount > 100) {
                dropping = false; landTime = 12; waveTime = 8;
                MechFx.at(level, ParticleTypes.EXPLOSION_EMITTER, position(), 1, 0, 0);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 2f, 0.6f);
                playSound(SoundEvents.ANVIL_LAND, 2f, 0.5f);
            }
        }
        int flags = 0;
        if (fireTime > 0) { fireTime--; flags |= F_FIRE; }
        if (spearTime > 0) { spearTime--; flags |= F_SPEAR; }
        if (plasmaTime > 0) { plasmaTime--; flags |= F_PLASMA; }
        if (landTime > 0) { landTime--; flags |= F_LAND; }
        if (waveTime > 0) { MechFx.shockwave(level, position(), (9 - waveTime) * 0.9); waveTime--; }
        if (overTime > 0) {
            overTime--; flags |= F_OVER;
            if (tickCount % 2 == 0) MechFx.at(level, MechFx.RED, offset(0, 2.5, 0), 8, 1.1, 0);
            if (tickCount % 8 == 0) MechFx.at(level, ParticleTypes.LAVA, offset(0, 3.5, -0.5), 2, 0.3, 0);
        }
        if (shieldTime > 0) {
            shieldTime--; flags |= F_SHIELD;
            if (tickCount % 2 == 0) MechFx.shield(level, position().add(0, 2.4, 0), tickCount);
        }
        if (jetTime > 0) {
            jetTime--; flags |= F_JET;
            MechFx.jet(level, offset(0.6, 0.3, -0.3));
            MechFx.jet(level, offset(-0.6, 0.3, -0.3));
        }
        if (dashTime > 0) {
            dashTime--;
            flags |= F_DASH;
            MechFx.at(level, MechFx.ORANGE, position().add(0, 2, 0), 14, 0.9, 0);
            MechFx.at(level, ParticleTypes.CLOUD, position().add(0, 0.4, 0), 5, 0.5, 0.02);
        }
        entityData.set(FLAGS, flags);

        if (tickCount % 6 == 0) {
            MechFx.at(level, ParticleTypes.SMOKE, offset(0.5, 4.6, -0.3), 3, 0.08, 0.02);
            MechFx.at(level, ParticleTypes.SMOKE, offset(-0.5, 4.6, -0.3), 3, 0.08, 0.02);
        }
        if (getHealth() < getMaxHealth() * 0.35f && tickCount % 4 == 0) {
            MechFx.at(level, ParticleTypes.LARGE_SMOKE, offset(0, 3, 0), 2, 0.8, 0.02);
            MechFx.at(level, ParticleTypes.ELECTRIC_SPARK, offset(0, 2.5, 0), 4, 0.9, 0.3);
            MechFx.at(level, ParticleTypes.SMALL_FLAME, offset(0.4, 2.8, 0), 2, 0.5, 0.01);
        }
        if (tickCount % 5 == 0 && getControllingPassenger() instanceof ServerPlayer pilot) {
            int bars = (int) Math.ceil(getHealth() / getMaxHealth() * 20);
            pilot.sendOverlayMessage(Component.literal("§a" + "▮".repeat(bars) + "§8" + "▮".repeat(20 - bars)
                    + " §bPlasma " + status(PLASMA) + " §fKhiên " + status(SHIELD)
                    + " §cQuá tải " + status(OVERDRIVE)));
        }
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    private void blend(int index, boolean on, float step) {
        anim[index] = approach(anim[index], on ? 1 : 0, step);
    }

    private void timed(int index, int rising, int flag, int ticks) {
        anim[index] = (rising & flag) != 0 ? 1 : Math.max(0, anim[index] - 1f / ticks);
    }

    private void animate() {
        System.arraycopy(anim, 0, animOld, 0, ANIMS);
        int flags = mechFlags();
        int rising = flags & ~lastFlags;
        lastFlags = flags;
        blend(A_POWER, getControllingPassenger() != null, 0.07f);
        blend(A_FIRE, (flags & F_FIRE) != 0, 0.25f);
        blend(A_JET, (flags & F_JET) != 0, 0.15f);
        blend(A_SHIELD, (flags & F_SHIELD) != 0, 0.15f);
        blend(A_DASH, (flags & F_DASH) != 0, 0.3f);
        boolean firing = (flags & F_FIRE) != 0;
        float idleSpin = (flags & F_OVER) != 0 ? 0.25f : 0;
        spinSpeed = approach(spinSpeed, firing ? 1.15f : idleSpin, firing ? 0.25f : 0.035f);
        anim[A_SPIN] += spinSpeed;
        timed(A_KICK, rising, F_PLASMA, 12);
        timed(A_SPEAR, rising, F_SPEAR, 13);
        timed(A_LAND, rising, F_LAND, 18);
    }

    private String status(int action) {
        return cooldown[action] == 0 ? "✔" : (cooldown[action] + 19) / 20 + "s";
    }

    private List<LivingEntity> targets(ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive() && !hasPassenger(e));
    }

    private Vec3 shoot(ServerLevel level, ServerPlayer pilot, double range, float damage) {
        Vec3 from = pilot.getEyePosition();
        Vec3 to = level.clip(new ClipContext(from, from.add(pilot.getLookAngle().scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
        Vec3 end = to; LivingEntity target = null;
        for (LivingEntity e : targets(level, new AABB(from, to).inflate(1))) {
            Vec3 hit = e.getBoundingBox().inflate(0.3).clip(from, to).orElse(null);
            if (hit != null && from.distanceToSqr(hit) < from.distanceToSqr(end)) { end = hit; target = e; }
        }
        if (target != null && damage > 0) target.hurtServer(level, level.damageSources().playerAttack(pilot), damage);
        return end;
    }

    public void act(ServerPlayer pilot, int action) {
        if (action < 0 || action >= cooldown.length || cooldown[action] > 0) return;
        ServerLevel level = (ServerLevel) level();
        float power = overTime > 0 ? 1.5f : 1f;
        switch (action) {
            case GATLING -> { cooldown[action] = 2; fireTime = 4; MechFx.gatling(level, offset(1.2, 2.9, 2.0), shoot(level, pilot, 48, 7 * power)); playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 0.8f, 1.6f); }
            case PLASMA -> { cooldown[action] = 40; plasmaTime = 8; Vec3 end = shoot(level, pilot, 64, 0); MechFx.plasma(level, offset(1.2, 2.9, 2.0), end); playSound(SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.6f); level.explode(pilot, end.x, end.y, end.z, 3f * power, Level.ExplosionInteraction.NONE); }
            case SPEAR -> {
                cooldown[action] = 15; spearTime = 8; Vec3 look = pilot.getLookAngle();
                for (LivingEntity e : targets(level, getBoundingBox().inflate(6))) {
                    Vec3 dir = e.getBoundingBox().getCenter().subtract(pilot.getEyePosition()).normalize();
                    if (dir.dot(look) > 0.5) { e.hurtServer(level, level.damageSources().playerAttack(pilot), 20 * power); e.push(look.x * 1.5, 0.4, look.z * 1.5); }
                }
                MechFx.spear(level, pilot.getEyePosition(), look); playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.5f, 0.7f);
            }
            case SHIELD -> { cooldown[action] = 300; shieldTime = 100; playSound(SoundEvents.BEACON_ACTIVATE, 1f, 1.4f); }
            case OVERDRIVE -> { cooldown[action] = 1200; overTime = 200; MechFx.burst(level, MechFx.RED, position().add(0, 2, 0), 48, 1); MechFx.burst(level, ParticleTypes.FLAME, position().add(0, 0.5, 0), 40, 0.5); playSound(SoundEvents.BEACON_ACTIVATE, 1.5f, 0.6f); }
            case SLAM -> {
                cooldown[action] = 50; landTime = 10; waveTime = 8;
                for (LivingEntity e : targets(level, getBoundingBox().inflate(7, 1, 7))) { e.hurtServer(level, level.damageSources().playerAttack(pilot), 18 * power); e.push(0, 0.9, 0); }
                MechFx.at(level, ParticleTypes.EXPLOSION_EMITTER, position(), 1, 0, 0);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5f, 0.7f); playSound(SoundEvents.ANVIL_LAND, 1.5f, 0.5f);
            }
            case JET -> jetTime = 4;
            case DASH -> { cooldown[action] = 18; dashTime = 7; playSound(SoundEvents.FIRECHARGE_USE, 1f, 1.3f); }
            default -> { }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) { MechFx.explosion(level, position()); playSound(SoundEvents.GENERIC_EXPLODE.value(), 2f, 0.8f); }
    }
} 
