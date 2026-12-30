package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Role;
import com.naiwa.strayanimals.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** ORM access to the users table. */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Used at login. Spring Data writes the query from the method name. */
    Optional<User> findByEmail(String email);

    @Query("""
            select u from User u
            where (:role is null or u.role = :role)
              and (:active is null or u.active = :active)
              and (:eligible is null or u.canAdopt = :eligible)
            order by u.fullName, u.id
            """)
    List<User> searchAccounts(Role role, Boolean active, Boolean eligible);
}
