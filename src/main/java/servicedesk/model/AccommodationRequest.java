package servicedesk.model;

// Concrete subclass for accommodation or halls-related requests.
public class AccommodationRequest extends ServiceRequest {
    private String roomNumber;
    private String buildingName;

    public AccommodationRequest(String requestId, String title, String description,
                                RequestPriority priority, String roomNumber, String buildingName) {
        super(requestId, title, description, priority);
        this.roomNumber = validateText(roomNumber, "Room number");
        this.buildingName = validateText(buildingName, "Building name");
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = validateText(roomNumber, "Room number");
        updateLastUpdatedDate();
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = validateText(buildingName, "Building name");
        updateLastUpdatedDate();
    }

    @Override
    public String getRequestType() {
        // This value is used by the GUI filters and the persistence layer.
        return "Accommodation";
    }

    @Override
    public String getAdditionalDetails() {
        return "Room: " + roomNumber + ", Building: " + buildingName;
    }

    @Override
    public String getDetailOne() {
        return roomNumber;
    }

    @Override
    public String getDetailTwo() {
        return buildingName;
    }
}
