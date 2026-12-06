package com.bytburak.nakbul;

import java.util.Locale;

public class FreightListing {

    private final String documentId;
    private final String route;
    private final String tonnage;
    private final String vehicleType;
    private final String cargoType;
    private final double distanceKm;
    private final double estimatedPriceMin;
    private final double estimatedPriceMax;

    public FreightListing(
            String documentId,
            String route,
            String tonnage,
            String vehicleType,
            String cargoType,
            double distanceKm,
            double estimatedPriceMin,
            double estimatedPriceMax
    ) {
        this.documentId = documentId;
        this.route = route;
        this.tonnage = tonnage;
        this.vehicleType = vehicleType;
        this.cargoType = cargoType;
        this.distanceKm = distanceKm;
        this.estimatedPriceMin = estimatedPriceMin;
        this.estimatedPriceMax = estimatedPriceMax;
    }

    // Eski kullanımların hata vermemesi için tutuldu
    public FreightListing(
            String route,
            String tonnage,
            String vehicleType,
            String cargoType
    ) {
        this(
                "",
                route,
                tonnage,
                vehicleType,
                cargoType,
                0,
                0,
                0
        );
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getRoute() {
        return route;
    }

    public String getTonnage() {
        return tonnage;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getCargoType() {
        return cargoType;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getEstimatedPriceMin() {
        return estimatedPriceMin;
    }

    public double getEstimatedPriceMax() {
        return estimatedPriceMax;
    }

    public String getMeta() {
        return tonnage + " ton • " + vehicleType;
    }

    public String getDistanceText() {

        if (distanceKm <= 0) {
            return "Mesafe belirtilmedi";
        }

        return String.format(
                Locale.getDefault(),
                "%.1f km",
                distanceKm
        );
    }

    public String getPriceText() {

        if (estimatedPriceMin <= 0
                || estimatedPriceMax <= 0) {

            return "Fiyat belirtilmedi";
        }

        return String.format(
                Locale.getDefault(),
                "%,.0f - %,.0f TL",
                estimatedPriceMin,
                estimatedPriceMax
        );
    }
}