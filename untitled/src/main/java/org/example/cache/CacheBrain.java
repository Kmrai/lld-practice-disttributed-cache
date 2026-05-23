package org.example.cache;

import org.example.policy.EvictionPolicy;
import org.example.storage.CacheStorage;

import java.util.concurrent.atomic.AtomicInteger;

public class CacheBrain<K, V> {

    private final CacheStorage<K, V> storage;
    private final EvictionPolicy<K> policy;
    private final AtomicInteger size = new AtomicInteger(0);

    public CacheBrain(CacheStorage<K, V> storage,
                      EvictionPolicy<K> policy) {
        this.storage = storage;
        this.policy = policy;
    }

    public V get(K key) {
        if (!storage.containsKey(key)) return null;

        boolean valid = policy.onAccess(key);
        if (!valid) {
            // TTL expired — lazy eviction on access
            remove(key);
            return null;
        }
        return storage.get(key);
    }

    public void put(K key, V value) {
        put(key, value, -1,0);
    }

    public void put(K key, V value, long ttlMs, int priority) {
        if (storage.containsKey(key)) {
            storage.put(key, value);
            policy.onRemove(key);                      // re-register metadata
            policy.onInsert(key, ttlMs, priority);
            return;
        }
        if (size.get() >= 5) {
            K victim = policy.evict();
            if (victim != null) {
                storage.remove(victim);
                policy.onRemove(victim);
                size.decrementAndGet();
            }
        }
        storage.put(key, value);
        policy.onInsert(key, ttlMs, priority);
        size.incrementAndGet();
    }

    public void remove(K key) {
        if (storage.containsKey(key)) {
            storage.remove(key);
            policy.onRemove(key);
            size.decrementAndGet();
        }
    }

    public int size() { return size.get(); }
}