package server;

import com.google.gson.JsonObject;
import org.java_websocket.WebSocket;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class GameSession {
    public final UUID sessionId;
    public final Client clientA;
    public final Client clientB;
    public final JsonObject advancement;
    public final String seed;

    public boolean clientALoaded = false;
    public boolean clientBLoaded = false;

    public GameSession(Client clientA, Client clientB) {
        this.sessionId = UUID.randomUUID();
        this.clientA = clientA;
        this.clientB = clientB;
        this.advancement = AdvancementManager.getRandomAdvancement();
        this.seed = String.valueOf(ThreadLocalRandom.current().nextLong());

    }

    public Client getClient(WebSocket conn) {
        if (clientA.connection == conn) return clientA;
        if (clientB.connection == conn) return clientB;
        return null;
    }


    public void broadcast(Packet packet) {
        clientA.connection.send(packet.toJson());
        clientB.connection.send(packet.toJson());
    }
}
