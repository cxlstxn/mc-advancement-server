package server;

import com.google.gson.JsonObject;
import org.java_websocket.WebSocket;

import java.util.*;

public class ServerQueue {
    private static final Queue<Client> clientQueue = new ArrayDeque<>();

    public static void addToQueue(WebSocket conn, JsonObject data) {
        if (!data.has("username")) {
            System.err.println("Queue request missing username");
            return;
        }

        String username = data.get("username").getAsString();

        boolean alreadyQueued = clientQueue.stream()
                .anyMatch(c -> c.connection == conn || c.username.equals(username));

        if (alreadyQueued) {
            System.out.println(username + " is already in the queue");
            return;
        }

        if (AdvancementGame.getSession(conn) != null) {
            System.out.println(username + " is already in a game");
            return;
        }

        clientQueue.offer(new Client(conn, username));
        System.out.println("Queue: " + clientQueue.size());
        queuePlayersIfEnough();
    }

    public static void removeFromQueue(WebSocket conn) {
        clientQueue.removeIf(client -> client.connection == conn);
    }

    private static void queuePlayersIfEnough() {
        while (clientQueue.size() >= 2) {
            Client clientA = clientQueue.poll();
            Client clientB = clientQueue.poll();
            System.out.println("clients queued");
            System.out.println("queue size:" + clientQueue.size());

            AdvancementGame.loadClients(clientA, clientB);
        }
    }
}
