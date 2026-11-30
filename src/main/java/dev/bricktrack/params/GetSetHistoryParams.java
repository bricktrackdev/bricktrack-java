package dev.bricktrack.params;

import dev.bricktrack.BrickTrackParams;
import dev.bricktrack.BrickTrackSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code GET /history}.
 *
 * <p>Generated from the BrickTrack OpenAPI document. Do not edit by hand.
 */
public final class GetSetHistoryParams implements BrickTrackParams {
  private final Map<String, Object> values;

  private GetSetHistoryParams(Map<String, Object> values) {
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

  /** Builder for {@link GetSetHistoryParams}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /** Required. LEGO set number (4 to 7 digits, like 75192) */
    public Builder setNumber(String value) {
      values.put("set_number", value);
      return this;
    }

    /** LEGO store, e.g. com for lego.com/en-us Allowed values: com, co.uk, de, fr. Default: "com". */
    public Builder marketplace(String value) {
      values.put("marketplace", value);
      return this;
    }

    /** History period in days. The free plan reads the last 30: history_days says which period was returned. Default: 90. */
    public Builder days(Long value) {
      values.put("days", value);
      return this;
    }

    /** Validates required parameters and returns the immutable {@link GetSetHistoryParams}. */
    public GetSetHistoryParams build() {
      if (values.get("set_number") == null) {
        throw new BrickTrackSerializationException("The \"set_number\" parameter is required.", "set_number");
      }
      return new GetSetHistoryParams(java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }
  }
}
