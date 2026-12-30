package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TreatmentRepository extends JpaRepository<Treatment, Long> {

    Optional<Treatment> findByNameIgnoreCase(String name);

    List<Treatment> findByRequiredTrue();
}
