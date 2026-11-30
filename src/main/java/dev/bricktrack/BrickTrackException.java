package dev.bricktrack;

/** Base class for every SDK-defined exception. */
public class BrickTrackException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  /** Creates the exception. */
  public BrickTrackException(String message, Throwable cause) {
    super(message, cause);
  }
}
