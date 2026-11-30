package dev.bricktrack.examples;

import dev.bricktrack.ApiResponse;
import dev.bricktrack.BrickTrackApiException;
import dev.bricktrack.BrickTrackClient;
import java.util.Map;

/** Run with BRICKTRACK_API_KEY set. */
public final class RequestExample {
  private RequestExample() {}

  public static void main(String[] args) throws Exception {
    BrickTrackClient client = BrickTrackClient.fromEnv();
    try {
      ApiResponse response = client.request("GET", "/account", Map.of());
      System.out.println(response.text());
    } catch (BrickTrackApiException e) {
      System.err.println("HTTP " + e.status() + ": " + e.getMessage());
    }
  }
}
