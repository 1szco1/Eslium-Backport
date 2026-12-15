package net.solmey.eslium.util;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.resources.sounds.SoundInstance;

/** Drops a sound that was already played at the same place with the same parameters a moment ago. */
public final class DoubleSuppressor {
    private static final long WINDOW_MS = 50L;
    private static final Map<String, Long> RECENT = new HashMap<>();

    private DoubleSuppressor() {}

    public static boolean isDuplicate(SoundInstance sound) {
        try {
            long now = System.currentTimeMillis();
            if (RECENT.size() > 256) RECENT.values().removeIf(t -> now - t > WINDOW_MS);
            String key = sound.getIdentifier() + "|" + sound.getSource() + "|"
                    + Math.round(sound.getX() * 4) + "|" + Math.round(sound.getY() * 4) + "|" + Math.round(sound.getZ() * 4)
                    + "|" + sound.getVolume() + "|" + sound.getPitch();
            Long last = RECENT.put(key, now);
            return last != null && now - last <= WINDOW_MS;
        } catch (Throwable ignored) {
            // shortcut: unresolved sounds have no stable key yet, never suppress
            return false;
        }
    }
}
