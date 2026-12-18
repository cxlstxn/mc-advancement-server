package server;

import com.google.gson.JsonObject;
import org.java_websocket.WebSocket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AdvancementGame {

    private static final Map<WebSocket, GameSession> sessions =
            new ConcurrentHashMap<>();

    public static void loadClients(Client clientA, Client clientB) {
        GameSession session = new GameSession(clientA, clientB);

        sessions.put(clientA.connection, session);
        sessions.put(clientB.connection, session);

        session.broadcast(Packet.create(
                PacketType.GAME_QUEUED,
                Map.of(
                        "sessionId", session.sessionId.toString(),
                        "playerA", clientA.username,
                        "playerB", clientB.username,
                        "seed", session.seed
                )
        ));

        System.out.println("Created session: " + session.sessionId);
    }

    public static GameSession getSession(WebSocket conn) {
        return sessions.get(conn);
    }

    public static void removeSession(WebSocket conn) {
        GameSession session = sessions.get(conn);
        if (session == null) return;
        sessions.remove(session.clientA.connection, session);
        sessions.remove(session.clientB.connection, session);
    }

    public static void handleDisconnect(WebSocket conn) {
        GameSession session = sessions.get(conn);
        if (session == null) return;

        Client winner = (session.clientA.connection == conn) ? session.clientB : session.clientA;

        if (winner.connection.isOpen()) {
            winner.connection.send(Packet.create(
                    PacketType.GAME_END,
                    Map.of("username", winner.username)
            ).toJson());
        }

        removeSession(conn);
    }

    public static void startGame(GameSession session) {
        String id = session.advancement.get("id").getAsString();
        String title = session.advancement.get("title").getAsString();
        String description = session.advancement.get("description").getAsString();

        session.broadcast(Packet.create(
                PacketType.GAME_START,
                    Map.of("id", id,
                            "title", title,
                            "description", description
                    )
        ));
    }

    public static void EndGame(WebSocket conn, GameSession session) {
        String username = session.getClient(conn).username;
        session.broadcast(Packet.create(
                PacketType.GAME_END,
                Map.of("username", username)
        ));
        removeSession(conn);
    }
}