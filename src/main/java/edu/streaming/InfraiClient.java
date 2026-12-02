package edu.streaming;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

public final class InfraiClient {
    public static final String BASE_URL = "https://api.infrai.cc";
    public static final String API_BASE_URL = "https://api.infrai.cc/v1";
    private final HttpClient http = HttpClient.newHttpClient();
    private final String key;

    public InfraiClient(String key) { this.key = key; }

    public String getFlagValue(String flagKey, String defaultValue) throws IOException, InterruptedException {
        String url = API_BASE_URL + "/flags/get_value/" + encode(flagKey) + "?default=" + encode(defaultValue);
        return get(url);
    }

    public String getUser(String userId) throws IOException, InterruptedException {
        return get(API_BASE_URL + "/auth/user/get/" + encode(userId));
    }

    private String get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Authorization", "Bearer " + key)
                .header("Accept", "application/json")
                .method("GET", HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        for (int attempt = 0; response.statusCode() == 429 && attempt < 3; attempt++) {
            long wait = Math.min(4000L, 500L * (1L << attempt));
            String retryAfter = response.headers().firstValue("Retry-After").orElse("");
            if (!retryAfter.isBlank()) try { wait = Long.parseLong(retryAfter) * 1000L; } catch (NumberFormatException ignored) { }
            Thread.sleep(wait);
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        }
        String body = response.body();
        validateResponse(response.statusCode(), body);
        return body;
    }

    static void validateResponse(int status, String body) throws IOException {
        final JsonObject envelope;
        try {
            JsonElement parsed = JsonParser.parseString(body);
            if (!parsed.isJsonObject()) throw new JsonParseException("Expected an object");
            envelope = parsed.getAsJsonObject();
        } catch (JsonParseException e) {
            throw new IOException("Invalid Infrai JSON envelope (HTTP " + status + ")", e);
        }
        JsonElement ok = envelope.get("ok");
        if (ok == null || !ok.isJsonPrimitive() || !ok.getAsJsonPrimitive().isBoolean()) {
            throw new IOException("Infrai envelope requires a boolean ok (HTTP " + status + ")");
        }
        if (!ok.getAsBoolean()) {
            throw new IOException("Infrai request rejected: " + body);
        }
        if (status < 200 || status >= 300) throw new IOException("Infrai transport failure: " + status);
    }

    private static String encode(String value) { return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8); }
}
