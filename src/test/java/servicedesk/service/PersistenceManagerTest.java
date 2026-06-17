package servicedesk.service;

import servicedesk.model.RequestPriority;
import servicedesk.model.RequestStatus;
import servicedesk.model.ServiceRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceManagerTest {
    @TempDir
    Path tempDirectory;

    @Test
    void savesAndLoadsRequestsWithStatus() throws IOException {
        RequestFactory factory = new RequestFactory();
        PersistenceManager persistenceManager = new PersistenceManager();
        Path filePath = tempDirectory.resolve("requests.csv");

        ServiceRequest request = factory.createRequest(
                "IT",
                "REQ-6001",
                "Email, login issue",
                "Student cannot access email.",
                RequestPriority.HIGH,
                "Laptop",
                "Email"
        );
        request.updateStatus(RequestStatus.IN_PROGRESS);

        persistenceManager.saveRequests(List.of(request), filePath);
        List<ServiceRequest> loadedRequests = persistenceManager.loadRequests(filePath);

        assertEquals(1, loadedRequests.size());
        assertEquals("REQ-6001", loadedRequests.get(0).getRequestId());
        assertEquals(RequestStatus.IN_PROGRESS, loadedRequests.get(0).getStatus());
        assertEquals("Email, login issue", loadedRequests.get(0).getTitle());
    }

    @Test
    void loadingInvalidCsvThrowsClearError() throws IOException {
        PersistenceManager persistenceManager = new PersistenceManager();
        Path filePath = tempDirectory.resolve("broken.csv");

        Files.writeString(filePath,
                "type,id,title,description,priority,status,detailOne,detailTwo\n"
                        + "IT,REQ-1,Missing fields\n");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                persistenceManager.loadRequests(filePath)
        );

        assertTrue(exception.getMessage().contains("line 2"));
    }
}
