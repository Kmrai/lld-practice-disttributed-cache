package org.example.model;

public class CacheEntry<K>{
    public final K key;
    public final long insertedAtMs;
    public final long ttlMs;          // -1 = no expiry
    public volatile long lastAccessedMs;
    public volatile long accessCount;
    public final int priority;        // higher = evict last

    public CacheEntry(K key, long ttlMs, int priority) {
        this.key = key;
        this.ttlMs = ttlMs;
        this.priority = priority;
        this.insertedAtMs = System.currentTimeMillis();
        this.lastAccessedMs = this.insertedAtMs;
        this.accessCount = 0;
    }

    public boolean isExpired(){
        return  ttlMs > 0 && System.currentTimeMillis() - insertedAtMs > ttlMs;
    }

    public void onAccess(){
        lastAccessedMs = System.currentTimeMillis();
        accessCount++;
    }

}
