package use_case.rest;

/**
 * Output boundary for resting at the residence (UC4).
 */
public interface RestOutputBoundary {
  /**
   * Shows the new day after a successful rest.
   *
   * @param outputData the new day, weather, energy and save result
   */
  void prepareSuccessView(RestOutputData outputData);

  /**
   * Shows the result of retrying a failed save.
   *
   * @param saved whether the retried save succeeded
   */
  void prepareSaveRetryView(boolean saved);

  /**
   * The player could not rest; the day, energy and checkpoint are unchanged.
   *
   * @param message why the player could not rest
   */
  void prepareFailView(String message);
}
