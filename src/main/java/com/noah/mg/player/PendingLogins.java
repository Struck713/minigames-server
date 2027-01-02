package com.noah.mg.player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** What was read for a player who is logging in, held until they join. */
public class PendingLogins<T> {

    private record Entry<T>(T value, long expiresAt) { }

    private final Map<UUID, Entry<T>> entries = new ConcurrentHashMap<>();
    private final long lifetimeMillis;

    public PendingLogins(long lifetimeMillis) {
        this.lifetimeMillis = lifetimeMillis;
    }

    public void put(UUID uuid, T value, long now) {
        // Clears out logins that never got as far as joining.
        this.entries.values().removeIf(entry -> entry.expiresAt() <= now);
        this.entries.put(uuid, new Entry<>(value, now + this.lifetimeMillis));
    }

    /** @return the value, once, or {@code null} if there is none or it has expired. */
    public T take(UUID uuid, long now) {
        Entry<T> entry = this.entries.remove(uuid);
        return entry == null || entry.expiresAt() <= now ? null : entry.value();
    }

    public void discard(UUID uuid) {
        this.entries.remove(uuid);
    }

}
