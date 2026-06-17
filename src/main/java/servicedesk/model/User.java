package servicedesk.model;

// Represents the person currently logged into the system.
public class User {
    private final String username;
    private final String displayName;
    private final UserRole role;

    public User(String username, String displayName, UserRole role) {
        this.username = ServiceRequest.validateText(username, "Username");
        this.displayName = ServiceRequest.validateText(displayName, "Display name");

        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean canUpdateRequestStatus() {
        // Staff and admins can progress requests, but students cannot.
        return role == UserRole.STAFF || role == UserRole.ADMIN;
    }

    public boolean canRemoveRequests() {
        // Removing requests is restricted to the admin role.
        return role == UserRole.ADMIN;
    }

    @Override
    public String toString() {
        return displayName + " (" + role + ")";
    }
}
