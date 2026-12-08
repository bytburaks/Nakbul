package com.bytburak.nakbul;

public class OwnerLoadItem {
    private final String id;
    private final String title;
    private final String route;
    private final String status;
    private final String acceptedBidderId;
    private int offerCount;

    public OwnerLoadItem(String id, String title, String route, String status, String acceptedBidderId) {
        this.id = id;
        this.title = title;
        this.route = route;
        this.status = status;
        this.acceptedBidderId = acceptedBidderId;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getRoute() { return route; }
    public String getStatus() { return status; }
    public String getAcceptedBidderId() { return acceptedBidderId; }
    public int getOfferCount() { return offerCount; }
    public void setOfferCount(int offerCount) { this.offerCount = offerCount; }
}
