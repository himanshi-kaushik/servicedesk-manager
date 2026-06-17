package servicedesk.service;

import servicedesk.model.RequestPriority;
import servicedesk.model.RequestStatus;
import servicedesk.model.ServiceRequest;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Saves and loads requests using CSV files for simple persistent storage.
public class PersistenceManager {
    private static final String HEADER = "type,id,title,description,priority,status,detailOne,detailTwo";
    private final RequestFactory requestFactory;

    public PersistenceManager() {
        this.requestFactory = new RequestFactory();
    }

    public void saveRequests(List<ServiceRequest> requests, Path filePath) throws IOException {
        if (requests == null) {
            throw new IllegalArgumentException("Request list cannot be null");
        }

        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            // The header makes the file easier to understand if opened in Excel or a text editor.
            writer.write(HEADER);
            writer.newLine();

            for (ServiceRequest request : requests) {
                writer.write(toCsvLine(request));
                writer.newLine();
            }
        }
    }

    public ArrayList<ServiceRequest> loadRequests(Path filePath) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null");
        }

        if (!Files.exists(filePath)) {
            throw new IOException("File does not exist: " + filePath);
        }

        ArrayList<ServiceRequest> loadedRequests = new ArrayList<>();

        // try-with-resources closes the file automatically after reading.
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (lineNumber == 1 && HEADER.equals(line.trim())) {
                    continue;
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                loadedRequests.add(parseRequest(line, lineNumber));
            }
        }

        return loadedRequests;
    }

    private String toCsvLine(ServiceRequest request) {
        // Subclass details are stored in two generic columns so every request type fits one CSV format.
        return String.join(",",
                escapeCsv(request.getRequestType()),
                escapeCsv(request.getRequestId()),
                escapeCsv(request.getTitle()),
                escapeCsv(request.getDescription()),
                escapeCsv(request.getPriority().name()),
                escapeCsv(request.getStatus().name()),
                escapeCsv(request.getDetailOne()),
                escapeCsv(request.getDetailTwo())
        );
    }

    private ServiceRequest parseRequest(String line, int lineNumber) {
        try {
            // Convert one CSV row back into the correct ServiceRequest subclass.
            List<String> values = parseCsvLine(line);

            if (values.size() != 8) {
                throw new IllegalArgumentException(
                        "expected 8 values but found " + values.size());
            }

            RequestPriority priority = RequestPriority.valueOf(values.get(4).trim());
            RequestStatus status = RequestStatus.valueOf(values.get(5).trim());

            ServiceRequest request = requestFactory.createRequest(
                    values.get(0),
                    values.get(1),
                    values.get(2),
                    values.get(3),
                    priority,
                    values.get(6),
                    values.get(7)
            );

            request.restoreStatusFromStorage(status);
            return request;
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid request data on line " + lineNumber + ": " + exception.getMessage(),
                    exception
            );
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        // Quotes are doubled because that is how CSV represents a quote inside a field.
        String escaped = value
                .replace("\r\n", " ")
                .replace("\n", " ")
                .replace("\r", " ")
                .replace("\"", "\"\"");

        if (escaped.contains(",") || escaped.contains("\"")) {
            return "\"" + escaped + "\"";
        }

        return escaped;
    }

    private List<String> parseCsvLine(String line) {
        ArrayList<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean insideQuotes = false;

        // Manual parsing is used so commas inside quoted text do not split the value.
        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);

            if (character == '"') {
                if (insideQuotes && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    currentValue.append('"');
                    index++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (character == ',' && !insideQuotes) {
                values.add(currentValue.toString());
                currentValue.setLength(0);
            } else {
                currentValue.append(character);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("CSV line has an unclosed quoted value");
        }

        values.add(currentValue.toString());
        return values;
    }
}
