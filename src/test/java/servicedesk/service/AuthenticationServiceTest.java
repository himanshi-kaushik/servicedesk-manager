package servicedesk.service;

import servicedesk.model.User;
import servicedesk.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationServiceTest {
    @Test
    void validLoginReturnsUserWithCorrectRole() {
        AuthenticationService authenticationService = new AuthenticationService();

        User user = authenticationService.login("admin", "admin123".toCharArray());

        assertEquals(UserRole.ADMIN, user.getRole());
        assertTrue(user.canRemoveRequests());
    }

    @Test
    void invalidLoginThrowsException() {
        AuthenticationService authenticationService = new AuthenticationService();

        assertThrows(IllegalArgumentException.class, () ->
                authenticationService.login("admin", "wrong".toCharArray())
        );
    }
}
