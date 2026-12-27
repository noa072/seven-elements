package com.example.elements;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 各元素の技と奥義。攻撃が当たるのは敵モブだけ */
public final class Abilities {

    public static void skill(ServerPlayer p, Element element) {
        ServerLevel level = (ServerLevel) p.level();
        switch (element) {
            case FLAME -> {
                ring(level, p.position(), 4, ParticleTypes.FLAME);
                for (LivingEntity e : near(p, p.position(), 4)) {
                    hit(p, e, 6);
                    e.igniteForSeconds(4);
                }
            }
            case TIDE -> {
                line(p, 12, ParticleTypes.SPLASH);
                for (LivingEntity e : front(p, 12, 0.95)) {
                    hit(p, e, 7);
                    knock(e, p.getLookAngle().scale(0.8));
                }
            }
            case GALE -> {
                Vec3 center = p.position().add(p.getLookAngle().scale(5));
                Tasks.add(p, 40, t -> {
                    ring(level, center, 2, ParticleTypes.CLOUD);
                    for (LivingEntity e : near(p, center, 6)) {
                        knock(e, center.subtract(e.position()).scale(0.04));
                        if (t % 10 == 0) hit(p, e, 2);
                    }
                });
            }
            case STONE -> {
                line(p, 8, ParticleTypes.CRIT);
                for (LivingEntity e : front(p, 8, 0.85)) {
                    hit(p, e, 7);
                    knock(e, new Vec3(0, 0.7, 0));
                }
            }
            case BOLT -> {
                line(p, 10, ParticleTypes.ELECTRIC_SPARK);
                for (LivingEntity e : front(p, 10, 0.85)) {
                    hit(p, e, 6);
                    effect(e, new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                }
                effect(p, new MobEffectInstance(MobEffects.SPEED, 100, 1));
            }
            case LEAF -> {
                for (LivingEntity e : front(p, 8, 0.7)) {
                    hit(p, e, 4);
                    effect(e, new MobEffectInstance(MobEffects.SLOWNESS, 80, 4));
                    burstAt(level, e.position(), ParticleTypes.HAPPY_VILLAGER, 30);
                }
            }
            case FROST -> {
                line(p, 7, ParticleTypes.SNOWFLAKE);
                for (LivingEntity e : front(p, 7, 0.6)) {
                    hit(p, e, 5);
                    effect(e, new MobEffectInstance(MobEffects.SLOWNESS, 100, 2));
                }
            }
        }
    }

    public static void burst(ServerPlayer p, Element element) {
        ServerLevel level = (ServerLevel) p.level();
        Vec3 origin = p.position();
        switch (element) {
            case FLAME -> {
                Vec3 center = origin.add(p.getLookAngle().scale(6));
                zone(p, center, 5, 60, 4, ParticleTypes.FLAME, e -> e.igniteForSeconds(5));
            }
            case TIDE -> Tasks.add(p, 120, t -> {
                if (t % 4 == 0) ring(level, p.position(), 4, ParticleTypes.SPLASH);
                if (t % 20 == 0) {
                    p.heal(2);
                    for (LivingEntity e : near(p, p.position(), 4)) hit(p, e, 3);
                }
            });
            case GALE -> {
                Vec3 direction = p.getLookAngle().multiply(1, 0, 1).normalize();
                Tasks.add(p, 80, t -> {
                    Vec3 center = origin.add(direction.scale(1 + t * 0.2));
                    ring(level, center, 3, ParticleTypes.CLOUD);
                    for (LivingEntity e : near(p, center, 4)) {
                        knock(e, center.subtract(e.position()).scale(0.05).add(0, 0.08, 0));
                        if (t % 10 == 0) hit(p, e, 3);
                    }
                });
            }
            case STONE -> {
                ring(level, origin, 6, ParticleTypes.CRIT);
                for (LivingEntity e : near(p, origin, 6)) {
                    hit(p, e, 10);
                    knock(e, e.position().subtract(origin).normalize().add(0, 0.5, 0));
                }
                effect(p, new MobEffectInstance(MobEffects.RESISTANCE, 200, 1));
                effect(p, new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
            }
            case BOLT -> Tasks.add(p, 160, t -> {
                if (t % 20 != 0) return;
                near(p, p.position(), 10).stream().limit(3).forEach(e -> {
                    for (int y = 0; y < 8; y++) {
                        burstAt(level, e.position().add(0, y * 0.5, 0), ParticleTypes.ELECTRIC_SPARK, 6);
                    }
                    hit(p, e, 6);
                });
            });
            case LEAF -> zone(p, origin, 6, 160, 3, ParticleTypes.HAPPY_VILLAGER,
                    e -> effect(e, new MobEffectInstance(MobEffects.POISON, 60, 0)));
            case FROST -> zone(p, origin, 6, 120, 3, ParticleTypes.SNOWFLAKE,
                    e -> effect(e, new MobEffectInstance(MobEffects.SLOWNESS, 40, 5)));
        }
    }

    private interface Extra {
        void apply(LivingEntity entity);
    }

    /** その場に残り、1秒ごとにダメージを与える領域 */
    private static void zone(ServerPlayer p, Vec3 center, double radius, int duration, float damage,
                             ParticleOptions particle, Extra extra) {
        ServerLevel level = (ServerLevel) p.level();
        Tasks.add(p, duration, t -> {
            if (t % 5 == 0) ring(level, center, radius, particle);
            if (t % 20 == 0) {
                for (LivingEntity e : near(p, center, radius)) {
                    hit(p, e, damage);
                    extra.apply(e);
                }
            }
        });
    }

    private static List<LivingEntity> near(ServerPlayer p, Vec3 center, double radius) {
        AABB box = new AABB(center, center).inflate(radius);
        return ((ServerLevel) p.level()).getEntitiesOfClass(LivingEntity.class, box,
                e -> e instanceof Enemy && e.isAlive() && e.position().distanceTo(center) <= radius);
    }

    private static List<LivingEntity> front(ServerPlayer p, double range, double minDot) {
        Vec3 look = p.getLookAngle();
        return near(p, p.position(), range).stream()
                .filter(e -> e.getBoundingBox().getCenter().subtract(p.getEyePosition())
                        .normalize().dot(look) >= minDot)
                .filter(p::hasLineOfSight)
                .toList();
    }

    private static void hit(ServerPlayer p, LivingEntity e, float damage) {
        ServerLevel level = (ServerLevel) p.level();
        e.hurtServer(level, level.damageSources().playerAttack(p), damage);
    }

    private static void knock(LivingEntity e, Vec3 v) {
        e.push(v.x, v.y, v.z);
        e.hurtMarked = true;
    }

    private static void effect(LivingEntity e, MobEffectInstance instance) {
        e.addEffect(instance);
    }

    private static void burstAt(ServerLevel level, Vec3 pos, ParticleOptions particle, int count) {
        level.sendParticles(particle, pos.x, pos.y + 1, pos.z, count, 0.3, 0.5, 0.3, 0.02);
    }

    private static void ring(ServerLevel level, Vec3 center, double radius, ParticleOptions particle) {
        for (int i = 0; i < 24; i++) {
            double a = Math.PI * 2 * i / 24;
            level.sendParticles(particle, center.x + Math.cos(a) * radius, center.y + 0.3,
                    center.z + Math.sin(a) * radius, 2, 0.1, 0.2, 0.1, 0.01);
        }
    }

    private static void line(ServerPlayer p, int length, ParticleOptions particle) {
        ServerLevel level = (ServerLevel) p.level();
        for (int i = 2; i <= length * 2; i++) {
            Vec3 pos = p.getEyePosition().add(p.getLookAngle().scale(i * 0.5));
            level.sendParticles(particle, pos.x, pos.y - 0.3, pos.z, 4, 0.2, 0.2, 0.2, 0.01);
        }
    }
}
