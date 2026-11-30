package dev.bricktrack;

/** The client configuration is missing or unusable. */
public final class BrickTrackConfigurationException extends BrickTrackException {
  private static final long serialVersionUID = 1L;

  /** Creates the exception. */
  public BrickTrackConfigurationException(String message) {
    super(message, null);
  }

  /** Creates the exception with a cause. */
  public BrickTrackConfigurationException(String message, Throwable cause) {
    super(message, cause);
  }
}
