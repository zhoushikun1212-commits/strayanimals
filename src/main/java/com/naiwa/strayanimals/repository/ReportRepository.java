package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Report;
import com.naiwa.strayanimals.model.ReportStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ReportRepository extends JpaRepository<Report, Long> {
    long countByStatus(ReportStatus status);

    @Query("""
            select r from Report r join fetch r.application a join fetch a.animal
            where :status is null or r.status = :status
            order by r.createdAt desc, r.id desc
            """)
    List<Report> search(ReportStatus status);

    @EntityGraph(attributePaths = {"reporter", "handler", "application.animal", "application.applicant"})
    Optional<Report> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Report r where r.id = :id")
    Optional<Report> findForReview(Long id);
}
