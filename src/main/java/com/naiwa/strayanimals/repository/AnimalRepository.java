package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    // 按状态查询动物（例如查询所有 AVAILABLE 可领养的动物）
    List<Animal> findByStatusOrderByCreatedAtDesc(String status);

    // 按状态和物种筛选（利用数据库索引 ix_animals_status_species）
    List<Animal> findByStatusAndSpeciesOrderByCreatedAtDesc(String status, String species);

    // 查询某个救助案例关联的动物
    List<Animal> findByRescueCaseId(Long rescueCaseId);

    // 领养大厅多条件组合筛选（物种、性别、性格标签，支持任一条件为空）
    @Query("""
        SELECT DISTINCT a FROM Animal a
        LEFT JOIN a.traits t
        WHERE a.status = 'AVAILABLE'
          AND (:species IS NULL OR :species = '' OR a.species = :species)
          AND (:sex IS NULL OR :sex = '' OR a.sex = :sex)
          AND (:traitId IS NULL OR t.id = :traitId)
        ORDER BY a.createdAt DESC
    """)
    List<Animal> searchAvailableAnimals(
        @Param("species") String species,
        @Param("sex") String sex,
        @Param("traitId") Long traitId
    );
}