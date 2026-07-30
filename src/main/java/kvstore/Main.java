package kvstore;

public class Main {
    public static void main(String[] args) throws Exception {
        KVServer server = new KVServer(7379);
        server.start();
    }
}