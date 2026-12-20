/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.resources.Identifier
 *  net.minecraft.sounds.SoundEvent
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

final class Sounds {
    static final List<Option> OPTIONS = List.of(new Option("levelup", "Level Up", "entity.player.levelup"), new Option("xp", "XP Orb", "entity.experience_orb.pickup"), new Option("bell", "Bell", "block.bell.use"), new Option("chime", "Amethyst Chime", "block.amethyst_block.chime"), new Option("pling", "Pling", "block.note_block.pling"), new Option("bit", "Bit", "block.note_block.bit"), new Option("bell_note", "Note Bell", "block.note_block.bell"), new Option("totem", "Totem", "item.totem.use"), new Option("villager", "Villager Yes", "entity.villager.yes"), new Option("challenge", "Challenge Done", "ui.toast.challenge_complete"), new Option("thunder", "Thunder", "item.trident.thunder"), new Option("twinkle", "Firework Twinkle", "entity.firework_rocket.twinkle"), new Option("ding", "Arrow Ding", "entity.arrow.hit_player"), new Option("beacon", "Beacon", "block.beacon.activate"), new Option("gold", "Gold Clink", "item.armor.equip_gold"), new Option("anvil", "Anvil", "block.anvil.use"), new Option("none", "None", ""));
    private static final Map<String, SoundEvent> CACHE = new HashMap<String, SoundEvent>();
    private static final List<Pending> PENDING = new ArrayList<Pending>();

    private Sounds() {
    }

    static Option byKey(String key) {
        for (Option o : OPTIONS) {
            if (!o.key().equals(key)) continue;
            return o;
        }
        return OPTIONS.get(0);
    }

    static Option step(String key, int dir) {
        int i = OPTIONS.indexOf(Sounds.byKey(key));
        return OPTIONS.get(Math.floorMod(i + dir, OPTIONS.size()));
    }

    static void playPopup() {
        DonutPayConfig c = DonutPayConfig.get();
        long now = System.currentTimeMillis();
        String path = Sounds.byKey(c.soundId).path();
        for (int i = 0; i < Math.max(1, c.soundRepeat); ++i) {
            if (i == 0) {
                Sounds.raw(path, c.soundPitch, (float)c.soundVolume / 100.0f);
                continue;
            }
            PENDING.add(new Pending(now + (long)i * 260L, path, c.soundPitch, (float)c.soundVolume / 100.0f));
        }
        String second = Sounds.byKey(c.soundId2).path();
        if (!second.isEmpty()) {
            PENDING.add(new Pending(now + (long)Math.max(0, c.sound2DelayMs), second, c.soundPitch, (float)c.soundVolume / 100.0f));
        }
    }

    static void playConfirm() {
        Sounds.play(DonutPayConfig.get().confirmSoundId);
    }

    static void play(String key) {
        DonutPayConfig c = DonutPayConfig.get();
        Sounds.raw(Sounds.byKey(key).path(), c.soundPitch, (float)c.soundVolume / 100.0f);
    }

    static void play(String key, float pitch) {
        Sounds.raw(Sounds.byKey(key).path(), pitch, (float)DonutPayConfig.get().soundVolume / 100.0f);
    }

    static void raw(String path, float pitch, float volume) {
        if (path == null || path.isEmpty()) {
            return;
        }
        try {
            SoundEvent ev = CACHE.computeIfAbsent(path, k -> SoundEvent.createVariableRangeEvent((Identifier)Identifier.fromNamespaceAndPath((String)"minecraft", (String)k)));
            Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)ev, (float)pitch, (float)volume));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    static void later(long delayMs, String path, float pitch, float volume) {
        PENDING.add(new Pending(System.currentTimeMillis() + delayMs, path, pitch, volume));
    }

    static void tick() {
        if (PENDING.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            if (now < p.dueMs()) continue;
            it.remove();
            Sounds.raw(p.path(), p.pitch(), p.volume());
        }
    }

    record Option(String key, String label, String path) {
    }

    private record Pending(long dueMs, String path, float pitch, float volume) {
    }
}

