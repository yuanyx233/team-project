package data_access;

import entity.DailyWeather;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.rest.RestWeatherDataAccessInterface;

/**
 * Reads a bundled copy of the Open-Meteo historical Toronto weather, used when the API is
 * unavailable. Dates outside the bundled range reuse it from the start in a cycle, so every game
 * day has weather.
 */
public class BundledWeatherDataAccessObject implements RestWeatherDataAccessInterface {
  private static final String RESOURCE = "/weather/toronto-weather.json";

  private final JSONObject data;
  private final LocalDate firstDate;
  private final long dayCount;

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
    JSONArray times = data.getJSONObject("daily").getJSONArray("time");
    firstDate = LocalDate.parse(times.getString(0));
    dayCount = times.length();
  }

  @Override
  public DailyWeather getWeather(LocalDate date) {
    long offset = Math.floorMod(ChronoUnit.DAYS.between(firstDate, date), dayCount);
    DailyWeather source =
        OpenMeteoWeatherDataAccessObject.parseDay(data, firstDate.plusDays(offset));
    return new DailyWeather(date, source.getCondition(),
        source.getHighTemperature(), source.getLowTemperature());
  }
}