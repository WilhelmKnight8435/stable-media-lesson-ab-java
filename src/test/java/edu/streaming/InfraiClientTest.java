package edu.streaming;

import java.io.IOException;

public final class InfraiClientTest {
    public static void main(String[] args) throws Exception {
        InfraiClient.validateResponse(200, "{\"ok\": true, \"data\": {\"ok\": false}}");
        reject(200, "{\"ok\" : false}");
        reject(200, "{\"ok\":\n false}");
        reject(400, "{\"ok\":true}");
        reject(503, "{\"ok\":true}");
        reject(200, "{\"data\": {\"ok\":true}}");
        reject(200, "{\"ok\":\"true\"}");
        reject(200, "not JSON");
        reject(200, "[]");
        System.out.println("response envelope tests passed");
    }

    private static void reject(int status, String body) throws Exception {
        try {
            InfraiClient.validateResponse(status, body);
        } catch (IOException expected) {
            return;
        }
        throw new AssertionError("Accepted invalid response: " + status + " " + body);
    }
}
