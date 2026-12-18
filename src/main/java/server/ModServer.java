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
                case PacketType.QUEUE_REQUEST -> {
                    ServerQueue.addToQueue(conn, packet.data());
                }
                case PacketType.WORLD_LOADED -> {
                    System.out.println("loaded");
                    GameSession session = AdvancementGame.getSession(conn);
                    if (session == null) return;
                    synchronized (session) {
                        if (session.clientA.connection == conn) {
                            session.clientALoaded = true;
                        } else if (session.clientB.connection == conn) {
                            session.clientBLoaded = true;
                        }
                        if (session.clientALoaded && session.clientBLoaded) {
                            AdvancementGame.startGame(session);
                        }
                    }
                }
                case PacketType.GAME_END -> {
                    GameSession session = AdvancementGame.getSession(conn);
                    AdvancementGame.EndGame(conn, session);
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
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        ServerQueue.removeFromQueue(conn);
        AdvancementGame.handleDisconnect(conn);
        System.out.println("Client disconnected");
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