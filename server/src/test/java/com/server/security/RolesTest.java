package com.server.security;

import com.server.model.entities.Role;
import com.server.model.entities.User;
import com.server.network.ClientSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolesTest {

    private static User userWithRole(String roleName) {
        User user = new User();
        user.setRole(new Role(1, roleName));
        return user;
    }

    @Test
    void adminIsDetectedByRoleName() {
        assertTrue(Roles.isAdmin(userWithRole("Admin")));
        assertTrue(Roles.isAdmin(userWithRole("admin")));
        assertFalse(Roles.isAdmin(userWithRole("User")));
        assertFalse(Roles.isAdmin(null));
    }

    @Test
    void sessionStartsAnonymous() {
        ClientSession session = new ClientSession();
        assertFalse(session.isAuthenticated());
        assertFalse(session.isAdmin());

        session.setUser(userWithRole("Admin"));
        assertTrue(session.isAuthenticated());
        assertTrue(session.isAdmin());
    }
}
