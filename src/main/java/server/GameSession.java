package server;

import com.google.gson.JsonObject;

import java.util.UUID;

public class GameSession {
    public final UUID sessionId;
    public final Client clientA;
    public final Client clientB;
    public final JsonObject advancement;

    public boolean clientALoaded = false;
    public boolean clientBLoaded = false;

    public GameSession(Client clientA, Client clientB) {
        this.sessionId = UUID.randomUUID();
        this.clientA = clientA;
        this.clientB = clientB;
        this.advancement = AdvancementManager.getRandomAdvancement();
    }

    public void broadcast(Packet packet) {
        clientA.connection.send(packet.toJson());
        clientB.connection.send(packet.toJson());
    }
}
