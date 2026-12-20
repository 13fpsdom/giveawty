/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Gfx;
import com.donutpay.Sounds;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class PopupFx {
    private static final Random RNG = new Random();
    private static final int MAX_PARTS = 700;
    private static final int SPARK = 0;
    private static final int CONFETTI = 1;
    private static final int COIN = 2;
    private static final int STAR = 3;
    private static final List<P> PARTS = new ArrayList<P>();
    private static final List<Burst> BURSTS = new ArrayList<Burst>();
    private static final long FLIGHT_MS = 520L;
    private static long flashAt = -1L;
    private static long shockAt = -1L;
    private static long lightningAt = -1L;
    private static long raysAt = -1L;
    private static long vignetteAt = -1L;
    private static long shakeAt = -1L;
    private static long worldUntil = 0L;
    private static long lightningSeed = 0L;
    private static float cx;
    private static float cy;
    private static int mainColor;

    private PopupFx() {
    }

    static int tier(long amount) {
        if (!DonutPayConfig.get().popupTiers) {
            return 1;
        }
        if (amount >= 1000000000L) {
            return 3;
        }
        if (amount >= 100000000L) {
            return 2;
        }
        if (amount >= 1000000L) {
            return 1;
        }
        return 0;
    }

    private static float mult(int tier) {
        if (!DonutPayConfig.get().popupTiers) {
            return 1.0f;
        }
        return switch (tier) {
            case 0 -> 0.5f;
            case 1 -> 1.0f;
            case 2 -> 1.5f;
            default -> 2.2f;
        };
    }

    static void trigger(long amount, int guiW, int guiH, float popupCx, float popupCy, int accent) {
        int i;
        int n;
        DonutPayConfig c = DonutPayConfig.get();
        long now = System.currentTimeMillis();
        cx = popupCx;
        cy = popupCy;
        mainColor = accent;
        int tier = PopupFx.tier(amount);
        float m = PopupFx.mult(tier);
        if (c.fxFlash) {
            flashAt = now;
        }
        if (c.fxShockwave) {
            shockAt = now;
        }
        if (c.fxRays) {
            raysAt = now;
        }
        if (c.fxVignette) {
            vignetteAt = now;
        }
        if (c.fxLightning) {
            lightningAt = now;
            lightningSeed = RNG.nextLong();
        }
        if (c.popupArrivalShake) {
            shakeAt = now;
        }
        if (c.fxWorld) {
            worldUntil = now + 2500L;
        }
        if (c.fxConfetti) {
            n = Math.round((float)c.fxConfettiCount * m);
            for (i = 0; i < n && PARTS.size() < 700; ++i) {
                P p = new P();
                p.kind = 1;
                p.color = Mth.hsvToRgb((float)RNG.nextFloat(), (float)0.7f, (float)1.0f);
                p.phase = RNG.nextFloat() * 6.28f;
                p.size = 2.0f;
                switch (c.fxConfettiFrom == null ? "top" : c.fxConfettiFrom) {
                    case "popup": {
                        p.x0 = popupCx;
                        p.y0 = popupCy;
                        p.vx = (RNG.nextFloat() - 0.5f) * 240.0f;
                        p.vy = -120.0f - RNG.nextFloat() * 130.0f;
                        p.grav = 260.0f;
                        p.life = 1800 + RNG.nextInt(900);
                        break;
                    }
                    case "burst": {
                        double a = RNG.nextDouble() * Math.PI * 2.0;
                        double sp = 70.0 + RNG.nextDouble() * 150.0;
                        p.x0 = popupCx;
                        p.y0 = popupCy;
                        p.vx = (float)(Math.cos(a) * sp);
                        p.vy = (float)(Math.sin(a) * sp);
                        p.grav = 110.0f;
                        p.life = 1800 + RNG.nextInt(900);
                        break;
                    }
                    default: {
                        p.x0 = RNG.nextFloat() * (float)guiW;
                        p.y0 = -6.0f - RNG.nextFloat() * 40.0f;
                        p.vx = (RNG.nextFloat() - 0.5f) * 30.0f;
                        p.vy = 45.0f + RNG.nextFloat() * 60.0f;
                        p.grav = 8.0f;
                        p.life = (int)((float)(guiH + 60) / p.vy * 1000.0f) + 200;
                        p.born = now + (long)RNG.nextInt(700);
                    }
                }
                if (p.born == 0L) {
                    p.born = now;
                }
                PARTS.add(p);
            }
        }
        if (c.fxMoneyRain) {
            n = Math.round((float)c.fxMoneyCount * m);
            int col = DonutPayConfig.rgb(c.fxMoneyColor);
            for (int i2 = 0; i2 < n && PARTS.size() < 700; ++i2) {
                P p = new P();
                p.kind = 2;
                p.color = Gfx.lerp(col, 0xFFFFFF, RNG.nextFloat() * 0.3f) & 0xFFFFFF;
                p.phase = RNG.nextFloat() * 6.28f;
                p.x0 = RNG.nextFloat() * (float)guiW;
                p.y0 = -10.0f;
                p.vx = 0.0f;
                p.vy = 70.0f + RNG.nextFloat() * 70.0f;
                p.grav = 20.0f;
                p.life = (int)((float)(guiH + 30) / p.vy * 1000.0f) + 300;
                p.born = now + (long)RNG.nextInt(1200);
                PARTS.add(p);
            }
        }
        if (c.fxStars) {
            n = Math.round(16.0f * m);
            for (i = 0; i < n && PARTS.size() < 700; ++i) {
                P p = new P();
                p.kind = 3;
                p.color = RNG.nextInt(3) == 0 ? 0xFFFFFF : accent;
                p.x0 = popupCx + (RNG.nextFloat() - 0.5f) * 190.0f;
                p.y0 = popupCy + (RNG.nextFloat() - 0.5f) * 70.0f;
                p.size = 1 + RNG.nextInt(2);
                p.life = 500 + RNG.nextInt(900);
                p.born = now + (long)RNG.nextInt(1800);
                PARTS.add(p);
            }
        }
        if (c.fxFireworks) {
            n = Math.max(1, Math.round((float)c.fxFireworkBursts * m));
            for (i = 0; i < n && BURSTS.size() < 16; ++i) {
                String where;
                Burst b = new Burst();
                b.start = now + (long)i * 380L + (long)RNG.nextInt(160);
                switch (where = c.fxFireworkWhere == null ? "around" : c.fxFireworkWhere) {
                    case "screen": {
                        b.x = (float)guiW * (0.1f + RNG.nextFloat() * 0.8f);
                        b.y = (float)guiH * (0.12f + RNG.nextFloat() * 0.43f);
                        break;
                    }
                    case "top": {
                        b.x = (float)guiW * (0.15f + RNG.nextFloat() * 0.7f);
                        b.y = (float)guiH * (0.08f + RNG.nextFloat() * 0.17f);
                        break;
                    }
                    default: {
                        b.x = Mth.clamp((float)(popupCx + (RNG.nextFloat() - 0.5f) * 240.0f), (float)12.0f, (float)(guiW - 12));
                        b.y = Mth.clamp((float)(popupCy + (RNG.nextFloat() - 0.8f) * 110.0f), (float)12.0f, (float)(guiH - 12));
                    }
                }
                b.sx = b.x + (RNG.nextFloat() - 0.5f) * 60.0f;
                b.sx = Mth.clamp((float)b.sx, (float)0.0f, (float)guiW);
                b.shape = c.fxFireworkShape;
                b.color = PopupFx.burstColor(c);
                if (c.fxFireworkSound) {
                    Sounds.later(Math.max(0L, b.start - now), "entity.firework_rocket.launch", 1.0f, PopupFx.vol());
                }
                BURSTS.add(b);
            }
        }
    }

    private static float vol() {
        return (float)DonutPayConfig.get().soundVolume / 100.0f;
    }

    private static int burstColor(DonutPayConfig c) {
        String mode;
        return switch (mode = c.fxFireworkColors == null ? "rainbow" : c.fxFireworkColors) {
            case "gold" -> (new int[]{16766720, 16753920, 16773792, 0xFFFFFF})[RNG.nextInt(4)];
            case "theme" -> {
                if (RNG.nextBoolean()) {
                    yield mainColor;
                }
                yield DonutPayConfig.rgb(c.popupAmountColor);
            }
            case "custom" -> Gfx.lerp(DonutPayConfig.rgb(c.fxFireworkColor), 0xFFFFFF, RNG.nextFloat() * 0.35f) & 0xFFFFFF;
            default -> Mth.hsvToRgb((float)RNG.nextFloat(), (float)0.75f, (float)1.0f);
        };
    }

    private static void explode(Burst b, long now) {
        P p;
        int i;
        String shape;
        DonutPayConfig c = DonutPayConfig.get();
        String string = shape = b.shape == null ? "sphere" : b.shape;
        if (shape.equals("mix")) {
            shape = (new String[]{"sphere", "ring", "star", "heart"})[RNG.nextInt(4)];
        }
        float size = (float)Mth.clamp((int)c.fxFireworkSize, (int)30, (int)300) / 100.0f;
        int n = Math.round(Mth.clamp((float)(34.0f * size), (float)14.0f, (float)90.0f));
        for (i = 0; i < n && PARTS.size() < 700; ++i) {
            p = new P();
            p.kind = 0;
            p.born = now;
            p.x0 = b.x;
            p.y0 = b.y;
            p.size = 2.0f;
            p.life = 900 + RNG.nextInt(500);
            p.trail = c.fxFireworkTrail;
            p.color = RNG.nextInt(5) == 0 ? Gfx.lerp(b.color, 0xFFFFFF, 0.6f) & 0xFFFFFF : b.color;
            p.grav = 45.0f;
            double a = (double)i * Math.PI * 2.0 / (double)n;
            switch (shape) {
                case "ring": {
                    p.vx = (float)(Math.cos(a) * 100.0 * (double)size);
                    p.vy = (float)(Math.sin(a) * 100.0 * (double)size);
                    break;
                }
                case "star": {
                    double r = (0.4 + 0.6 * Math.abs(Math.cos(2.5 * a))) * 115.0 * (double)size;
                    p.vx = (float)(Math.cos(a - 1.5707963267948966) * r);
                    p.vy = (float)(Math.sin(a - 1.5707963267948966) * r);
                    break;
                }
                case "heart": {
                    double hx = 16.0 * Math.pow(Math.sin(a), 3.0);
                    double hy = -(13.0 * Math.cos(a) - 5.0 * Math.cos(2.0 * a) - 2.0 * Math.cos(3.0 * a) - Math.cos(4.0 * a));
                    p.vx = (float)(hx * 6.4 * (double)size);
                    p.vy = (float)(hy * 6.4 * (double)size);
                    p.grav = 25.0f;
                    break;
                }
                default: {
                    double ang = RNG.nextDouble() * Math.PI * 2.0;
                    double sp = (35.0 + RNG.nextDouble() * 85.0) * (double)size;
                    p.vx = (float)(Math.cos(ang) * sp);
                    p.vy = (float)(Math.sin(ang) * sp);
                }
            }
            PARTS.add(p);
        }
        if (c.fxFireworkCrackle) {
            for (i = 0; i < 12 && PARTS.size() < 700; ++i) {
                p = new P();
                p.kind = 3;
                p.color = 0xFFFFFF;
                p.size = 1.0f;
                double ang = RNG.nextDouble() * Math.PI * 2.0;
                double d = (20.0 + RNG.nextDouble() * 70.0) * (double)size;
                p.x0 = b.x + (float)(Math.cos(ang) * d);
                p.y0 = b.y + (float)(Math.sin(ang) * d) + 10.0f;
                p.life = 250 + RNG.nextInt(250);
                p.born = now + 350L + (long)RNG.nextInt(700);
                PARTS.add(p);
            }
        }
        if (c.fxFireworkSound) {
            Sounds.raw("entity.firework_rocket.blast", 0.85f + RNG.nextFloat() * 0.3f, PopupFx.vol());
            if (c.fxFireworkCrackle) {
                Sounds.later(350L, "entity.firework_rocket.twinkle", 1.0f, PopupFx.vol());
            }
        }
    }

    static float[] shake(long now) {
        if (shakeAt < 0L) {
            return new float[]{0.0f, 0.0f};
        }
        long age = now - shakeAt;
        if (age > 450L) {
            shakeAt = -1L;
            return new float[]{0.0f, 0.0f};
        }
        float k = 1.0f - (float)age / 450.0f;
        return new float[]{(float)Math.sin((double)age / 28.0) * 4.0f * k, (float)Math.cos((double)age / 23.0) * 3.0f * k};
    }

    private static ParticleOptions particle(String key) {
        return switch (key == null ? "" : key) {
            case "firework" -> ParticleTypes.FIREWORK;
            case "heart" -> ParticleTypes.HEART;
            case "flame" -> ParticleTypes.FLAME;
            case "totem" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "enchant" -> ParticleTypes.ENCHANT;
            case "villager" -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.END_ROD;
        };
    }

    static void tick(Minecraft mc) {
        DonutPayConfig c = DonutPayConfig.get();
        if (!c.fxWorld || System.currentTimeMillis() > worldUntil || mc.player == null || mc.level == null) {
            return;
        }
        try {
            Vec3 eye = mc.player.getEyePosition();
            Vec3 look = mc.player.getLookAngle();
            Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
            if (right.lengthSqr() < 1.0E-4) {
                right = new Vec3(1.0, 0.0, 0.0);
            }
            right = right.normalize();
            Vec3 up = right.cross(look).normalize();
            ParticleOptions type = PopupFx.particle(c.fxWorldParticle);
            double t = (double)System.currentTimeMillis() / 300.0;
            int count = Mth.clamp((int)c.fxWorldCount, (int)1, (int)20);
            for (int i = 0; i < count; ++i) {
                double ang = t + (double)i * (Math.PI * 2 / (double)count) + RNG.nextDouble() * 0.4;
                double rad = 0.6 + RNG.nextDouble() * 0.8;
                Vec3 pos = eye.add(look.scale(1.6 + RNG.nextDouble() * 0.8)).add(right.scale(Math.cos(ang) * rad)).add(up.scale(Math.sin(ang) * rad));
                Vec3 vel = right.scale(-Math.sin(ang) * 0.03).add(up.scale(Math.cos(ang) * 0.03));
                mc.level.addParticle(type, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    static void renderBack(GuiGraphicsExtractor g, int w, int h, long now) {
        int i;
        float env;
        long age;
        DonutPayConfig c = DonutPayConfig.get();
        if (vignetteAt >= 0L) {
            age = now - vignetteAt;
            if (age > 2000L) {
                vignetteAt = -1L;
            } else {
                env = (float)Math.sin(Math.PI * (double)Mth.clamp((float)((float)age / 2000.0f), (float)0.0f, (float)1.0f));
                int col = DonutPayConfig.rgb(c.fxVignetteColor);
                for (i = 0; i < 12; ++i) {
                    float a = 0.3f * env * (1.0f - (float)i / 12.0f);
                    int col32 = Gfx.argb(a, col);
                    g.fill(0, i * 4, w, i * 4 + 4, col32);
                    g.fill(0, h - i * 4 - 4, w, h - i * 4, col32);
                    g.fill(i * 4, 0, i * 4 + 4, h, col32);
                    g.fill(w - i * 4 - 4, 0, w - i * 4, h, col32);
                }
            }
        }
        if (raysAt >= 0L) {
            age = now - raysAt;
            if (age > 2200L) {
                raysAt = -1L;
            } else {
                env = (float)Math.sin(Math.PI * (double)Mth.clamp((float)((float)age / 2200.0f), (float)0.0f, (float)1.0f));
                int len = (int)(50.0f + 90.0f * env);
                for (i = 0; i < 14; ++i) {
                    g.pose().pushMatrix();
                    g.pose().translate(cx, cy);
                    g.pose().rotate((float)((double)age / 1400.0 + (double)i * Math.PI * 2.0 / 14.0));
                    g.fill(6, -3, len, 3, Gfx.argb(0.07f * env, mainColor));
                    g.fill(6, -1, len, 1, Gfx.argb(0.28f * env, mainColor));
                    g.pose().popMatrix();
                }
            }
        }
        if (shockAt >= 0L) {
            age = now - shockAt;
            if (age > 1100L) {
                shockAt = -1L;
            } else {
                for (int ring = 0; ring < 2; ++ring) {
                    long a2 = age - (long)ring * 220L;
                    if (a2 < 0L || a2 > 800L) continue;
                    float r = (float)a2 * 0.2f;
                    float al = 1.0f - (float)a2 / 800.0f;
                    int segs = Math.max(24, (int)(r * 0.9f));
                    for (int k = 0; k < segs; ++k) {
                        double a = (double)k * Math.PI * 2.0 / (double)segs;
                        int x = (int)((double)cx + Math.cos(a) * (double)r);
                        int y = (int)((double)cy + Math.sin(a) * (double)r * 0.6);
                        g.fill(x, y, x + 2, y + 2, Gfx.argb(0.7f * al, mainColor));
                    }
                }
            }
        }
        if (lightningAt >= 0L) {
            age = now - lightningAt;
            if (age > 600L) {
                lightningAt = -1L;
            } else if (age / 70L % 2L == 0L || age < 120L) {
                float al = 1.0f - (float)age / 600.0f;
                Random r = new Random(lightningSeed + age / 140L);
                for (int bolt = 0; bolt < 3; ++bolt) {
                    float x = cx + (float)(bolt - 1) * 60.0f + (r.nextFloat() - 0.5f) * 40.0f;
                    float y = 0.0f;
                    float tx = cx + (float)(bolt - 1) * 14.0f;
                    float ty = cy;
                    int steps = 12;
                    for (int s = 1; s <= steps; ++s) {
                        float nx = Mth.lerp((float)((float)s / (float)steps), (float)(x + 0.0f), (float)tx) + (s == steps ? 0.0f : (r.nextFloat() - 0.5f) * 22.0f);
                        float ny = ty * (float)s / (float)steps;
                        PopupFx.line(g, (int)x, (int)y, (int)nx, (int)ny, Gfx.argb(al, 12572927), Gfx.argb(al * 0.3f, 6986751));
                        x = nx;
                        y = ny;
                    }
                }
            }
        }
    }

    static void renderFront(GuiGraphicsExtractor g, Font font, int w, int h, long now) {
        float k;
        DonutPayConfig c = DonutPayConfig.get();
        Iterator<Burst> bi = BURSTS.iterator();
        while (bi.hasNext()) {
            Burst b = bi.next();
            long age = now - b.start;
            if (age < 0L) continue;
            if (age < 520L) {
                k = (float)age / 520.0f;
                float e = 1.0f - (1.0f - k) * (1.0f - k);
                for (int t = 0; t < 6; ++t) {
                    float kk = Math.max(0.0f, e - (float)t * 0.03f);
                    int x = (int)Mth.lerp((float)kk, (float)b.sx, (float)b.x);
                    int y = (int)Mth.lerp((float)kk, (float)h, (float)b.y);
                    g.fill(x, y, x + 2, y + 2, Gfx.argb((1.0f - (float)t / 6.0f) * 0.9f, t == 0 ? 0xFFFFFF : 16762976));
                }
                continue;
            }
            if (b.exploded) continue;
            b.exploded = true;
            PopupFx.explode(b, now);
            if (c.fxFireworkSound) {
                // empty if block
            }
            if (c.fxFlash) {
                // empty if block
            }
            bi.remove();
        }
        Iterator<P> it = PARTS.iterator();
        block7: while (it.hasNext()) {
            P p = it.next();
            long age = now - p.born;
            if (age < 0L) continue;
            if (age > (long)p.life) {
                it.remove();
                continue;
            }
            float ts = (float)age / 1000.0f;
            float k2 = (float)age / (float)p.life;
            float x = p.x0 + p.vx * ts;
            float y = p.y0 + p.vy * ts + 0.5f * p.grav * ts * ts;
            switch (p.kind) {
                case 0: {
                    float fade = 1.0f - k2 * k2;
                    if (p.trail) {
                        for (int t = 1; t <= 4; ++t) {
                            float tt = Math.max(0.0f, ts - (float)t * 0.035f);
                            int tx = (int)(p.x0 + p.vx * tt);
                            int ty = (int)(p.y0 + p.vy * tt + 0.5f * p.grav * tt * tt);
                            g.fill(tx, ty, tx + 1, ty + 1, Gfx.argb(fade * (0.55f - (float)t * 0.11f), p.color));
                        }
                    }
                    int ix = (int)x;
                    int iy = (int)y;
                    g.fill(ix, iy, ix + 2, iy + 2, Gfx.argb(fade, p.color));
                    if (!(k2 < 0.15f)) continue block7;
                    g.fill(ix, iy, ix + 1, iy + 1, Gfx.argb(1.0f, 0xFFFFFF));
                    break;
                }
                case 1: {
                    float fade;
                    float sway = (float)Math.sin(p.phase + ts * 4.0f) * 9.0f;
                    int ix = (int)(x + sway);
                    int iy = (int)y;
                    float f = fade = k2 > 0.85f ? (1.0f - k2) / 0.15f : 1.0f;
                    if (Math.sin(p.phase + ts * 11.0f) > 0.0) {
                        g.fill(ix, iy, ix + 3, iy + 2, Gfx.argb(fade, p.color));
                        break;
                    }
                    g.fill(ix, iy, ix + 2, iy + 3, Gfx.argb(fade, Gfx.shade(p.color, -25)));
                    break;
                }
                case 2: {
                    float sway = (float)Math.sin(p.phase + ts * 3.0f) * 6.0f;
                    float fade = k2 > 0.9f ? (1.0f - k2) / 0.1f : 1.0f;
                    float sc = 0.8f + 0.5f * (float)Math.abs(Math.sin(p.phase + ts * 5.0f));
                    Gfx.text(g, font, "$", (int)(x + sway), (int)y, sc, p.color, fade, true);
                    break;
                }
                default: {
                    float tw = (float)Math.sin(Math.PI * (double)k2);
                    int ix = (int)x;
                    int iy = (int)y;
                    int col = Gfx.argb(tw, p.color);
                    g.fill(ix, iy, ix + 1, iy + 1, col);
                    if (!(p.size > 1.0f) || !(tw > 0.3f)) continue block7;
                    int arm = Gfx.argb(tw * 0.6f, p.color);
                    g.fill(ix - 1, iy, ix, iy + 1, arm);
                    g.fill(ix + 1, iy, ix + 2, iy + 1, arm);
                    g.fill(ix, iy - 1, ix + 1, iy, arm);
                    g.fill(ix, iy + 1, ix + 1, iy + 2, arm);
                }
            }
        }
        if (flashAt >= 0L) {
            long age = now - flashAt;
            if (age > 320L) {
                flashAt = -1L;
            } else {
                k = 1.0f - (float)age / 320.0f;
                g.fill(0, 0, w, h, Gfx.argb((float)c.fxFlashStrength / 100.0f * k * k, 0xFFFFFF));
            }
        }
    }

    private static void line(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int core, int glow) {
        int n = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (n == 0) {
            n = 1;
        }
        for (int i = 0; i <= n; ++i) {
            int x = x1 + (x2 - x1) * i / n;
            int y = y1 + (y2 - y1) * i / n;
            g.fill(x - 1, y, x + 2, y + 1, glow);
            g.fill(x, y, x + 1, y + 1, core);
        }
    }

    static {
        mainColor = 16766720;
    }

    private static final class P {
        float x0;
        float y0;
        float vx;
        float vy;
        float grav;
        float size;
        float phase;
        long born;
        int life;
        int color;
        int kind;
        boolean trail;

        private P() {
        }
    }

    private static final class Burst {
        long start;
        float x;
        float y;
        float sx;
        int color;
        String shape;
        boolean exploded;

        private Burst() {
        }
    }
}

