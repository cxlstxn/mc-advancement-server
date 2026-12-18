package server;

import com.google.gson.JsonObject;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.*;

public class ModServer extends WebSocketServer {

    private final Map<WebSocket, String> clientQueue =
            Collections.synchronizedMap(new LinkedHashMap<>());

    public ModServer(int port) {
        super(new InetSocketAddress("127.0.0.1", port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("Client connected!");
        conn.send("Welcome to the server!");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        try {
            Packet packet = Packet.fromJson(message);

            if (packet == null || packet.type() == null || packet.data() == null) {
                return;
            }

            switch(packet.type()) {
                case PacketType.CHAT_MESSAGE -> {
                    System.out.println(packet);
                    broadcast(packet.toJson());
                }
                case PacketType.QUEUE_REQUEST -> addToQueue(conn, packet.data());

                default -> {
                    System.out.println("Unsupported Packet Type");
                }
            }
        } catch (com.google.gson.JsonParseException e) {
            System.err.println("Invalid packet received");
        }
    }

    private void addToQueue(WebSocket conn, JsonObject data) {
        if (!data.has("username")) {
            System.err.println("Queue request missing username");
            return;
        }

        String username = data.get("username").getAsString();

        if (clientQueue.putIfAbsent(conn, username) == null) {
            System.out.println("Queue: " + clientQueue.values());
        } else {
            System.out.println(username + " is already in the queue");
        }
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        String username = clientQueue.remove(conn);
        System.out.println("Client disconnected: " + username);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
    }

    @Override
    public void onStart() {
        System.out.println("WebSocket server started!");
    }

    public static void main(String[] args) {
        new ModServer(8080).start();
    }
}