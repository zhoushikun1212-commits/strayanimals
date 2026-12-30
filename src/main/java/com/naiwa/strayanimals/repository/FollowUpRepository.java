package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.FollowUp;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** ORM access to the follow_ups table. */
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    /** "My follow-ups" page: the path goes from the follow-up to its application and applicant. */
    List<FollowUp> findByApplicationApplicantIdOrderByDueOn(Long applicantId);
}
