package servicedesk.gui;

import servicedesk.model.ServiceRequest;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

// Adapter between ArrayList<ServiceRequest> and JTable.
public class RequestTableModel extends AbstractTableModel {
    private final String[] columnNames = {
            "ID", "Type", "Title", "Priority", "Status", "Details"
    };
    private final ArrayList<ServiceRequest> requests;

    public RequestTableModel() {
        this.requests = new ArrayList<>();
    }

    public void setRequests(List<ServiceRequest> newRequests) {
        requests.clear();

        if (newRequests != null) {
            requests.addAll(newRequests);
        }

        // Tells JTable to repaint itself with the latest request data.
        fireTableDataChanged();
    }

    public ServiceRequest getRequestAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= requests.size()) {
            return null;
        }

        return requests.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return requests.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ServiceRequest request = requests.get(rowIndex);

        // Each column pulls a different piece of data from the selected request.
        return switch (columnIndex) {
            case 0 -> request.getRequestId();
            case 1 -> request.getRequestType();
            case 2 -> request.getTitle();
            case 3 -> request.getPriority();
            case 4 -> request.getStatus();
            case 5 -> request.getAdditionalDetails();
            default -> "";
        };
    }
}
