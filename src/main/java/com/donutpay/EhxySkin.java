/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.Identifier
 *  net.minecraft.world.entity.player.PlayerSkin
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

public final class EhxySkin {
    private static final Identifier PATH = Identifier.fromNamespaceAndPath((String)"donutpay", (String)"textures/skin/ehxy.png");
    private static final Identifier ID = Identifier.fromNamespaceAndPath((String)"donutpay", (String)"skin/ehxy");
    private static final Map<Object, Object> CACHE = Collections.synchronizedMap(new WeakHashMap());
    private static final Object NONE = new Object();
    private static boolean failedOnce = false;

    private EhxySkin() {
    }

    public static PlayerSkin apply(PlayerSkin orig) {
        if (orig == null || !DonutPayConfig.get().trollEhxy || failedOnce) {
            return null;
        }
        Object cached = CACHE.get(orig);
        if (cached != null) {
            return cached == NONE ? null : (PlayerSkin)cached;
        }
        try {
            Object swapped = EhxySkin.swapTop(orig);
            CACHE.put(orig, swapped == null ? NONE : swapped);
            return (PlayerSkin)swapped;
        }
        catch (Throwable t) {
            failedOnce = true;
            System.err.println("[Ehxy's DonutSMP Mod] Ehxy Mode could not change skins in this version: " + String.valueOf(t));
            return null;
        }
    }

    private static Object swapTop(Object skin) throws Exception {
        Class<?> k = skin.getClass();
        if (!k.isRecord()) {
            return null;
        }
        RecordComponent[] rc = k.getRecordComponents();
        Class[] types = new Class[rc.length];
        Object[] args = new Object[rc.length];
        for (int i = 0; i < rc.length; ++i) {
            types[i] = rc[i].getType();
            Method acc = rc[i].getAccessor();
            acc.setAccessible(true);
            args[i] = acc.invoke(skin, new Object[0]);
        }
        Object first = EhxySkin.swapValue(args[0]);
        if (first == null) {
            return null;
        }
        args[0] = first;
        Constructor<?> ctor = k.getDeclaredConstructor(types);
        ctor.setAccessible(true);
        return ctor.newInstance(args);
    }

    private static Object swapValue(Object v) throws Exception {
        if (v instanceof Identifier) {
            return PATH;
        }
        if (v == null || !v.getClass().isRecord()) {
            return null;
        }
        Class<?> k = v.getClass();
        RecordComponent[] rc = k.getRecordComponents();
        int idCount = 0;
        for (RecordComponent r : rc) {
            if (r.getType() != Identifier.class) continue;
            ++idCount;
        }
        if (idCount == 0) {
            return null;
        }
        Class[] types = new Class[rc.length];
        Object[] args = new Object[rc.length];
        int seen = 0;
        for (int i = 0; i < rc.length; ++i) {
            types[i] = rc[i].getType();
            Method acc = rc[i].getAccessor();
            acc.setAccessible(true);
            args[i] = acc.invoke(v, new Object[0]);
            if (types[i] != Identifier.class) continue;
            args[i] = idCount >= 2 && seen == 0 ? ID : PATH;
            ++seen;
        }
        Constructor<?> ctor = k.getDeclaredConstructor(types);
        ctor.setAccessible(true);
        return ctor.newInstance(args);
    }
}

