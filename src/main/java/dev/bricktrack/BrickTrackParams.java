package dev.bricktrack;

import java.util.Map;

/** Parameters of one endpoint, in wire order. Implemented by every class in {@code dev.bricktrack.params}. */
public interface BrickTrackParams {
  /** Wire name to value; null values are omitted from requests. */
  Map<String, Object> toMap();
}
