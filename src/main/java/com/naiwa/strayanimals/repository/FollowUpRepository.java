package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.FollowUp;
import com.naiwa.strayanimals.model.FollowUpStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** ORM access to the follow_ups table. */
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    /** "My follow-ups" page: the path goes from the follow-up to its application and applicant. */
    List<FollowUp> findByApplicationApplicantIdOrderByDueOn(Long applicantId);

    /**
     * List for administrators. A null value matches everything.
     * An overdue follow-up is still waiting and its due date is before the given day.
     */
    @Query("""
            select f from FollowUp f
            join fetch f.application a
            join fetch a.animal
            join fetch a.applicant
            where (:status is null or f.status = :status)
              and (:overdueOn is null or (f.status = FollowUpStatus.WAITING and f.dueOn < :overdueOn))
            order by f.dueOn
            """)
    List<FollowUp> search(FollowUpStatus status, LocalDate overdueOn);

    long countByStatusAndDueOnBefore(FollowUpStatus status, LocalDate day);
}
