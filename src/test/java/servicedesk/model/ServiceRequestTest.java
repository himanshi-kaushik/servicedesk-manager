package servicedesk.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceRequestTest {
    @Test
    void constructorRejectsEmptyTitle() {
        assertThrows(IllegalArgumentException.class, () ->
                new ITRequest(
                        "REQ-2001",
                        "",
                        "Cannot access email.",
                        RequestPriority.HIGH,
                        "Laptop",
                        "Email"
                )
        );
    }

    @Test
    void validStatusTransitionsUpdateRequestStatus() {
        ITRequest request = new ITRequest(
                "REQ-2002",
                "Email issue",
                "Cannot access email.",
                RequestPriority.HIGH,
                "Laptop",
                "Email"
        );

        request.updateStatus(RequestStatus.IN_PROGRESS);
        request.updateStatus(RequestStatus.RESOLVED);

        assertEquals(RequestStatus.RESOLVED, request.getStatus());
    }

    @Test
    void invalidStatusTransitionThrowsException() {
        ITRequest request = new ITRequest(
                "REQ-2003",
                "Email issue",
                "Cannot access email.",
                RequestPriority.HIGH,
                "Laptop",
                "Email"
        );

        assertThrows(IllegalArgumentException.class, () ->
                request.updateStatus(RequestStatus.CLOSED)
        );
    }
}
