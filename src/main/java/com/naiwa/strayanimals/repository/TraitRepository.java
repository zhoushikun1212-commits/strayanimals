package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Trait;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TraitRepository extends JpaRepository<Trait, Long> {

    Optional<Trait> findByNameIgnoreCase(String name);

    List<Trait> findAllByOrderByNameAsc();
}