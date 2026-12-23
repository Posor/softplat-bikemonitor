package it.unipd.dei.softplat.enrichment.elastic;

import it.unipd.dei.softplat.common.EnrichedStation;
import it.unipd.dei.softplat.common.Weather;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.Instant;

/** The enriched document indexed in Elasticsearch (one document per station, latest state). */
@Document(indexName = "stations")
public class EnrichedStationDocument {

    @Id
    private String id;   // = stationId, so a new reading overwrites the previous state (idempotent)
    @Field(type = FieldType.Keyword) private String network;
    @Field(type = FieldType.Text) private String name;
    @Field(type = FieldType.Double) private double latitude;
    @Field(type = FieldType.Double) private double longitude;
    @Field(type = FieldType.Integer) private int freeBikes;
    @Field(type = FieldType.Integer) private int emptySlots;
    @Field(type = FieldType.Double) private double fillRate;
    @Field(type = FieldType.Keyword) private String saturation;
    @Field(type = FieldType.Integer) private int deltaBikes;
    @Field(type = FieldType.Boolean) private boolean highDemand;
    @Field(type = FieldType.Double) private double rebalancingPriority;
    @Field(type = FieldType.Keyword) private String area;
    @Field(type = FieldType.Double) private double temperatureC;
    @Field(type = FieldType.Double) private double precipitationMm;
    @Field(type = FieldType.Double) private double windKmh;
    @Field(type = FieldType.Date) private Instant timestamp;

    public EnrichedStationDocument() {
    }

    public static EnrichedStationDocument from(EnrichedStation e) {
        EnrichedStationDocument d = new EnrichedStationDocument();
        d.id = e.stationId();
        d.network = e.network();
        d.name = e.name();
        d.latitude = e.latitude();
        d.longitude = e.longitude();
        d.freeBikes = e.freeBikes();
        d.emptySlots = e.emptySlots();
        d.fillRate = e.fillRate();
        d.saturation = e.saturation();
        d.deltaBikes = e.deltaBikes();
        d.highDemand = e.highDemand();
        d.rebalancingPriority = e.rebalancingPriority();
        d.area = e.area();
        Weather w = e.weather();
        if (w != null) {
            d.temperatureC = w.temperatureC();
            d.precipitationMm = w.precipitationMm();
            d.windKmh = w.windKmh();
        }
        d.timestamp = e.timestamp();
        return d;
    }
}
