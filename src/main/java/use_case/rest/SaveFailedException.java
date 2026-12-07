package use_case.rest;

/**
 * Thrown when the checkpoint could not be saved.
 */
public class SaveFailedException extends Exception {
  /**
   * Creates the exception.
   *
   * @param message what went wrong
   * @param cause the underlying error
   */
  public SaveFailedException(String message, Throwable cause) {
    super(message, cause);
  }
}
