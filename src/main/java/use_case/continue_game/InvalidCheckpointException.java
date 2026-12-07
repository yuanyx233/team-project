package use_case.continue_game;

/**
 * Thrown when a saved checkpoint is damaged or in an unsupported format.
 */
public class InvalidCheckpointException extends Exception {
  /**
   * Creates the exception.
   *
   * @param message what is wrong with the checkpoint
   */
  public InvalidCheckpointException(String message) {
    super(message);
  }

  /**
   * Creates the exception with its underlying cause.
   *
   * @param message what is wrong with the checkpoint
   * @param cause the underlying error
   */
  public InvalidCheckpointException(String message, Throwable cause) {
    super(message, cause);
  }
}
