package servicedesk.model;

// The possible stages in a service request lifecycle.
public enum RequestStatus {
    SUBMITTED,
    IN_PROGRESS,
    RESOLVED,
    CLOSED,
    CANCELLED
}
