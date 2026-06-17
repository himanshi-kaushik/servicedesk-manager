package servicedesk.model;

import java.time.LocalDateTime;
import java.util.Objects;

// Abstract parent class: stores the data and behaviour shared by every request type.
public abstract class ServiceRequest {
    private final String requestId;
    private String title;
    private String description;
    private RequestPriority priority;
    private RequestStatus status;
    private final LocalDateTime createdDate;
    private LocalDateTime lastUpdatedDate;

    protected ServiceRequest(String requestId, String title, String description, RequestPriority priority) {
        this.requestId = validateText(requestId, "Request ID");
        this.title = validateText(title, "Title");
        this.description = validateText(description, "Description");
        this.priority = Objects.requireNonNull(priority, "Priority cannot be null");
        this.status = RequestStatus.SUBMITTED;
        this.createdDate = LocalDateTime.now();
        this.lastUpdatedDate = this.createdDate;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = validateText(title, "Title");
        updateLastUpdatedDate();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = validateText(description, "Description");
        updateLastUpdatedDate();
    }

    public RequestPriority getPriority() {
        return priority;
    }

    public void setPriority(RequestPriority priority) {
        this.priority = Objects.requireNonNull(priority, "Priority cannot be null");
        updateLastUpdatedDate();
    }

    public RequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public LocalDateTime getLastUpdatedDate() {
        return lastUpdatedDate;
    }

    public void updateStatus(RequestStatus newStatus) {
        Objects.requireNonNull(newStatus, "New status cannot be null");

        // Status changes are controlled here so invalid workflow changes are rejected.
        if (!isValidStatusTransition(newStatus)) {
            throw new IllegalArgumentException(
                    "Cannot change status from " + status + " to " + newStatus);
        }

        this.status = newStatus;
        updateLastUpdatedDate();
    }

    public boolean isValidStatusTransition(RequestStatus newStatus) {
        if (newStatus == null || newStatus == status) {
            return false;
        }

        // This switch represents the allowed request lifecycle.
        return switch (status) {
            case SUBMITTED -> newStatus == RequestStatus.IN_PROGRESS
                    || newStatus == RequestStatus.CANCELLED;
            case IN_PROGRESS -> newStatus == RequestStatus.RESOLVED
                    || newStatus == RequestStatus.CANCELLED;
            case RESOLVED -> newStatus == RequestStatus.CLOSED;
            case CLOSED, CANCELLED -> false;
        };
    }

    public String getSummary() {
        return requestId + " | " + getRequestType() + " | " + title + " | " + priority + " | " + status;
    }

    public abstract String getRequestType();

    // Subclasses provide their own extra details for display and CSV storage.
    public abstract String getAdditionalDetails();

    public abstract String getDetailOne();

    public abstract String getDetailTwo();

    public void restoreStatusFromStorage(RequestStatus restoredStatus) {
        // Loading from CSV may restore any saved status without replaying the workflow.
        this.status = Objects.requireNonNull(restoredStatus, "Restored status cannot be null");
        updateLastUpdatedDate();
    }

    protected static String validateText(String value, String fieldName) {
        // Shared validation keeps all request classes consistent.
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return value.trim();
    }

    protected void updateLastUpdatedDate() {
        lastUpdatedDate = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
