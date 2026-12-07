package data_access;

import entity.DailyWeather;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.json.JSONObject;
import use_case.rest.RestWeatherDataAccessInterface;

/**
 * Reads a bundled copy of the Open-Meteo historical Toronto weather, used when the API is
 * unavailable.
 */
public class BundledWeatherDataAccessObject implements RestWeatherDataAccessInterface {
  private static final String RESOURCE = "/weather/toronto-weather.json";

  private final JSONObject data;

  /**
   * Loads the bundled weather file from the classpath.
   *
   * @throws IllegalStateException if the bundled file is missing
   * @throws UncheckedIOException if the bundled file cannot be read
   */
  public BundledWeatherDataAccessObject() {
    try (InputStream in = getClass().getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException("Missing bundled weather data: " + RESOURCE);
      }
      data = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  public DailyWeather getWeather(LocalDate date) {
    return OpenMeteoWeatherDataAccessObject.parseDay(data, date);
  }
}
