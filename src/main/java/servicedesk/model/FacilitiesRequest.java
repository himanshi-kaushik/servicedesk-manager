package servicedesk.model;

// Extra concrete subclass showing that the system can be extended with new request types.
public class FacilitiesRequest extends ServiceRequest {
    private String location;
    private String facilityType;

    public FacilitiesRequest(String requestId, String title, String description,
                             RequestPriority priority, String location, String facilityType) {
        super(requestId, title, description, priority);
        this.location = validateText(location, "Location");
        this.facilityType = validateText(facilityType, "Facility type");
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = validateText(location, "Location");
        updateLastUpdatedDate();
    }

    public String getFacilityType() {
        return facilityType;
    }

    public void setFacilityType(String facilityType) {
        this.facilityType = validateText(facilityType, "Facility type");
        updateLastUpdatedDate();
    }

    @Override
    public String getRequestType() {
        // This value is used by the GUI filters and the persistence layer.
        return "Facilities";
    }

    @Override
    public String getAdditionalDetails() {
        return "Location: " + location + ", Facility: " + facilityType;
    }

    @Override
    public String getDetailOne() {
        return location;
    }

    @Override
    public String getDetailTwo() {
        return facilityType;
    }
}
