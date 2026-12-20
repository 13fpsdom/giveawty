/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.PlayerFaceExtractor
 *  net.minecraft.client.multiplayer.ClientPacketListener
 *  net.minecraft.client.multiplayer.PlayerInfo
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.world.entity.player.PlayerSkin
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;

final class Face {
    private static final Map<String, int[]> WEB = new ConcurrentHashMap<String, int[]>();
    private static final Set<String> REQUESTED = ConcurrentHashMap.newKeySet();
    private static final int[] DEFAULT = Face.defaultFace();

    private Face() {
    }

    static void draw(GuiGraphicsExtractor g, String name, int x, int y, int size) {
        PlayerSkin skin = Face.vanillaSkin(name);
        if (skin != null) {
            PlayerFaceExtractor.extractRenderState((GuiGraphicsExtractor)g, (PlayerSkin)skin, (int)x, (int)y, (int)size);
            return;
        }
        int[] px = WEB.get(name.toLowerCase());
        Face.drawPixels(g, px != null ? px : DEFAULT, x, y, size);
    }

    static void prefetch(String name) {
        if (!DonutPayConfig.get().webSkins) {
            return;
        }
        if (name.startsWith(".") || name.equals("ExamplePlayer")) {
            return;
        }
        String key = name.toLowerCase();
        if (!REQUESTED.add(key)) {
            return;
        }
        Thread t = new Thread(() -> Face.download(name, key), "DonutPay-skin");
        t.setDaemon(true);
        t.start();
    }

    private static void download(String name, String key) {
        try {
            String url = "https://minotar.net/skin/" + URLEncoder.encode(name, StandardCharsets.UTF_8) + ".png";
            HttpURLConnection c = (HttpURLConnection)URI.create(url).toURL().openConnection();
            c.setConnectTimeout(4000);
            c.setReadTimeout(4000);
            c.setRequestProperty("User-Agent", "EhxysDonutSMPMod");
            try (InputStream in = c.getInputStream();){
                BufferedImage img = ImageIO.read(in);
                if (img == null || img.getWidth() < 48 || img.getHeight() < 16) {
                    return;
                }
                int[] out = new int[64];
                for (int py = 0; py < 8; ++py) {
                    for (int px = 0; px < 8; ++px) {
                        int base = img.getRGB(8 + px, 8 + py) | 0xFF000000;
                        int hat = img.getRGB(40 + px, 8 + py);
                        out[py * 8 + px] = hat >>> 24 > 127 ? hat | 0xFF000000 : base;
                    }
                }
                WEB.put(key, out);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void drawPixels(GuiGraphicsExtractor g, int[] px, int x, int y, int size) {
        for (int j = 0; j < 8; ++j) {
            for (int i = 0; i < 8; ++i) {
                g.fill(x + i * size / 8, y + j * size / 8, x + (i + 1) * size / 8, y + (j + 1) * size / 8, px[j * 8 + i]);
            }
        }
    }

    private static PlayerSkin vanillaSkin(String name) {
        try {
            Minecraft mc = Minecraft.getInstance();
            ClientPacketListener conn = mc.getConnection();
            if (conn != null) {
                PlayerInfo info = conn.getPlayerInfo(name);
                if (info == null && name.startsWith(".")) {
                    info = conn.getPlayerInfo(name.substring(1));
                }
                if (info == null) {
                    for (PlayerInfo pi : conn.getOnlinePlayers()) {
                        if (!pi.getProfile().name().equalsIgnoreCase(name)) continue;
                        info = pi;
                        break;
                    }
                }
                if (info != null) {
                    return info.getSkin();
                }
            }
            if (mc.level != null) {
                for (AbstractClientPlayer p : mc.level.players()) {
                    if (!p.getName().getString().equalsIgnoreCase(name)) continue;
                    return p.getSkin();
                }
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return null;
    }

    private static int[] defaultFace() {
        int i;
        int[] f = new int[64];
        int hair = -11914462;
        int skin = -3564940;
        int dark = -7644612;
        for (i = 0; i < 64; ++i) {
            f[i] = i < 16 ? hair : skin;
        }
        f[16] = hair;
        f[23] = hair;
        f[33] = -1;
        f[34] = -12890208;
        f[37] = -12890208;
        f[38] = -1;
        for (i = 2; i <= 5; ++i) {
            f[48 + i] = dark;
        }
        return f;
    }
}

