package use_case.continue_game;

import entity.DailyWeather;
import entity.GameDay;
import entity.Player;

/**
 * Access to the saved checkpoint needed by the continue-game use case.
 */
public interface ContinueGameDataAccessInterface {
  /**
   * Returns whether a saved checkpoint exists.
   *
   * @return true if a checkpoint exists
   */
  boolean hasCheckpoint();

  /**
   * Replaces the current game state with the saved checkpoint.
   *
   * @throws InvalidCheckpointException if the checkpoint is damaged or unsupported; the file is
   *     left unchanged
   */
  void loadCheckpoint() throws InvalidCheckpointException;

  /**
   * Returns the current game day.
   *
   * @return the current game day
   */
  GameDay getCurrentDay();

  /**
   * Returns the player.
   *
   * @return the player
   */
  Player getPlayer();

  /**
   * Returns the current day's weather.
   *
   * @return the current day's weather, or null if none has been retrieved yet
   */
  DailyWeather getCurrentWeather();
}
