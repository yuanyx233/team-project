package use_case.continue_game;

/**
 * Output boundary for continuing a saved game (UC5).
 */
public interface ContinueGameOutputBoundary {
  /**
   * Shows the restored game at the residence.
   *
   * @param outputData the restored day, weather and energy
   */
  void prepareSuccessView(ContinueGameOutputData outputData);

  /**
   * Explains why the saved game could not be loaded.
   *
   * @param message the reason shown to the player
   */
  void prepareFailView(String message);
}
