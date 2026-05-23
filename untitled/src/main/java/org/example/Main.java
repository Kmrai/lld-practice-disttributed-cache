package org.example;

import org.example.cache.CacheBrain;
import org.example.model.User;
import org.example.policy.EvictionPolicy;
import org.example.policy.LRUEvictionPolicy;
import org.example.storage.CacheStorage;
import org.example.storage.InMemoryStorageImpl;

public class Main {
    public static void main(String[] args) {
       /* CacheConfig config = new CacheConfig.Builder()
                .capacity(500)
                .ttlMs(60_000)   // 1 minute default TTL
                .priority(0)
                .build();*/

        CacheStorage<String, User> storage = InMemoryStorageImpl.getInstance();
        EvictionPolicy<String> policy = new LRUEvictionPolicy<>();
        CacheBrain<String, User> cache = new CacheBrain<>(storage, policy);

        User userObj = new User("42", "Alice");
        User adminObj = new User("1", "Admin");

// Standard put — uses default TTL from config
        cache.put("user:42", userObj);

// Custom TTL per entry — 5 minutes for this hot item
        cache.put("user:1", adminObj, 300_000, 10);

// get transparently handles TTL expiry
        User u = cache.get("user:42");

        System.out.println(u.getName()); // Alice
    }
}