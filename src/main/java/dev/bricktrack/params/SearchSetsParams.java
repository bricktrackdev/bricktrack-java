package dev.bricktrack.params;

import dev.bricktrack.BrickTrackParams;
import dev.bricktrack.BrickTrackSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code GET /search}.
 *
 * <p>Generated from the BrickTrack OpenAPI document. Do not edit by hand.
 */
public final class SearchSetsParams implements BrickTrackParams {
  private final Map<String, Object> values;

  private SearchSetsParams(Map<String, Object> values) {
    this.values = values;
  }

  /** Returns a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  @Override
  public Map<String, Object> toMap() {
    return values;
  }

  /** Builder for {@link SearchSetsParams}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /** Required. Keywords */
    public Builder query(String value) {
      values.put("query", value);
      return this;
    }

    /** LEGO store, e.g. com for lego.com/en-us Allowed values: com, co.uk, de, fr. Default: "com". */
    public Builder marketplace(String value) {
      values.put("marketplace", value);
      return this;
    }

    /** Validates required parameters and returns the immutable {@link SearchSetsParams}. */
    public SearchSetsParams build() {
      if (values.get("query") == null) {
        throw new BrickTrackSerializationException("The \"query\" parameter is required.", "query");
      }
      return new SearchSetsParams(java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }
  }
}
