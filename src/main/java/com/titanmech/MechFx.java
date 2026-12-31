package com.titanmech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class MechFx {
    static final ParticleOptions ORANGE = new DustParticleOptions(0xFFA020, 0.9f);
    static final ParticleOptions CYAN = new DustParticleOptions(0x30E0FF, 1.2f);
    static final ParticleOptions RED = new DustParticleOptions(0xFF2010, 1.4f);

    static void at(ServerLevel l, ParticleOptions p, Vec3 v, int count, double spread, double speed) {
        l.sendParticles(p, v.x, v.y, v.z, count, spread, spread, spread, speed);
    }

    static void fly(ServerLevel l, ParticleOptions p, Vec3 v, double dx, double dy, double dz, double speed) {
        l.sendParticles(p, v.x, v.y, v.z, 0, dx, dy, dz, speed);
    }

    static void line(ServerLevel l, ParticleOptions p, Vec3 a, Vec3 b, double step) {
        Vec3 d = b.subtract(a);
        int n = (int) (d.length() / step) + 1;
        for (int i = 1; i <= n; i++) at(l, p, a.add(d.scale((double) i / n)), 1, 0, 0);
    }

    static void debris(ServerLevel l, Vec3 v, int count, double spread) {
        BlockState s = l.getBlockState(BlockPos.containing(v.x, v.y - 0.3, v.z));
        if (!s.isAir()) at(l, new BlockParticleOption(ParticleTypes.BLOCK, s), v, count, spread, 0.15);
    }

    static void burst(ServerLevel l, ParticleOptions p, Vec3 c, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            fly(l, p, c, Math.cos(a), 0.05, Math.sin(a), speed);
        }
    }

    static void gatling(ServerLevel l, Vec3 muzzle, Vec3 end) {
        at(l, ParticleTypes.FLAME, muzzle, 5, 0.12, 0.04);
        at(l, ParticleTypes.SMOKE, muzzle, 3, 0.1, 0.02);
        line(l, ORANGE, muzzle, end, 1.1);
        at(l, ParticleTypes.CRIT, end, 8, 0.15, 0.4);
        at(l, ParticleTypes.LAVA, end, 1, 0, 0);
        debris(l, end, 6, 0.15);
    }

    static void plasma(ServerLevel l, Vec3 a, Vec3 b) {
        Vec3 d = b.subtract(a);
        Vec3 u = d.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 w = d.cross(u).normalize();
        int n = (int) (d.length() * 2) + 1;
        for (int i = 1; i <= n; i++) {
            Vec3 c = a.add(d.scale((double) i / n));
            double t = i * 0.7;
            Vec3 o = u.scale(Math.cos(t) * 0.45).add(w.scale(Math.sin(t) * 0.45));
            at(l, CYAN, c.add(o), 1, 0, 0);
            at(l, CYAN, c.subtract(o), 1, 0, 0);
            if (i % 3 == 0) at(l, ParticleTypes.END_ROD, c, 1, 0, 0);
        }
        at(l, ParticleTypes.EXPLOSION_EMITTER, b, 1, 0, 0);
        at(l, ParticleTypes.ELECTRIC_SPARK, b, 60, 0.6, 0.8);
        burst(l, ParticleTypes.SOUL_FIRE_FLAME, b, 36, 0.55);
    }

    static void spear(ServerLevel l, Vec3 eye, Vec3 look) {
        Vec3 side = look.cross(new Vec3(0, 1, 0)).normalize();
        for (int i = -10; i <= 10; i++) {
            double a = i * 0.11;
            Vec3 p = eye.add(look.scale(Math.cos(a) * 4)).add(side.scale(Math.sin(a) * 4)).add(0, -1.2, 0);
            at(l, ORANGE, p, 3, 0.1, 0);
            if (i % 4 == 0) at(l, ParticleTypes.SWEEP_ATTACK, p, 1, 0, 0);
        }
        line(l, ParticleTypes.ELECTRIC_SPARK, eye.add(0, -1.2, 0), eye.add(look.scale(6)), 0.4);
    }

    static void shield(ServerLevel l, Vec3 center, int tick) {
        for (int i = 0; i < 28; i++) {
            double y = 1 - (i + 0.5) / 14.0;
            double r = Math.sqrt(1 - y * y);
            double a = i * 2.39996 + tick * 0.15;
            at(l, CYAN, center.add(Math.cos(a) * r * 2.8, y * 2.8, Math.sin(a) * r * 2.8), 1, 0, 0);
        }
    }

    static void jet(ServerLevel l, Vec3 foot) {
        for (int i = 0; i < 4; i++) {
            fly(l, ParticleTypes.SOUL_FIRE_FLAME, foot, (i % 2 - 0.5) * 0.15, -1, (i / 2 - 0.5) * 0.15, 0.55);
        }
        fly(l, ParticleTypes.FLAME, foot, 0, -1, 0, 0.35);
        at(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, foot.add(0, -0.6, 0), 1, 0.1, 0.01);
    }

    static void shockwave(ServerLevel l, Vec3 c, double radius) {
        int n = (int) (radius * 8);
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            Vec3 p = c.add(Math.cos(a) * radius, 0.2, Math.sin(a) * radius);
            debris(l, p, 3, 0.2);
            at(l, i % 3 == 0 ? ParticleTypes.FLAME : ParticleTypes.CLOUD, p, 1, 0.1, 0.03);
        }
    }

    static void explosion(ServerLevel l, Vec3 c) {
        at(l, ParticleTypes.EXPLOSION_EMITTER, c.add(0, 2, 0), 3, 1.2, 0);
        at(l, ParticleTypes.LAVA, c.add(0, 2, 0), 40, 1.2, 0);
        at(l, ParticleTypes.LARGE_SMOKE, c.add(0, 2, 0), 60, 1.5, 0.1);
        burst(l, ParticleTypes.FLAME, c.add(0, 0.5, 0), 48, 0.7);
    }
}
