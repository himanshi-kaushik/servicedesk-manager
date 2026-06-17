package servicedesk.service;

import servicedesk.model.RequestStatus;
import servicedesk.model.ServiceRequest;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Handles background request processing so the GUI does not freeze.
public class RequestProcessor {
    private final RequestManager requestManager;
    private final ExecutorService executorService;

    public RequestProcessor(RequestManager requestManager) {
        if (requestManager == null) {
            throw new IllegalArgumentException("Request manager cannot be null");
        }

        this.requestManager = requestManager;
        // A single worker thread is enough for this system and avoids complex race conditions.
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public void processRequestAsync(String requestId) {
        // Validate before starting the background task so the user gets immediate feedback.
        ServiceRequest request = requestManager.findById(requestId);

        if (request == null) {
            throw new IllegalArgumentException("Request was not found.");
        }

        if (request.getStatus() != RequestStatus.SUBMITTED
                && request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Only submitted or in-progress requests can be processed.");
        }

        // The actual work runs on the ExecutorService instead of the Swing event thread.
        executorService.submit(() -> processRequest(requestId));
    }

    private void processRequest(String requestId) {
        try {
            ServiceRequest request = requestManager.findById(requestId);

            if (request == null) {
                return;
            }

            if (request.getStatus() == RequestStatus.SUBMITTED) {
                // Simulate time passing while support staff begin work on the request.
                requestManager.updateRequestStatus(requestId, RequestStatus.IN_PROGRESS);
                Thread.sleep(2000);
            }

            request = requestManager.findById(requestId);

            if (request != null && request.getStatus() == RequestStatus.IN_PROGRESS) {
                // Simulate completion after the request has been processed.
                Thread.sleep(2000);
                requestManager.updateRequestStatus(requestId, RequestStatus.RESOLVED);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (IllegalArgumentException exception) {
            System.err.println("Processing stopped: " + exception.getMessage());
        }
    }

    public void shutdown() {
        executorService.shutdownNow();
    }
}
