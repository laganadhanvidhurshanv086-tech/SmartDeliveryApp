package model;

public class DispatchAction {
    private String actionType; // "DISPATCH" or "ADD"
    private Parcel parcelSnapshot;

    public DispatchAction(String actionType, Parcel parcelSnapshot) {
        this.actionType = actionType;
        this.parcelSnapshot = parcelSnapshot.copy();
    }

    public String getActionType() { return actionType; }
    public Parcel getParcelSnapshot() { return parcelSnapshot; }
}