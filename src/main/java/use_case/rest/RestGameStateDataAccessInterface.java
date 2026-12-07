package use_case.rest;

import entity.DailyWeather;
import entity.GameDay;
import entity.Player;

/**
 * Access to the current game state needed by the rest use case.
 */
public interface RestGameStateDataAccessInterface {
  /**
   * Returns whether a challenge or exam is still in progress.
   *
   * @return true if another activity is in progress
   */
  default boolean hasActiveActivity() {
    return false;
  }

  /**
   * Marks the start of a rest so no other activity can begin until {@link #endRest()}.
   *
   * @throws IllegalStateException if another activity is still in progress
   */
  default void beginRest() {
    if (hasActiveActivity()) {
      throw new IllegalStateException("Finish or leave the current activity before resting.");
    }
  }

  /**
   * Marks the end of a rest started by {@link #beginRest()}.
   */
  default void endRest() {}

  /**
   * Returns the current game day.
   *
   * @return the current game day
   */
  GameDay getCurrentDay();

  /**
   * Replaces the current game day.
   *
   * @param day the new current day
   */
  void setCurrentDay(GameDay day);

  /**
   * Returns the player.
   *
   * @return the player
   */
  Player getPlayer();

  /**
   * Stores the weather of the current day.
   *
   * @param weather the current day's weather
   */
  void setCurrentWeather(DailyWeather weather);

  /**
   * Saves the current game state as the checkpoint.
   *
   * @throws SaveFailedException if the checkpoint could not be written
   */
  void saveCheckpoint() throws SaveFailedException;
}
