package kvstore;

import java.io.*;
import java.net.*;

public class KVServer {
    private final int port;
    private final KVStore store;

    public KVServer(int port) {
        this.port = port;
        this.store = new KVStore();
    }

    public void start() throws IOException {
        // ServerSocket listens for incoming client connections on a port
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("KVStore server started on port " + port);

        //Keep accepting new clients forever
        while (true) {
            Socket clientSocket = serverSocket.accept(); // blocks until a client accepts

            // Handle each client in a separate thread so multiple clients can connect at once
            Thread clientThread = new Thread(() -> handleClient(clientSocket));
            clientThread.start();
    }
}

private void handleClient(Socket clientSocket) {
    try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
         PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
        String line;
        // Keep reading commands from this client until they disconnect
        while ((line = in.readLine()) != null) {
            String response = processCommand(line.trim());
            out.println(response);
        }
    } catch (IOException e) {
        System.out.println("Client disconnected");
    } finally {
        try {
            clientSocket.close();
        } catch (IOException ignored) {}
    }
}

private String processCommand(String input) {
    //Split the command into parts e.g "SET name Alice" - [SET, name, alice]
    String[] parts = input.split(" ");
    if (parts.length == 0) return "ERROR empty command";

    String command = parts[0].toUpperCase();

    switch (command) {
        case "SET":
            if (parts.length < 3) return "ERROR usage: SET <key> <value> <TTL>";

            if (parts.length == 4) {
                try {
                    int ttl = Integer.parseInt(parts[3]);
                    store.set(parts[1], parts[2], ttl);
                    return "OK (expires in " + ttl + "s)";
                } catch (NumberFormatException e) {
                    return "ERROR TTL must be a number";
                }
            }

            store.set(parts[1], parts[2]);
            return "OK";

        case "GET":
            if (parts.length < 2) return "ERROR usage: GET <key>";
            String value = store.get(parts[1]);
            return value != null ? value : "NULL";

        case "DELETE":
            if (parts.length < 2) return "ERROR usage: DELETE <key>";
            store.delete(parts[1]);
            return "OK";
        
        default:
            return "ERROR unknown command: " + command;
    }
 }
}


