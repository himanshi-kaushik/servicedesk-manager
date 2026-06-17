package servicedesk.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.TableColumnModel;

import servicedesk.model.RequestPriority;
import servicedesk.model.RequestStatus;
import servicedesk.model.ServiceRequest;
import servicedesk.model.User;
import servicedesk.model.UserRole;
import servicedesk.service.PersistenceManager;
import servicedesk.service.RequestFactory;
import servicedesk.service.RequestManager;
import servicedesk.service.RequestProcessor;

// Main Swing window where users create, view, filter, update, save, and load requests
public class MainFrame extends JFrame {
    private final User loggedInUser;
    private final RequestManager requestManager;
    private final RequestFactory requestFactory;
    private final RequestProcessor requestProcessor;
    private final PersistenceManager persistenceManager;
    private final RequestTableModel tableModel;
    private final JTable requestTable;

    private final JComboBox<String> requestTypeCombo;
    private final JComboBox<RequestPriority> priorityCombo;
    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JLabel detailOneLabel;
    private final JTextField detailOneField;
    private final JLabel detailTwoLabel;
    private final JTextField detailTwoField;

    private final JTextField searchField;
    private final JComboBox<String> typeFilterCombo;
    private final JComboBox<String> statusFilterCombo;
    private final JComboBox<String> priorityFilterCombo;
    private final JComboBox<RequestStatus> newStatusCombo;

    public MainFrame() {
        // Default constructor is useful for quick GUI testing
        this(new User("guest", "Guest User", UserRole.ADMIN));
    }

