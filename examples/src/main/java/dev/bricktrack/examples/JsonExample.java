package dev.bricktrack.examples;

import dev.bricktrack.ApiResponse;
import dev.bricktrack.BrickTrackClient;
import dev.bricktrack.params.SearchSetsParams;

/** Run with BRICKTRACK_API_KEY set. */
public final class JsonExample {
  private JsonExample() {}

  public static void main(String[] args) throws Exception {
    BrickTrackClient client = BrickTrackClient.fromEnv();
    ApiResponse response = client.searchSets(SearchSetsParams.builder().query("millennium falcon").build());
    System.out.println(response.json().toPrettyString());
  }
}
