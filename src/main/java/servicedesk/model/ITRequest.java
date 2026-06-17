package servicedesk.model;

// Concrete subclass for IT support requests.
public class ITRequest extends ServiceRequest {
    private String deviceType;
    private String systemName;

    public ITRequest(String requestId, String title, String description,
                     RequestPriority priority, String deviceType, String systemName) {
        super(requestId, title, description, priority);
        this.deviceType = validateText(deviceType, "Device type");
        this.systemName = validateText(systemName, "System name");
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = validateText(deviceType, "Device type");
        updateLastUpdatedDate();
    }

    public String getSystemName() {
        return systemName;
    }

    public void setSystemName(String systemName) {
        this.systemName = validateText(systemName, "System name");
        updateLastUpdatedDate();
    }

    @Override
    public String getRequestType() {
        // This value is used by the GUI filters and the persistence layer.
        return "IT";
    }

    @Override
    public String getAdditionalDetails() {
        return "Device: " + deviceType + ", System: " + systemName;
    }

    @Override
    public String getDetailOne() {
        return deviceType;
    }

    @Override
    public String getDetailTwo() {
        return systemName;
    }
}
