package use_case.continue_game;

/**
 * Input boundary for continuing a saved game (UC5).
 */
public interface ContinueGameInputBoundary {
  /**
   * Loads the saved checkpoint and resumes the game.
   */
  void execute();
}
