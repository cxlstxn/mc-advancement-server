package server;

import org.java_websocket.WebSocket;

public class Client {
    public final WebSocket connection;
    public final String username;

    public Client(WebSocket connection, String username) {
        this.connection = connection;
        this.username = username;
    }
}