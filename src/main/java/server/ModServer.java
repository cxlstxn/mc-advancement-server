package server;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;

public class ModServer extends WebSocketServer {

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
                    System.out.println(message);
                    broadcast(packet.toJson());
                }
                case PacketType.QUEUE_REQUEST -> {
                    System.out.println(message);
                }
                default -> {
                    System.out.println("Unsupported Packet Type");
                }
            }
        } catch (com.google.gson.JsonParseException e) {
            System.err.println("Invalid packet received");
        }
    }

    @Override
    public void onClose(WebSocket conn, int code,
                        String reason, boolean remote) {
        System.out.println("Client disconnected!");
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