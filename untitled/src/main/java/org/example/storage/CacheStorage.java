package org.example.storage;

public interface CacheStorage<k, v> {
     public void put(k key, v value);
     public v get(k key);
     public void remove(k key);
     public boolean containsKey(k key);
}
