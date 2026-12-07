package use_case.rest;

import entity.DailyWeather;
import java.time.LocalDate;

/**
 * Provides the historical Toronto weather for a real date.
 */
public interface RestWeatherDataAccessInterface {
  /**
   * Returns the weather of the given real date.
   *
   * @param date the real calendar date
   * @return the weather of that date
   */
  DailyWeather getWeather(LocalDate date);
}
