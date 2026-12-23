package it.unipd.dei.softplat.gateway.elastic;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.Instant;

/** Read model mapped on the "stations" index written by Enrichment. */
@Document(indexName = "stations", createIndex = false)
public class StationDocument {

    @Id
    private String id;
    @Field(type = FieldType.Keyword) private String network;
    @Field(type = FieldType.Text) private String name;
    private double latitude;
    private double longitude;
    private int freeBikes;
    private int emptySlots;
    private double fillRate;
    @Field(type = FieldType.Keyword) private String saturation;
    private int deltaBikes;
    private boolean highDemand;
    private double rebalancingPriority;
    @Field(type = FieldType.Keyword) private String area;
    private double temperatureC;
    private double precipitationMm;
    private double windKmh;
    @Field(type = FieldType.Date) private Instant timestamp;

    // getters: needed so the JSON response sent to clients is populated
    public String getId() { return id; }
    public String getNetwork() { return network; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getFreeBikes() { return freeBikes; }
    public int getEmptySlots() { return emptySlots; }
    public double getFillRate() { return fillRate; }
    public String getSaturation() { return saturation; }
    public int getDeltaBikes() { return deltaBikes; }
    public boolean isHighDemand() { return highDemand; }
    public double getRebalancingPriority() { return rebalancingPriority; }
    public String getArea() { return area; }
    public double getTemperatureC() { return temperatureC; }
    public double getPrecipitationMm() { return precipitationMm; }
    public double getWindKmh() { return windKmh; }
    public Instant getTimestamp() { return timestamp; }
}
