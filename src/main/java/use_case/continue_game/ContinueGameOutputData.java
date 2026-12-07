package use_case.continue_game;

import entity.WeatherCondition;
import java.time.LocalDate;

/**
 * The restored day shown at the residence. Weather fields are empty if the checkpoint has no
 * weather yet.
 */
public class ContinueGameOutputData {
  private final int dayNumber;
  private final LocalDate date;
  private final WeatherCondition condition;
  private final double highTemperature;
  private final double lowTemperature;
  private final int energy;
  private final int maxEnergy;

  /**
   * Creates the output data for the restored day.
   *
   * @param dayNumber the restored game day number
   * @param date the real date of that day
   * @param condition the weather condition, or null if there is no weather yet
   * @param highTemperature the day's high temperature in °C
   * @param lowTemperature the day's low temperature in °C
   * @param energy the player's restored energy
   * @param maxEnergy the player's maximum energy
   */
  public ContinueGameOutputData(int dayNumber, LocalDate date, WeatherCondition condition,
      double highTemperature, double lowTemperature, int energy, int maxEnergy) {
    this.dayNumber = dayNumber;
    this.date = date;
    this.condition = condition;
    this.highTemperature = highTemperature;
    this.lowTemperature = lowTemperature;
    this.energy = energy;
    this.maxEnergy = maxEnergy;
  }

  /**
   * Returns whether the restored day has weather.
   *
   * @return true if weather is available
   */
  public boolean hasWeather() {
    return condition != null;
  }

  public int getDayNumber() {
    return dayNumber;
  }

  public LocalDate getDate() {
    return date;
  }

  public WeatherCondition getCondition() {
    return condition;
  }

  public double getHighTemperature() {
    return highTemperature;
  }

  public double getLowTemperature() {
    return lowTemperature;
  }

  public int getEnergy() {
    return energy;
  }

  public int getMaxEnergy() {
    return maxEnergy;
  }
}
