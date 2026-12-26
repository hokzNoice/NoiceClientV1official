package dev.nc.cosmetics;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;

/** Tous les effets sont en particules, visibles seulement par toi. */
final class Effects {
    private static final class Ring {
        final double x, y, z;
        final int color;
        int age;
        Ring(double x, double y, double z, int color) {
            this.x = x; this.y = y; this.z = z; this.color = color;
        }
    }

    private static final List<Ring> RINGS = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static int time;

    static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (p == null || level == null) {
            RINGS.clear();
            return;
        }
        if (mc.isPaused()) return;
        Config c = NcClient.config;
        time++;

        boolean onGround = p.onGround();
        if (c.jumpCircles && wasOnGround && !onGround && p.getDeltaMovement().y > 0) {
            RINGS.add(new Ring(p.getX(), p.yo + 0.05, p.getZ(), 0xB469FF));
        }
        wasOnGround = onGround;

        RINGS.removeIf(r -> {
            double radius = 0.3 + r.age * 0.2;
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI * 2 / 40;
                dust(level, r.color, 0.5f, r.x + Math.cos(a) * radius, r.y, r.z + Math.sin(a) * radius);
            }
            return ++r.age > 8;
        });

        // Les cosmétiques sont cachés en première personne pour ne pas gêner la vue
        if (mc.options.getCameraType().isFirstPerson() || p.isInvisible() || time % 2 != 0) return;

        double yaw = Math.toRadians(p.yBodyRot);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw); // avant
        double rx = -fz, rz = fx;                       // droite
        double head = p.getY() + p.getBbHeight();

        if (c.angelWings || c.darkWings) {
            int color = c.darkWings ? 0x17121F : 0xF5F0FF;
            double flap = 0.25 + 0.15 * Math.sin(time * 0.15);
            for (int side = -1; side <= 1; side += 2) {
                for (int feather = 0; feather < 7; feather++) {
                    double t = (feather + 1) / 7.0;
                    for (int k = 0; k <= 4; k++) {
                        double out = 0.15 + t * 1.1;
                        double up = p.getY() + 1.25 + Math.sin(t * Math.PI * 0.7) * 0.55 - k * 0.13 * (0.5 + t);
                        double back = 0.25 + out * flap;
                        dust(level, color, 0.45f,
                                p.getX() + rx * out * side - fx * back, up,
                                p.getZ() + rz * out * side - fz * back);
                    }
                }
            }
        }
        if (c.halo) {
            for (int i = 0; i < 20; i++) {
                double a = i * Math.PI / 10 + time * 0.05;
                dust(level, 0xD9B8FF, 0.4f, p.getX() + Math.cos(a) * 0.35, head + 0.3, p.getZ() + Math.sin(a) * 0.35);
            }
        }
        if (c.crown) {
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12;
                double x = p.getX() + Math.cos(a) * 0.3, z = p.getZ() + Math.sin(a) * 0.3;
                dust(level, 0xFFD447, 0.4f, x, head + 0.1, z);
                if (i % 4 == 0) {
                    dust(level, 0xFFD447, 0.4f, x, head + 0.2, z);
                    dust(level, 0xFFFFFF, 0.4f, x, head + 0.3, z);
                }
            }
        }
    }

    static void hit(Entity target) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (NcClient.config.shockwave) {
            RINGS.add(new Ring(target.getX(), target.getY() + 0.1, target.getZ(), 0x6FD6FF));
        }
        if (NcClient.config.hitEffects) {
            for (int i = 0; i < 18; i++) {
                mc.level.addParticle(ParticleTypes.END_ROD,
                        target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
                        (Math.random() - 0.5) * 0.3, (Math.random() - 0.3) * 0.3, (Math.random() - 0.5) * 0.3);
            }
        }
    }

    private static void dust(ClientLevel level, int color, float size, double x, double y, double z) {
        level.addParticle(new DustParticleOptions(color, size), x, y, z, 0, 0, 0);
    }
}
