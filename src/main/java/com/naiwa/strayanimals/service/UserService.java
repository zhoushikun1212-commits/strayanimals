package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.form.RegisterForm;
import com.naiwa.strayanimals.model.User;
import com.naiwa.strayanimals.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Creates an adopter account. A new user can never choose a role. */
    @Transactional
    public void register(RegisterForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("This email already has an account.");
        }
        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPhone(form.getPhone());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        userRepository.save(user);
    }

    /** The user who is logged in. Use it to record the reporter, applicant or reviewer. */
    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Nobody is logged in."));
    }
}
