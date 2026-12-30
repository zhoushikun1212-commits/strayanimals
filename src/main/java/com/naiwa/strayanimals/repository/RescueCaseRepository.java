package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.CaseStatus;
import com.naiwa.strayanimals.model.RescueCase;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RescueCaseRepository extends JpaRepository<RescueCase, Long> {

    List<RescueCase> findByReporterIdOrderByReportedAtDesc(Long reporterId);

    /**
     * Search for volunteers. A null status and an empty location match every case.
     * "join fetch" loads both users in the same query, so the list does not cause N+1 queries.
     */
    @Query("""
            select c from RescueCase c
            join fetch c.reporter
            left join fetch c.volunteer
            where (:status is null or c.status = :status)
              and c.location like concat('%', :location, '%')
            order by c.reportedAt desc
            """)
    List<RescueCase> search(CaseStatus status, String location);

    long countByStatus(CaseStatus status);

    /** Summary report: how many cases were rescued in each month, newest month first. */
    @Query("""
            select new com.naiwa.strayanimals.repository.MonthCount(
                year(c.rescuedAt), month(c.rescuedAt), count(c))
            from RescueCase c
            where c.rescuedAt is not null
            group by year(c.rescuedAt), month(c.rescuedAt)
            order by year(c.rescuedAt) desc, month(c.rescuedAt) desc
            """)
    List<MonthCount> countRescuedPerMonth();
}
