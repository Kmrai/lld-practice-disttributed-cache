package org.example.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStorageImpl<K,V> implements CacheStorage<K,V> {
    Map<K,V> mp;
    public static volatile InMemoryStorageImpl<?,?> instance;

    private InMemoryStorageImpl(){
        mp = new ConcurrentHashMap<>();
    }

    public static<K,V> InMemoryStorageImpl<K,V> getInstance(){
        if(instance == null){
            synchronized (InMemoryStorageImpl.class){
                if(instance == null){
                    instance = new InMemoryStorageImpl<>();
                }
            }
        }
        return (InMemoryStorageImpl<K,V>)instance;
    }

    @Override
    public void put(K key, V value) {
        mp.put(key, value);
    }

    @Override
    public V get(K key) {
        return mp.get(key);
    }

    @Override
    public void remove(K Key) {
        mp.remove(Key);
    }

    @Override
    public boolean containsKey(K Key) {
        return mp.containsKey(Key);
    }
}