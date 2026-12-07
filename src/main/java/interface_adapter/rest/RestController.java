package interface_adapter.rest;

import use_case.rest.RestInputBoundary;

/**
 * Controller for resting at the residence.
 */
public class RestController {
  private final RestInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the rest use case
   */
  public RestController(RestInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Rests until the next day.
   */
  public void execute() {
    interactor.execute();
  }

  /**
   * Tries again to save after a failed save.
   */
  public void retrySave() {
    interactor.retrySave();
  }
}
