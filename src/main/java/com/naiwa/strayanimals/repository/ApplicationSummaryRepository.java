package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.AdoptionApplication;
import com.naiwa.strayanimals.model.ApplicationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Read-only queries for the administrator's list and statistics. */
public interface ApplicationSummaryRepository extends Repository<AdoptionApplication, Long> {
    @Query("""
            select a from AdoptionApplication a
            join fetch a.animal pet join fetch a.applicant
            where locate(lower(:animal), lower(pet.name)) > 0
            and (:status is null or a.status = :status)
            order by a.submittedAt desc, a.id desc
            """)
    List<AdoptionApplication> search(@Param("animal") String animal,
                                     @Param("status") ApplicationStatus status);

    interface Total {
        ApplicationStatus getStatus();
        Long getTotal();
    }

    @Query("select a.status as status, count(a) as total from AdoptionApplication a group by a.status")
    List<Total> totals();
}
