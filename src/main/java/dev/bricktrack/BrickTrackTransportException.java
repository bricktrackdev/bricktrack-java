package dev.bricktrack;

/** The request failed before a complete HTTP response was received (network error, timeout). */
public final class BrickTrackTransportException extends BrickTrackException {
  private static final long serialVersionUID = 1L;

  /** Creates the exception. */
  public BrickTrackTransportException(String message, Throwable cause) {
    super(message, cause);
  }
}
