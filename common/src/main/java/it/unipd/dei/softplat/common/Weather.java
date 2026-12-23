package it.unipd.dei.softplat.common;

/** City weather at fetch time (from Open-Meteo). */
public record Weather(double temperatureC, double precipitationMm, double windKmh) {}
