package interface_adapter.rest;

import entity.WeatherCondition;
import java.time.LocalDate;

/**
 * Shared text formatting for the residence screen.
 */
public final class ResidenceFormat {
  private ResidenceFormat() {
  }

  /**
   * Formats the day line.
   *
   * @param dayNumber the game day number
   * @param date the real date of the day
   * @return text such as "Day 3 (2025-09-03)"
   */
  public static String day(int dayNumber, LocalDate date) {
    return String.format("Day %d (%s)", dayNumber, date);
  }

  /**
   * Formats the weather line.
   *
   * @param condition the weather condition
   * @param high the high temperature in °C
   * @param low the low temperature in °C
   * @return the weather text
   */
  public static String weather(WeatherCondition condition, double high, double low) {
    return String.format("Weather: %s, %.1f°C / %.1f°C", condition, high, low);
  }

  /**
   * Returns the weather line shown when there is no weather yet.
   *
   * @return the placeholder weather text
   */
  public static String noWeather() {
    return "Weather: -";
  }

  /**
   * Formats the energy line.
   *
   * @param energy the current energy
   * @param maxEnergy the maximum energy
   * @return text such as "Energy: 80 / 100"
   */
  public static String energy(int energy, int maxEnergy) {
    return String.format("Energy: %d / %d", energy, maxEnergy);
  }
}
