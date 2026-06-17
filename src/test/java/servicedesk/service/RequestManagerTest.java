package servicedesk.service;

import servicedesk.model.ITRequest;
import servicedesk.model.RequestPriority;
import servicedesk.model.RequestStatus;
import servicedesk.model.ServiceRequest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestManagerTest {
    @Test
    void addSearchFilterAndRemoveRequest() {
        RequestManager manager = new RequestManager();
        ServiceRequest request = new ITRequest(
                manager.generateRequestId(),
                "Email login problem",
                "Student cannot access email.",
                RequestPriority.HIGH,
                "Laptop",
                "Email"
        );

        manager.addRequest(request);

        assertEquals(1, manager.getRequestCount());
        assertEquals(1, manager.search("login").size());
        assertEquals(1, manager.filterByPriority(RequestPriority.HIGH).size());
        assertTrue(manager.removeRequest(request.getRequestId()));
        assertTrue(manager.isEmpty());
    }

    @Test
    void duplicateRequestIdsAreRejected() {
        RequestManager manager = new RequestManager();
        ServiceRequest firstRequest = new ITRequest(
                "REQ-4001",
                "Email issue",
                "Cannot access email.",
                RequestPriority.HIGH,
                "Laptop",
                "Email"
        );
        ServiceRequest duplicateRequest = new ITRequest(
                "REQ-4001",
                "Wi-Fi issue",
                "Cannot connect to Wi-Fi.",
                RequestPriority.MEDIUM,
                "Phone",
                "Wi-Fi"
        );

        manager.addRequest(firstRequest);

        assertThrows(IllegalArgumentException.class, () ->
                manager.addRequest(duplicateRequest)
        );
    }

    @Test
    void replaceAllUpdatesNextGeneratedId() {
        RequestManager manager = new RequestManager();
        ArrayList<ServiceRequest> loadedRequests = new ArrayList<>();
        loadedRequests.add(new ITRequest(
                "REQ-5005",
                "Loaded request",
                "Loaded from storage.",
                RequestPriority.LOW,
                "Laptop",
                "Email"
        ));

        manager.replaceAll(loadedRequests);

        assertEquals("REQ-5006", manager.generateRequestId());
        assertFalse(manager.isEmpty());
    }

    @Test
    void updateRequestStatusUsesValidTransitionRules() {
        RequestManager manager = new RequestManager();
        ServiceRequest request = new ITRequest(
                manager.generateRequestId(),
                "Email issue",
                "Cannot access email.",
                RequestPriority.HIGH,
                "Laptop",
                "Email"
        );

        manager.addRequest(request);
        manager.updateRequestStatus(request.getRequestId(), RequestStatus.IN_PROGRESS);

        assertEquals(RequestStatus.IN_PROGRESS, request.getStatus());
        assertThrows(IllegalArgumentException.class, () ->
                manager.updateRequestStatus(request.getRequestId(), RequestStatus.CLOSED)
        );
    }
}
