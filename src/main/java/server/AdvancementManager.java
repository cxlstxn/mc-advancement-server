package server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class AdvancementManager {

    private static final JsonArray advancements = loadAdvancements();

    private static JsonArray loadAdvancements() {
        try (InputStreamReader reader = new InputStreamReader(
                Objects.requireNonNull(
                        AdvancementManager.class.getResourceAsStream(
                                "/advancements.json"
                        )
                ), StandardCharsets.UTF_8)) {

            return JsonParser.parseReader(reader).getAsJsonArray();

        } catch (IOException e) {
            throw new RuntimeException("Failed to load advancements", e);
        }
    }

    public static JsonObject getRandomAdvancement() {
        int index = ThreadLocalRandom.current()
                .nextInt(advancements.size());

        return advancements.get(index).getAsJsonObject();
    }
}