package model;

public class Parcel {
    private String parcelId;
    private String recipientName;
    private int priority; // 1 = High (Urgent), 2 = Medium, 3 = Low
    private String destination;
    private double distanceKm;
    private double deliveryFee;
    private String status; // PENDING, DISPATCHED

    public Parcel(String parcelId, String recipientName, int priority,
                  String destination, double distanceKm, double deliveryFee, String status) {
        this.parcelId = parcelId;
        this.recipientName = recipientName;
        this.priority = priority;
        this.destination = destination;
        this.distanceKm = distanceKm;
        this.deliveryFee = deliveryFee;
        this.status = status;
    }

    public String getParcelId() { return parcelId; }
    public String getRecipientName() { return recipientName; }
    public int getPriority() { return priority; }
    public String getDestination() { return destination; }
    public double getDistanceKm() { return distanceKm; }
    public double getDeliveryFee() { return deliveryFee; }
    public String getStatus() { return status; }

    public void setPriority(int priority) { this.priority = priority; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
    public void setStatus(String status) { this.status = status; }

    public String getPriorityLabel() {
        switch (priority) {
            case 1: return "1 - High";
            case 2: return "2 - Medium";
            default: return "3 - Low";
        }
    }

    public Parcel copy() {
        return new Parcel(parcelId, recipientName, priority, destination, distanceKm, deliveryFee, status);
    }
}