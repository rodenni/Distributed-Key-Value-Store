package kvstore;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class KVStore {

    private final Map<String, String> store = new ConcurrentHashMap<>();

    // Stores expiry timestamps — key → time it expires (in milliseconds)
    private final Map<String, Long> expiryMap = new ConcurrentHashMap<>();

    // SET with no expiry (keeps the original behavior)
    public void set(String key, String value) {
        store.put(key, value);
        expiryMap.remove(key); // clear any old TTL if key is being overwritten
    }

    // SET with TTL — ttlSeconds is how long until the key expires
    public void set(String key, String value, int ttlSeconds) {
        store.put(key, value);
        long expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000L);
        expiryMap.put(key, expiryTime);
    }

    // GET — returns null if the key doesn't exist OR if it has expired
    public String get(String key) {
        if (isExpired(key)) {
            delete(key); // clean it up
            return null;
        }
        return store.get(key);
    }

    // DELETE — removes the key from both maps
    public void delete(String key) {
        store.remove(key);
        expiryMap.remove(key);
    }

    // Helper — checks if a key is past its expiry time
    private boolean isExpired(String key) {
        if (!expiryMap.containsKey(key)) {
            return false; // no TTL set, never expires
        }
        return System.currentTimeMillis() > expiryMap.get(key);
    }
}