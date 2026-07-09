package kvstore;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        KVStore store = new KVStore();

        // Regular key — no TTL
        store.set("name", "Alice");

        // Key that expires after 2 seconds
        store.set("session", "abc123", 2);

        System.out.println("Immediately after setting:");
        System.out.println("  name    → " + store.get("name"));      // Alice
        System.out.println("  session → " + store.get("session"));   // abc123

        // Wait 3 seconds
        System.out.println("\nWaiting 3 seconds...");
        Thread.sleep(3000);

        System.out.println("\nAfter 3 seconds:");
        System.out.println("  name    → " + store.get("name"));      // Alice (no TTL, still here)
        System.out.println("  session → " + store.get("session"));   // null (expired!)
    }
}