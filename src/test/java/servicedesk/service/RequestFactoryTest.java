package servicedesk.service;

import servicedesk.model.ITRequest;
import servicedesk.model.LibraryRequest;
import servicedesk.model.RequestPriority;
import servicedesk.model.ServiceRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestFactoryTest {
    private final RequestFactory factory = new RequestFactory();

    @Test
    void createsCorrectRequestSubclass() {
        ServiceRequest itRequest = factory.createRequest(
                "IT",
                "REQ-3001",
                "Email issue",
                "Cannot access email.",
                RequestPriority.HIGH,
                "Laptop",
                "Email"
        );

        ServiceRequest libraryRequest = factory.createRequest(
                "Library",
                "REQ-3002",
                "Book issue",
                "Reserved book is missing.",
                RequestPriority.MEDIUM,
                "Java Basics",
                "LIB123"
        );

        assertInstanceOf(ITRequest.class, itRequest);
        assertInstanceOf(LibraryRequest.class, libraryRequest);
    }

    @Test
    void rejectsUnknownRequestType() {
        assertThrows(IllegalArgumentException.class, () ->
                factory.createRequest(
                        "Finance",
                        "REQ-3003",
                        "Payment issue",
                        "Student cannot see payment.",
                        RequestPriority.LOW,
                        "Tuition",
                        "Portal"
                )
        );
    }
}
