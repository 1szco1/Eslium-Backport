package net.solmey.eslium.util;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.client.resources.sounds.SoundInstance;

/** Drops a sound that was already played at the same place with the same parameters a moment ago. */
public final class DoubleSuppressor {
    private static final long WINDOW_MS = 50L;
    private static final Long2LongOpenHashMap RECENT = new Long2LongOpenHashMap(64);
    private static long lastCleanup;

    private DoubleSuppressor() {}

    public static boolean isDuplicate(SoundInstance sound) {
        try {
            long now = System.currentTimeMillis();
            if (!RECENT.isEmpty() && now - lastCleanup > WINDOW_MS) {
                lastCleanup = now;
                RECENT.long2LongEntrySet().removeIf(e -> now - e.getLongValue() > WINDOW_MS);
            }
            long key = key(sound);
            long last = RECENT.get(key);
            boolean dup = last != 0L && now - last <= WINDOW_MS;
            if (!dup) RECENT.put(key, now);
            return dup;
        } catch (Throwable ignored) {
            // shortcut: unresolved sounds have no stable key yet, never suppress
            return false;
        }
    }

    private static long key(SoundInstance sound) {
        long h = 1469598103934665603L;
        h = (h ^ System.identityHashCode(sound.getIdentifier())) * 1099511628211L;
        h = (h ^ sound.getSource().ordinal()) * 1099511628211L;
        h = (h ^ Math.round(sound.getX() * 4.0D)) * 1099511628211L;
        h = (h ^ Math.round(sound.getY() * 4.0D)) * 1099511628211L;
        h = (h ^ Math.round(sound.getZ() * 4.0D)) * 1099511628211L;
        h = (h ^ Float.floatToIntBits(sound.getVolume())) * 1099511628211L;
        h = (h ^ Float.floatToIntBits(sound.getPitch())) * 1099511628211L;
        return h == 0L ? 1L : h;
    }
}
