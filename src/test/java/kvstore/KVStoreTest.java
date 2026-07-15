package test.java.kvstore;
import kvstore.KVStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



import static org.junit.jupiter.api.Assertions.*;

public class KVStoreTest {

    private KVStore store;

    // Runs before every single test — gives each test a fresh empty store
    @BeforeEach
    void setup() {
        store = new KVStore();
    }

    @Test
    void testSetAndGet() {
        store.set("name", "Alice");
        assertEquals("Alice", store.get("name"));
    }

    @Test
    void testGetMissingKeyReturnsNull() {
        assertNull(store.get("ghost"));
    }

    @Test
    void testDelete() {
        store.set("name", "Alice");
        store.delete("name");
        assertNull(store.get("name"));
    }

    @Test
    void testOverwriteKey() {
        store.set("name", "Alice");
        store.set("name", "Bob");
        assertEquals("Bob", store.get("name"));
    }

    @Test
    void testTTLKeyExpiresAfterDelay() throws InterruptedException {
        store.set("session", "abc123", 1); // expires in 1 second
        assertEquals("abc123", store.get("session")); // still there immediately
        Thread.sleep(1500); // wait 1.5 seconds
        assertNull(store.get("session")); // should be gone now
    }

    @Test
    void testTTLKeyStillAliveBeforeExpiry() throws InterruptedException {
        store.set("token", "xyz", 5); // expires in 5 seconds
        Thread.sleep(500); // wait only half a second
        assertEquals("xyz", store.get("token")); // should still be there
    }

    @Test
    void testSetOverwriteRemovesTTL() throws InterruptedException {
        store.set("key", "value", 1); // set with TTL
        store.set("key", "newvalue");  // overwrite with no TTL
        Thread.sleep(1500);            // wait for original TTL to pass
        assertEquals("newvalue", store.get("key")); // should still be here
    }
}