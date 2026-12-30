package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

/** ORM access to the animals table. Spring Data writes the SQL. */
public interface AnimalRepository extends JpaRepository<Animal, Long> {
}
