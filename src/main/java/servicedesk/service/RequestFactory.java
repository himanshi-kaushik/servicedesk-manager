package servicedesk.service;

import servicedesk.model.AccommodationRequest;
import servicedesk.model.FacilitiesRequest;
import servicedesk.model.ITRequest;
import servicedesk.model.LibraryRequest;
import servicedesk.model.RequestPriority;
import servicedesk.model.ServiceRequest;

// Factory Pattern: this class decides which ServiceRequest subclass should be created.
public class RequestFactory {
    public ServiceRequest createRequest(String requestType, String requestId, String title,
                                        String description, RequestPriority priority,
                                        String detailOne, String detailTwo) {
        if (requestType == null || requestType.trim().isEmpty()) {
            throw new IllegalArgumentException("Request type cannot be empty");
        }

        String normalisedType = requestType.trim().toLowerCase();

        // The GUI and CSV loader can pass a simple text type instead of calling subclass constructors directly.
        return switch (normalisedType) {
            case "it" -> new ITRequest(
                    requestId,
                    title,
                    description,
                    priority,
                    detailOne,
                    detailTwo
            );
            case "library" -> new LibraryRequest(
                    requestId,
                    title,
                    description,
                    priority,
                    detailOne,
                    detailTwo
            );
            case "accommodation" -> new AccommodationRequest(
                    requestId,
                    title,
                    description,
                    priority,
                    detailOne,
                    detailTwo
            );
            case "facilities" -> new FacilitiesRequest(
                    requestId,
                    title,
                    description,
                    priority,
                    detailOne,
                    detailTwo
            );
            default -> throw new IllegalArgumentException("Unknown request type: " + requestType);
        };
    }
}