    public MainFrame(User loggedInUser) {
        super("ServiceDesk Manager");

        this.loggedInUser = loggedInUser;
        this.requestManager = new RequestManager();
        this.requestFactory = new RequestFactory();
        this.requestProcessor = new RequestProcessor(requestManager);
        this.persistenceManager = new PersistenceManager();
        this.tableModel = new RequestTableModel();
        this.requestTable = new JTable(tableModel);

        this.requestTypeCombo = new JComboBox<>(new String[]{"IT", "Library", "Accommodation", "Facilities"});
        this.priorityCombo = new JComboBox<>(RequestPriority.values());
        this.titleField = new JTextField(22);
        this.descriptionArea = new JTextArea(4, 22);
        this.detailOneLabel = new JLabel();
        this.detailOneField = new JTextField(22);
        this.detailTwoLabel = new JLabel();
        this.detailTwoField = new JTextField(22);

        this.searchField = new JTextField(18);
        this.typeFilterCombo = new JComboBox<>(new String[]{"All", "IT", "Library", "Accommodation", "Facilities"});
        this.statusFilterCombo = new JComboBox<>(new String[]{"All", "SUBMITTED", "IN_PROGRESS", "RESOLVED", "CLOSED", "CANCELLED"});
        this.priorityFilterCombo = new JComboBox<>(new String[]{"All", "LOW", "MEDIUM", "HIGH"});
        this.newStatusCombo = new JComboBox<>(RequestStatus.values());

        configureFrame();
        buildLayout();
        connectEvents();

        // Observer Pattern: refresh the table automatically when request data changes
        requestManager.addObserver(requests -> SwingUtilities.invokeLater(this::refreshTable));
        updateDetailLabels();
        refreshTable();
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new java.awt.Dimension(900, 560));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                // Stop the background executor when the window closes
                requestProcessor.shutdown();
            }
        });
    }

    private void buildLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GuiTheme.stylePagePanel(mainPanel);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createFormPanel(), BorderLayout.WEST);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createActionPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        GuiTheme.stylePagePanel(panel);
        JLabel userLabel = new JLabel("Logged in as: " + loggedInUser);
        GuiTheme.styleTitle(userLabel, 14);
        JButton logoutButton = new JButton("Logout");
        GuiTheme.styleSecondaryButton(logoutButton);

        logoutButton.addActionListener(event -> {
            // Logging out closes this screen and returns to the login screen
            requestProcessor.shutdown();
            new LoginFrame().setVisible(true);
            dispose();
        });

        panel.add(userLabel, BorderLayout.WEST);
        panel.add(logoutButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createFormPanel() {
        // Form panel collects the common request fields and two type specific details
        JPanel panel = new JPanel(new GridBagLayout());
        GuiTheme.stylePanel(panel);
        panel.setBorder(GuiTheme.titledBorder("Create Request"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        addFormRow(panel, gbc, "Type", requestTypeCombo);
        addFormRow(panel, gbc, "Title", titleField);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Description"), gbc);

        gbc.gridx = 1;
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        panel.add(descriptionScroll, gbc);
        gbc.anchor = GridBagConstraints.CENTER;

        addFormRow(panel, gbc, "Priority", priorityCombo);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(detailOneLabel, gbc);
        gbc.gridx = 1;
        panel.add(detailOneField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(detailTwoLabel, gbc);
        gbc.gridx = 1;
        panel.add(detailTwoField, gbc);

        JButton addButton = new JButton("Add Request");
        JButton clearButton = new JButton("Clear");
        GuiTheme.styleButton(addButton);
        GuiTheme.styleSecondaryButton(clearButton);

        addButton.addActionListener(event -> addRequest());
        clearButton.addActionListener(event -> clearForm());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        GuiTheme.stylePanel(buttonPanel);
        buttonPanel.add(clearButton);
        buttonPanel.add(addButton);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        // Table panel displays the current filtered list of requests
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        GuiTheme.stylePanel(panel);
        panel.setBorder(GuiTheme.titledBorder("Requests"));

        requestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestTable.setAutoCreateRowSorter(true);
        requestTable.setRowHeight(24);
        GuiTheme.styleTable(requestTable);

        TableColumnModel columns = requestTable.getColumnModel();
        columns.getColumn(0).setPreferredWidth(85);
        columns.getColumn(1).setPreferredWidth(110);
        columns.getColumn(2).setPreferredWidth(220);
        columns.getColumn(3).setPreferredWidth(80);
        columns.getColumn(4).setPreferredWidth(110);
        columns.getColumn(5).setPreferredWidth(260);

        panel.add(createFilterPanel(), BorderLayout.NORTH);
        panel.add(new JScrollPane(requestTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFilterPanel() {
        // Filters are kept above the table so users can narrow down visible requests
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        GuiTheme.stylePanel(panel);

        JButton applyButton = new JButton("Apply");
        JButton resetButton = new JButton("Reset");
        GuiTheme.styleButton(applyButton);
        GuiTheme.styleSecondaryButton(resetButton);

        applyButton.addActionListener(event -> refreshTable());
        resetButton.addActionListener(event -> resetFilters());

        panel.add(new JLabel("Search"));
        panel.add(searchField);
        panel.add(new JLabel("Type"));
        panel.add(typeFilterCombo);
        panel.add(new JLabel("Status"));
        panel.add(statusFilterCombo);
        panel.add(new JLabel("Priority"));
        panel.add(priorityFilterCombo);
        panel.add(applyButton);
        panel.add(resetButton);

        return panel;
    }

    private JPanel createActionPanel() {
        // Action buttons apply to the currently selected request in the table
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        GuiTheme.stylePagePanel(panel);

        JButton updateStatusButton = new JButton("Update Status");
        JButton processButton = new JButton("Process Request");
        JButton removeButton = new JButton("Remove");
        JButton saveButton = new JButton("Save");
        JButton loadButton = new JButton("Load");
        GuiTheme.styleButton(updateStatusButton);
        GuiTheme.styleButton(processButton);
        GuiTheme.styleSecondaryButton(removeButton);
        GuiTheme.styleSecondaryButton(saveButton);
        GuiTheme.styleSecondaryButton(loadButton);

        updateStatusButton.addActionListener(event -> updateSelectedStatus());
        processButton.addActionListener(event -> processSelectedRequest());
        removeButton.addActionListener(event -> removeSelectedRequest());
        saveButton.addActionListener(event -> saveRequests());
        loadButton.addActionListener(event -> loadRequests());

        panel.add(new JLabel("New Status"));
        panel.add(newStatusCombo);
        panel.add(updateStatusButton);
        panel.add(processButton);
        panel.add(removeButton);
        panel.add(saveButton);
        panel.add(loadButton);

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, java.awt.Component component) {
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel label = new JLabel(labelText);
        GuiTheme.styleLabel(label);
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(component, gbc);
    }

    private void connectEvents() {
        requestTypeCombo.addActionListener(event -> updateDetailLabels());
        searchField.addActionListener(event -> refreshTable());
    }

    private void addRequest() {
        try {
            // Factory creates the correct subclass based on the selected request type
            ServiceRequest request = requestFactory.createRequest(
                    (String) requestTypeCombo.getSelectedItem(),
                    requestManager.generateRequestId(),
                    titleField.getText(),
                    descriptionArea.getText(),
                    (RequestPriority) priorityCombo.getSelectedItem(),
                    detailOneField.getText(),
                    detailTwoField.getText()
            );

            requestManager.addRequest(request);
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateSelectedStatus() {
        // Role check prevents students from updating workflow status
        if (!loggedInUser.canUpdateRequestStatus()) {
            showError("Only staff or admin users can update request status.");
            return;
        }

        ServiceRequest selectedRequest = getSelectedRequest();

        if (selectedRequest == null) {
            showError("Please select a request first.");
            return;
        }

        try {
            requestManager.updateRequestStatus(
                    selectedRequest.getRequestId(),
                    (RequestStatus) newStatusCombo.getSelectedItem()
            );
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void removeSelectedRequest() {
        // Only admins are allowed to delete requests
        if (!loggedInUser.canRemoveRequests()) {
            showError("Only admin users can remove requests.");
            return;
        }

        ServiceRequest selectedRequest = getSelectedRequest();

        if (selectedRequest == null) {
            showError("Please select a request first.");
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                "Remove request " + selectedRequest.getRequestId() + "?",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            requestManager.removeRequest(selectedRequest.getRequestId());
        }
    }

    private void processSelectedRequest() {
        // Background processing is restricted to staff/admin roles
        if (!loggedInUser.canUpdateRequestStatus()) {
            showError("Only staff or admin users can process requests.");
            return;
        }

        ServiceRequest selectedRequest = getSelectedRequest();

        if (selectedRequest == null) {
            showError("Please select a request first.");
            return;
        }

        try {
            requestProcessor.processRequestAsync(selectedRequest.getRequestId());
            JOptionPane.showMessageDialog(
                    this,
                    "Background processing started for " + selectedRequest.getRequestId() + ".",
                    "Processing Started",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private ServiceRequest getSelectedRequest() {
        int selectedRow = requestTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        // Convert table row index because sorting can change the visible row order
        int modelRow = requestTable.convertRowIndexToModel(selectedRow);
        return tableModel.getRequestAt(modelRow);
    }

    private void refreshTable() {
        // Start with all requests, then remove anything that does not match the filters
        List<ServiceRequest> filteredRequests = new ArrayList<>(requestManager.getAllRequests());
        String keyword = searchField.getText().trim().toLowerCase();
        String selectedType = (String) typeFilterCombo.getSelectedItem();
        String selectedStatus = (String) statusFilterCombo.getSelectedItem();
        String selectedPriority = (String) priorityFilterCombo.getSelectedItem();

        filteredRequests.removeIf(request -> !matchesFilters(
                request,
                keyword,
                selectedType,
                selectedStatus,
                selectedPriority
        ));

        tableModel.setRequests(filteredRequests);
    }

    private boolean matchesFilters(ServiceRequest request, String keyword,
                                   String selectedType, String selectedStatus,
                                   String selectedPriority) {
        // A request must match all active filters to stay visible in the table
        boolean matchesKeyword = keyword.isEmpty()
                || request.getRequestId().toLowerCase().contains(keyword)
                || request.getTitle().toLowerCase().contains(keyword)
                || request.getDescription().toLowerCase().contains(keyword)
                || request.getRequestType().toLowerCase().contains(keyword)
                || request.getAdditionalDetails().toLowerCase().contains(keyword);

        boolean matchesType = "All".equals(selectedType)
                || request.getRequestType().equalsIgnoreCase(selectedType);

        boolean matchesStatus = "All".equals(selectedStatus)
                || request.getStatus().name().equals(selectedStatus);

        boolean matchesPriority = "All".equals(selectedPriority)
                || request.getPriority().name().equals(selectedPriority);

        return matchesKeyword && matchesType && matchesStatus && matchesPriority;
    }

    private void resetFilters() {
        searchField.setText("");
        typeFilterCombo.setSelectedItem("All");
        statusFilterCombo.setSelectedItem("All");
        priorityFilterCombo.setSelectedItem("All");
        refreshTable();
    }

    private void clearForm() {
        titleField.setText("");
        descriptionArea.setText("");
        detailOneField.setText("");
        detailTwoField.setText("");
        priorityCombo.setSelectedItem(RequestPriority.LOW);
        requestTypeCombo.requestFocusInWindow();
    }

    private void updateDetailLabels() {
        String selectedType = (String) requestTypeCombo.getSelectedItem();

        // The last two form labels change because each request subclass needs different details
        if ("IT".equals(selectedType)) {
            detailOneLabel.setText("Device Type");
            detailTwoLabel.setText("System Name");
        } else if ("Library".equals(selectedType)) {
            detailOneLabel.setText("Book Title");
            detailTwoLabel.setText("Library Card");
        } else if ("Accommodation".equals(selectedType)) {
            detailOneLabel.setText("Room Number");
            detailTwoLabel.setText("Building Name");
        } else {
            detailOneLabel.setText("Location");
            detailTwoLabel.setText("Facility Type");
        }
    }

    private void saveRequests() {
        // JFileChooser lets the user decide where the CSV file should be saved.
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Requests");
        fileChooser.setSelectedFile(new File("requests.csv"));

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = ensureCsvExtension(fileChooser.getSelectedFile());

        try {
            persistenceManager.saveRequests(requestManager.getAllRequests(), selectedFile.toPath());
            JOptionPane.showMessageDialog(
                    this,
                    "Requests saved to " + selectedFile.getName() + ".",
                    "Save Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not save requests: " + exception.getMessage());
        }
    }

    private void loadRequests() {
        // Loaded CSV data replaces the current in-memory request list.
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Load Requests");

        int result = fileChooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();

        try {
            List<ServiceRequest> loadedRequests = persistenceManager.loadRequests(selectedFile.toPath());
            requestManager.replaceAll(loadedRequests);
            resetFilters();
            JOptionPane.showMessageDialog(
                    this,
                    loadedRequests.size() + " request(s) loaded from " + selectedFile.getName() + ".",
                    "Load Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not load requests: " + exception.getMessage());
        }
    }

    private File ensureCsvExtension(File selectedFile) {
        // Adds .csv automatically if the user types a filename without an extension.
        if (selectedFile.getName().toLowerCase().endsWith(".csv")) {
            return selectedFile;
        }

        return new File(selectedFile.getParentFile(), selectedFile.getName() + ".csv");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Input Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
