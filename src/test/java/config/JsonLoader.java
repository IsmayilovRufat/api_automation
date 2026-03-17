package config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class JsonLoader {

    private JsonLoader() {}

    public static String loadJson(String fileName) {
        String path = "/json/" + fileName;
        try (InputStream is = JsonLoader.class.getResourceAsStream(path)) {
            if (is == null) {
                throw new IllegalArgumentException("JSON file not found: " + path);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON file: " + path, e);
        }
    }
}