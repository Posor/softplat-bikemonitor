package it.unipd.dei.softplat.ingestion.client;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CityBikesClientTest {

    private static final Instant EXPECTED = Instant.parse("2026-12-27T17:25:25.170095Z");

    @Test
    void readsTheFormatSentByCityBikes() {
        assertEquals(EXPECTED, CityBikesClient.parseTimestamp("2026-12-27T17:25:25.170095+00:00Z"));
    }

    @Test
    void readsStandardFormats() {
        assertEquals(EXPECTED, CityBikesClient.parseTimestamp("2026-12-27T17:25:25.170095Z"));
        assertEquals(EXPECTED, CityBikesClient.parseTimestamp("2026-12-27T18:25:25.170095+01:00"));
    }

    @Test
    void usesTheCurrentTimeWhenTheDateIsMissingOrUnreadable() {
        assertIsNow(CityBikesClient.parseTimestamp(null));
        assertIsNow(CityBikesClient.parseTimestamp("not a date"));
    }

    private static void assertIsNow(Instant actual) {
        assertTrue(Duration.between(actual, Instant.now()).abs().toSeconds() < 5);
    }
}
