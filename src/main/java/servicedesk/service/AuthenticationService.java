package servicedesk.service;

import servicedesk.model.User;
import servicedesk.model.UserRole;

import java.util.HashMap;
import java.util.Map;

// Handles login checks separately from the GUI so the interface does not contain authentication logic.
public class AuthenticationService {
    private final Map<String, LoginRecord> users;

    public AuthenticationService() {
        this.users = new HashMap<>();
        // For this demo, these accounts are stored in memory.
        // A real system would normally store hashed passwords in a database.
        addUser("student", "student123", "Student User", UserRole.STUDENT);
        addUser("staff", "staff123", "Support Staff", UserRole.STAFF);
        addUser("admin", "admin123", "System Admin", UserRole.ADMIN);
    }

    public User login(String username, char[] password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        LoginRecord record = users.get(username.trim().toLowerCase());
        String enteredPassword = new String(password);

        // The entered username is matched to a stored record, then the password is compared.
        if (record == null || !record.password.equals(enteredPassword)) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return new User(record.username, record.displayName, record.role);
    }

    private void addUser(String username, String password, String displayName, UserRole role) {
        users.put(username.toLowerCase(), new LoginRecord(username, password, displayName, role));
    }

    // Small private class keeps the stored login fields grouped together.
    private static class LoginRecord {
        private final String username;
        private final String password;
        private final String displayName;
        private final UserRole role;

        private LoginRecord(String username, String password, String displayName, UserRole role) {
            this.username = username;
            this.password = password;
            this.displayName = displayName;
            this.role = role;
        }
    }
}
