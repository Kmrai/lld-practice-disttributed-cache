package org.example.policy;

public interface EvictionPolicy<K> {

    /**
     * Called on every successful get. Updates internal metadata.
     * Returns false if the entry is expired — CacheBrain must then evict it.
     */
    boolean onAccess(K key);

    /**
     * Called on every put. Registers the entry with metadata.
     */
    void onInsert(K key, long ttlMs, int priority);

    /**
     * Called when CacheBrain needs to make room. Returns the best
     * candidate to remove. Must not remove it — CacheBrain drives removal.
     */
    K evict();

    /**
     * Called by CacheBrain after it removes a key from storage,
     * so the policy can clean up its own internal state.
     */
    void onRemove(K key);
}