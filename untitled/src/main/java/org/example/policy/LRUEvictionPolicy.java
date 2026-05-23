package org.example.policy;

import org.example.model.CacheEntry;
import org.example.model.DoublyLinkedList;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LRUEvictionPolicy<K> implements EvictionPolicy<K> {

    private final Map<K, CacheEntry<K>> entryMap = new ConcurrentHashMap<>();
    private final DoublyLinkedList<K> lruOrder = new DoublyLinkedList<>();
    private final Map<K, DoublyLinkedList.Node<K>> nodeMap = new ConcurrentHashMap<>();

    @Override
    public boolean onAccess(K key) {
        CacheEntry<K> entry = entryMap.get(key);
        if (entry == null) return false;

        if (entry.isExpired()) return false;  // signal CacheBrain to evict

        entry.onAccess();
        DoublyLinkedList.Node<K> node = nodeMap.get(key);
        lruOrder.detach(node);
        lruOrder.addLast(node);
        return true;
    }

    @Override
    public void onInsert(K key, long ttlMs, int priority) {
        CacheEntry<K> entry = new CacheEntry<>(key, ttlMs, priority);
        entryMap.put(key, entry);
        DoublyLinkedList.Node<K> node = new DoublyLinkedList.Node<>(key);
        lruOrder.addLast(node);
        nodeMap.put(key, node);
    }

    @Override
    public K evict() {
        // Skip expired entries first (lazy TTL cleanup on eviction path)
        DoublyLinkedList.Node<K> candidate = lruOrder.getFirstKey() != null ? nodeMap.get(lruOrder.getFirstKey()) : null;
        while (candidate != null) {
            CacheEntry<K> entry = entryMap.get(candidate.key);
            if (entry != null && entry.isExpired()) {
                // expired entries evict immediately regardless of LRU order
                return candidate.key;
            }
            candidate = candidate.next;
            break; // For non-expired, head of list is LRU — evict it
        }
        return lruOrder.getFirstKey();
    }

    @Override
    public void onRemove(K key) {
        entryMap.remove(key);
        DoublyLinkedList.Node<K> node = nodeMap.remove(key);
        if (node != null) lruOrder.detach(node);
    }

    // Exposes metadata for monitoring/debugging — policy is the single source of truth
    public CacheEntry<K> getEntryMetadata(K key) {
        return entryMap.get(key);
    }
}