package com.naiwa.strayanimals;

import com.naiwa.strayanimals.model.Role;
import com.naiwa.strayanimals.model.User;
import com.naiwa.strayanimals.repository.UserRepository;
import com.naiwa.strayanimals.service.UserManagementService;
import com.naiwa.strayanimals.service.UserManagementService.Status;
import com.naiwa.strayanimals.service.UserService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserManagementServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final UserService session = mock(UserService.class);
    private final UserManagementService service = new UserManagementService(users, session);
    private final User account = new User();

    @BeforeEach
    void setup() {
        User admin = mock(User.class);
        when(admin.getId()).thenReturn(1L);
        when(admin.isActive()).thenReturn(true);
        when(admin.getRole()).thenReturn(Role.ADMIN);
        when(session.getCurrentUser()).thenReturn(admin);
        when(users.findById(2L)).thenReturn(Optional.of(account));
    }

    @Test
    void protectsOwnRoleAndLogin() {
        assertThrows(IllegalArgumentException.class, () -> service.changeRole(1L, Role.ADOPTER));
        assertThrows(IllegalArgumentException.class, () -> service.setActive(1L, false));
    }

    @Test
    void suspensionKeepsLoginAndRestoreClearsReason() {
        service.suspend(2L, "a".repeat(500));
        assertTrue(account.isActive());
        assertFalse(account.isCanAdopt());
        assertEquals(500, account.getSuspendReason().length());
        service.restore(2L);
        assertTrue(account.isCanAdopt());
        assertNull(account.getSuspendReason());
    }

    @Test
    void rejectsInvalidReasons() {
        assertThrows(IllegalArgumentException.class, () -> service.suspend(2L, "  "));
        assertThrows(IllegalArgumentException.class, () -> service.suspend(2L, "x".repeat(501)));
        assertTrue(account.isCanAdopt());
    }

    @Test
    void roleAndLoginAreIndependentOfEligibility() {
        service.changeRole(2L, Role.VOLUNTEER);
        service.setActive(2L, false);
        assertFalse(account.isActive());
        assertTrue(account.isCanAdopt());
        service.setActive(2L, true);
        assertTrue(account.isActive());
        assertEquals(Role.VOLUNTEER, account.getRole());
    }

    @Test
    void combinesRoleAndStatus() {
        service.search(Role.ADMIN, Status.NORMAL);
        verify(users).searchAccounts(Role.ADMIN, true, true);
        service.search(null, Status.DISABLED);
        verify(users).searchAccounts(null, false, null);
        service.search(null, Status.ADOPTION_SUSPENDED);
        verify(users).searchAccounts(null, null, false);
    }

    @Test
    void missingAccountReturns404() {
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.get(9L))
                .getStatusCode().value());
    }
}
