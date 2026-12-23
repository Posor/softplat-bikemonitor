package it.unipd.dei.softplat.ingestion.client;

import it.unipd.dei.softplat.common.Weather;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Fetches the current weather for the city from Open-Meteo (no API key). */
@Component
public class WeatherClient {

    private final RestClient http = RestClient.create();

    @Value("${app.weather.url}") private String baseUrl;
    @Value("${app.city.lat}") private double lat;
    @Value("${app.city.lon}") private double lon;

    public Weather fetchCurrent() {
        String uri = baseUrl
                + "?latitude=" + lat
                + "&longitude=" + lon
                + "&current=temperature_2m,precipitation,wind_speed_10m";
        Response r = http.get().uri(uri).retrieve().body(Response.class);
        if (r == null || r.current() == null) {
            return new Weather(Double.NaN, 0, 0);
        }
        Current c = r.current();
        return new Weather(c.temperature_2m(), c.precipitation(), c.wind_speed_10m());
    }

    // minimal mapping of the Open-Meteo response
    record Response(Current current) {}
    record Current(double temperature_2m, double precipitation, double wind_speed_10m) {}
}
