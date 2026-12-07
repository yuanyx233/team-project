package use_case.rest;

import entity.WeatherCondition;
import java.time.LocalDate;

/**
 * The new day shown to the player after resting.
 */
public class RestOutputData {
  private final int dayNumber;
  private final LocalDate date;
  private final WeatherCondition condition;
  private final double highTemperature;
  private final double lowTemperature;
  private final int energy;
  private final int maxEnergy;
  private final boolean saved;

  /**
   * Creates the output data for the new day.
   *
   * @param dayNumber the new game day number
   * @param date the real date of the new day
   * @param condition the weather condition
   * @param highTemperature the day's high temperature in °C
   * @param lowTemperature the day's low temperature in °C
   * @param energy the player's energy after resting
   * @param maxEnergy the player's maximum energy
   * @param saved whether the checkpoint was saved
   */
  public RestOutputData(int dayNumber, LocalDate date, WeatherCondition condition,
      double highTemperature, double lowTemperature, int energy, int maxEnergy,
      boolean saved) {
    this.dayNumber = dayNumber;
    this.date = date;
    this.condition = condition;
    this.highTemperature = highTemperature;
    this.lowTemperature = lowTemperature;
    this.energy = energy;
    this.maxEnergy = maxEnergy;
    this.saved = saved;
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

  public boolean isSaved() {
    return saved;
  }
}
