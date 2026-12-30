package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** ORM access to the users table. */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Used at login. Spring Data writes the query from the method name. */
    Optional<User> findByEmail(String email);
}
