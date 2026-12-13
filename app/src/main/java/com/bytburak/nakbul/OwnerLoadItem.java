package com.bytburak.nakbul;

public class OwnerLoadItem {
    private final String id;
    private final String title;
    private final String route;
    private final String status;
    private final String acceptedBidderId;
    private final String readyDate;
    private final String loadScope;
    private int offerCount;

    public OwnerLoadItem(String id, String title, String route, String status,
                         String acceptedBidderId, String readyDate, String loadScope) {
        this.id = id;
        this.title = title;
        this.route = route;
        this.status = status;
        this.acceptedBidderId = acceptedBidderId;
        this.readyDate = readyDate;
        this.loadScope = loadScope;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getRoute() { return route; }
    public String getStatus() { return status; }
    public String getAcceptedBidderId() { return acceptedBidderId; }
    public String getReadyDate() { return readyDate; }
    public String getLoadScope() { return loadScope; }
    public int getOfferCount() { return offerCount; }
    public void setOfferCount(int offerCount) { this.offerCount = offerCount; }
}
