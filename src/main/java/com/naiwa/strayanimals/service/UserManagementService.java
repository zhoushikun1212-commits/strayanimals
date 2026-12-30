package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.model.Role;
import com.naiwa.strayanimals.model.User;
import com.naiwa.strayanimals.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UserManagementService {
    public enum Status { NORMAL, DISABLED, ADOPTION_SUSPENDED }

    private final UserRepository users;
    private final UserService session;

    public UserManagementService(UserRepository users, UserService session) {
        this.users = users;
        this.session = session;
    }

    public Long adminId() {
        User admin = session.getCurrentUser();
        if (!admin.isActive() || admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return admin.getId();
    }

    public List<User> search(Role role, Status status) {
        adminId();
        Boolean active = status == Status.NORMAL ? Boolean.TRUE
                : status == Status.DISABLED ? Boolean.FALSE : null;
        Boolean eligible = status == Status.NORMAL ? Boolean.TRUE
                : status == Status.ADOPTION_SUSPENDED ? Boolean.FALSE : null;
        return users.searchAccounts(role, active, eligible);
    }

    public User get(Long id) {
        adminId();
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void preventSelfChange(Long id) {
        if (adminId().equals(id)) {
            throw new IllegalArgumentException("You cannot disable your account or change your own role.");
        }
    }

    @Transactional
    public void changeRole(Long id, Role role) {
        preventSelfChange(id);
        if (role == null) {
            throw new IllegalArgumentException("Choose a role.");
        }
        get(id).setRole(role);
    }

    @Transactional
    public void setActive(Long id, boolean active) {
        if (!active) {
            preventSelfChange(id);
        }
        get(id).setActive(active);
    }

    @Transactional
    public void suspend(Long id, String reason) {
        User user = get(id);
        if (reason == null || reason.isBlank() || reason.length() > 500) {
            throw new IllegalArgumentException("Enter a reason of up to 500 characters.");
        }
        user.setCanAdopt(false);
        user.setSuspendReason(reason.strip());
    }

    @Transactional
    public void restore(Long id) {
        User user = get(id);
        user.setCanAdopt(true);
        user.setSuspendReason(null);
    }
}
