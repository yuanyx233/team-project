package interface_adapter.continue_game;

import use_case.continue_game.ContinueGameInputBoundary;

/**
 * Controller for continuing a saved game.
 */
public class ContinueGameController {
  private final ContinueGameInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the continue-game use case
   */
  public ContinueGameController(ContinueGameInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Loads the saved game.
   */
  public void execute() {
    interactor.execute();
  }
}
