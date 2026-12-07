package com.bytburak.nakbul;

import java.util.Locale;

public class FreightListing {

    private final String documentId;
    private final String route;
    private final String tonnage;
    private final double tonnageValue;
    private final int palletCount;
    private final String vehicleType;
    private final String cargoType;
    private final double routeDistanceKm;
    private final double estimatedPriceMin;
    private final double estimatedPriceMax;
    private final double originLatitude;
    private final double originLongitude;

    private double driverDistanceKm = -1;
    private String driverDirection = "";

    public FreightListing(
            String documentId,
            String route,
            String tonnage,
            double tonnageValue,
            int palletCount,
            String vehicleType,
            String cargoType,
            double routeDistanceKm,
            double estimatedPriceMin,
            double estimatedPriceMax,
            double originLatitude,
            double originLongitude
    ) {
        this.documentId = documentId;
        this.route = route;
        this.tonnage = tonnage;
        this.tonnageValue = tonnageValue;
        this.palletCount = palletCount;
        this.vehicleType = vehicleType;
        this.cargoType = cargoType;
        this.routeDistanceKm = routeDistanceKm;
        this.estimatedPriceMin = estimatedPriceMin;
        this.estimatedPriceMax = estimatedPriceMax;
        this.originLatitude = originLatitude;
        this.originLongitude = originLongitude;
    }

    public FreightListing(
            String documentId,
            String route,
            String tonnage,
            String vehicleType,
            String cargoType,
            double routeDistanceKm,
            double estimatedPriceMin,
            double estimatedPriceMax,
            double originLatitude,
            double originLongitude
    ) {
        this(
                documentId,
                route,
                tonnage,
                parseTonnage(tonnage),
                0,
                vehicleType,
                cargoType,
                routeDistanceKm,
                estimatedPriceMin,
                estimatedPriceMax,
                originLatitude,
                originLongitude
        );
    }

    public FreightListing(
            String documentId,
            String route,
            String tonnage,
            String vehicleType,
            String cargoType,
            double routeDistanceKm,
            double estimatedPriceMin,
            double estimatedPriceMax
    ) {
        this(
                documentId,
                route,
                tonnage,
                vehicleType,
                cargoType,
                routeDistanceKm,
                estimatedPriceMin,
                estimatedPriceMax,
                Double.NaN,
                Double.NaN
        );
    }

    public FreightListing(
            String route,
            String tonnage,
            String vehicleType,
            String cargoType
    ) {
        this("", route, tonnage, vehicleType, cargoType, 0, 0, 0);
    }

    private static double parseTonnage(String value) {
        if (value == null) return 0;
        try {
            return Double.parseDouble(value.replace(",", "."));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public String getDocumentId() { return documentId; }
    public String getRoute() { return route; }
    public String getTonnage() { return tonnage; }
    public double getTonnageValue() { return tonnageValue; }
    public int getPalletCount() { return palletCount; }
    public String getVehicleType() { return vehicleType; }
    public String getCargoType() { return cargoType; }
    public double getRouteDistanceKm() { return routeDistanceKm; }
    public double getEstimatedPriceMin() { return estimatedPriceMin; }
    public double getEstimatedPriceMax() { return estimatedPriceMax; }
    public double getOriginLatitude() { return originLatitude; }
    public double getOriginLongitude() { return originLongitude; }

    public boolean hasOriginCoordinates() {
        return !Double.isNaN(originLatitude)
                && !Double.isNaN(originLongitude);
    }

    public void updateDriverProximity(double distanceKm, String direction) {
        driverDistanceKm = distanceKm;
        driverDirection = direction != null ? direction : "";
    }

    public double getDriverDistanceKm() {
        return driverDistanceKm;
    }

    public boolean fitsCapacity(double maximumTonnage, int maximumPallets) {
        boolean tonnageFits = tonnageValue > 0
                && tonnageValue <= maximumTonnage;
        boolean palletFits = palletCount > 0
                && palletCount <= maximumPallets;
        return tonnageFits && palletFits;
    }

    public String getMeta() {
        String palletText = palletCount > 0
                ? " • " + palletCount + " palet"
                : " • Palet belirtilmedi";
        return tonnage + " ton • " + vehicleType + palletText;
    }

    public String getDistanceText() {
        if (driverDistanceKm < 0) return "Konum bekleniyor";

        String distance = String.format(
                Locale.getDefault(),
                "%.1f km",
                driverDistanceKm
        );

        return driverDirection.isEmpty()
                ? distance
                : distance + " • " + driverDirection;
    }

    public String getPriceText() {
        if (estimatedPriceMin <= 0 || estimatedPriceMax <= 0) {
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
