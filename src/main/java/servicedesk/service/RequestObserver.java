package servicedesk.service;

import servicedesk.model.ServiceRequest;

import java.util.List;

// Observer Pattern: GUI classes can refresh themselves when request data changes.
public interface RequestObserver {
    void onRequestsChanged(List<ServiceRequest> requests);
}
