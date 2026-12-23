package it.unipd.dei.softplat.ingestion;

import it.unipd.dei.softplat.common.StationReading;
import it.unipd.dei.softplat.common.Weather;
import it.unipd.dei.softplat.ingestion.client.CityBikesClient;
import it.unipd.dei.softplat.ingestion.client.WeatherClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/** Periodically polls the two APIs and publishes one message per station to RabbitMQ. */
@Component
public class StationPoller {

    private static final Logger log = LoggerFactory.getLogger(StationPoller.class);

    private final CityBikesClient cityBikes;
    private final WeatherClient weather;
    private final RabbitTemplate rabbit;

    @Value("${app.rabbit.exchange}") private String exchange;
    @Value("${app.rabbit.routing-key}") private String routingKey;

    public StationPoller(CityBikesClient cityBikes, WeatherClient weather, RabbitTemplate rabbit) {
        this.cityBikes = cityBikes;
        this.weather = weather;
        this.rabbit = rabbit;
    }

    @Scheduled(fixedDelayString = "${app.poll.interval-ms}")
    public void poll() {
        try {
            Weather w = weather.fetchCurrent();
            List<StationReading> readings = cityBikes.fetchStations(w);
            for (StationReading r : readings) {
                rabbit.convertAndSend(exchange, routingKey, r);
            }
            log.info("Published {} station readings", readings.size());
        } catch (Exception e) {
            // TODO: fall back to a bundled local snapshot so the demo keeps working if the API is down
            log.warn("Polling failed, skipping this cycle: {}", e.getMessage());
        }
    }
}
