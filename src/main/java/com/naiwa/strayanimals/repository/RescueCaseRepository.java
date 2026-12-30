package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.RescueCase;
import org.springframework.data.jpa.repository.JpaRepository;

/** ORM access to the rescue_cases table. */
public interface RescueCaseRepository extends JpaRepository<RescueCase, Long> {
}
