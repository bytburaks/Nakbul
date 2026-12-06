package com.bytburak.nakbul;

import java.util.Locale;

public class OfferListing {

    private final String offerId;
    private final String loadId;
    private final String loadTitle;
    private final String route;
    private final String bidderId;
    private final String bidderEmail;
    private final double amount;
    private final String description;
    private final String status;

    public OfferListing(
            String offerId,
            String loadId,
            String loadTitle,
            String route,
            String bidderId,
            String bidderEmail,
            double amount,
            String description,
            String status
    ) {
        this.offerId = offerId;
        this.loadId = loadId;
        this.loadTitle = loadTitle;
        this.route = route;
        this.bidderId = bidderId;
        this.bidderEmail = bidderEmail;
        this.amount = amount;
        this.description = description;
        this.status = status;
    }

    public String getOfferId() {
        return offerId;
    }

    public String getLoadId() {
        return loadId;
    }

    public String getLoadTitle() {
        return loadTitle;
    }

    public String getRoute() {
        return route;
    }

    public String getBidderId() {
        return bidderId;
    }

    public String getBidderEmail() {
        return bidderEmail;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getAmountText() {
        return String.format(
                Locale.getDefault(),
                "%,.0f TL",
                amount
        );
    }

    public String getBidderText() {

        if (bidderEmail != null
                && !bidderEmail.trim().isEmpty()) {

            return bidderEmail;
        }

        if (bidderId == null
                || bidderId.length() <= 8) {

            return bidderId != null
                    ? bidderId
                    : "Bilinmiyor";
        }

        return bidderId.substring(0, 8) + "...";
    }
}