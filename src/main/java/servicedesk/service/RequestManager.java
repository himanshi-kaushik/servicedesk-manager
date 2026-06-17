package servicedesk.service;

import servicedesk.model.RequestPriority;
import servicedesk.model.RequestStatus;
import servicedesk.model.ServiceRequest;

import java.util.ArrayList;
import java.util.List;

// Central service class that stores and manages all requests in memory.
public class RequestManager {
    private final ArrayList<ServiceRequest> requests;
    private final ArrayList<RequestObserver> observers;
    private int nextRequestNumber;

    public RequestManager() {
        this.requests = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.nextRequestNumber = 1001;
    }

    public synchronized String generateRequestId() {
        // Generated IDs start at REQ-1001 so they are readable and unique.
        String requestId = "REQ-" + nextRequestNumber;
        nextRequestNumber++;
        return requestId;
    }

    public synchronized void addRequest(ServiceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        // Duplicate IDs are rejected because each request must be uniquely identifiable.
        if (findById(request.getRequestId()) != null) {
            throw new IllegalArgumentException("Request ID already exists: " + request.getRequestId());
        }

        requests.add(request);
        updateNextRequestNumberFromId(request.getRequestId());
        notifyObservers();
    }

    public synchronized boolean removeRequest(String requestId) {
        ServiceRequest request = findById(requestId);

        if (request == null) {
            return false;
        }

        boolean removed = requests.remove(request);

        if (removed) {
            notifyObservers();
        }

        return removed;
    }

    public synchronized ServiceRequest findById(String requestId) {
        if (requestId == null) {
            return null;
        }

        for (ServiceRequest request : requests) {
            if (request.getRequestId().equalsIgnoreCase(requestId.trim())) {
                return request;
            }
        }

        return null;
    }

    public synchronized ArrayList<ServiceRequest> search(String keyword) {
        ArrayList<ServiceRequest> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        String normalisedKeyword = keyword.trim().toLowerCase();

        // Search checks common fields plus subclass-specific details.
        for (ServiceRequest request : requests) {
            if (request.getRequestId().toLowerCase().contains(normalisedKeyword)
                    || request.getTitle().toLowerCase().contains(normalisedKeyword)
                    || request.getDescription().toLowerCase().contains(normalisedKeyword)
                    || request.getRequestType().toLowerCase().contains(normalisedKeyword)
                    || request.getAdditionalDetails().toLowerCase().contains(normalisedKeyword)) {
                results.add(request);
            }
        }

        return results;
    }

    public synchronized ArrayList<ServiceRequest> filterByStatus(RequestStatus status) {
        ArrayList<ServiceRequest> results = new ArrayList<>();

        for (ServiceRequest request : requests) {
            if (request.getStatus() == status) {
                results.add(request);
            }
        }

        return results;
    }

    public synchronized ArrayList<ServiceRequest> filterByPriority(RequestPriority priority) {
        ArrayList<ServiceRequest> results = new ArrayList<>();

        for (ServiceRequest request : requests) {
            if (request.getPriority() == priority) {
                results.add(request);
            }
        }

        return results;
    }

    public synchronized ArrayList<ServiceRequest> filterByType(String requestType) {
        ArrayList<ServiceRequest> results = new ArrayList<>();

        if (requestType == null || requestType.trim().isEmpty()) {
            return results;
        }

        for (ServiceRequest request : requests) {
            if (request.getRequestType().equalsIgnoreCase(requestType.trim())) {
                results.add(request);
            }
        }

        return results;
    }

    public synchronized boolean updateRequestStatus(String requestId, RequestStatus newStatus) {
        ServiceRequest request = findById(requestId);

        if (request == null) {
            return false;
        }

        // The request object itself checks whether this status change is valid.
        request.updateStatus(newStatus);
        notifyObservers();
        return true;
    }

    public synchronized boolean updateRequestDetails(String requestId, String title,
                                        String description, RequestPriority priority) {
        ServiceRequest request = findById(requestId);

        if (request == null) {
            return false;
        }

        request.setTitle(title);
        request.setDescription(description);
        request.setPriority(priority);
        notifyObservers();
        return true;
    }

    public synchronized ArrayList<ServiceRequest> getAllRequests() {
        // Return a copy so other classes cannot directly modify the manager's internal list.
        return new ArrayList<>(requests);
    }

    public synchronized int getRequestCount() {
        return requests.size();
    }

    public synchronized boolean isEmpty() {
        return requests.isEmpty();
    }

    public synchronized void replaceAll(List<ServiceRequest> loadedRequests) {
        // Used after loading from CSV: replace current data with the loaded data.
        requests.clear();

        if (loadedRequests != null) {
            for (ServiceRequest request : loadedRequests) {
                if (request == null) {
                    throw new IllegalArgumentException("Loaded request list cannot contain null values");
                }

                if (findById(request.getRequestId()) != null) {
                    throw new IllegalArgumentException("Request ID already exists: " + request.getRequestId());
                }

                requests.add(request);
                updateNextRequestNumberFromId(request.getRequestId());
            }
        }

        notifyObservers();
    }

    public synchronized void addObserver(RequestObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }

        observers.add(observer);
    }

    public synchronized boolean removeObserver(RequestObserver observer) {
        return observers.remove(observer);
    }

    private synchronized void notifyObservers() {
        ArrayList<ServiceRequest> requestSnapshot = getAllRequests();

        // Each observer receives the latest list whenever data changes.
        for (RequestObserver observer : observers) {
            observer.onRequestsChanged(requestSnapshot);
        }
    }

    private void updateNextRequestNumberFromId(String requestId) {
        // Keeps future generated IDs higher than any IDs loaded from storage.
        if (requestId == null || !requestId.startsWith("REQ-")) {
            return;
        }

        try {
            int requestNumber = Integer.parseInt(requestId.substring(4));

            if (requestNumber >= nextRequestNumber) {
                nextRequestNumber = requestNumber + 1;
            }
        } catch (NumberFormatException ignored) {
            // Custom request IDs are allowed, but they do not affect generated numeric IDs.
        }
    }
}
