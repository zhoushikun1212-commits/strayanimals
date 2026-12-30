package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.form.FollowUpForm;
import com.naiwa.strayanimals.model.FollowUp;
import com.naiwa.strayanimals.model.FollowUpStatus;
import com.naiwa.strayanimals.model.Role;
import com.naiwa.strayanimals.model.User;
import com.naiwa.strayanimals.repository.FollowUpRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Rules for follow-ups. The three follow-ups are created when an application is approved. */
@Service
public class FollowUpService {

    private final FollowUpRepository followUpRepository;
    private final UserService userService;
    private final PhotoService photoService;

    public FollowUpService(FollowUpRepository followUpRepository, UserService userService,
                           PhotoService photoService) {
        this.followUpRepository = followUpRepository;
        this.userService = userService;
        this.photoService = photoService;
    }

    /** The follow-ups of the logged-in adopter, the next due date first. */
    public List<FollowUp> findMine() {
        return followUpRepository.findByApplicationApplicantIdOrderByDueOn(userService.getCurrentUser().getId());
    }

    /** All follow-ups, for administrators. */
    public List<FollowUp> search(FollowUpStatus status, boolean overdueOnly) {
        return followUpRepository.search(status, overdueOnly ? LocalDate.now() : null);
    }

    public long countOverdue() {
        return followUpRepository.countByStatusAndDueOnBefore(FollowUpStatus.WAITING, LocalDate.now());
    }

    /** R9: only the adopter and the administrators can open a follow-up. */
    public FollowUp getVisibleFollowUp(Long id) {
        FollowUp followUp = findFollowUp(id);
        User user = userService.getCurrentUser();
        if (user.getRole() != Role.ADMIN && !isAdopter(followUp, user)) {
            throw new AccessDeniedException("This follow-up belongs to another user.");
        }
        return followUp;
    }

    /** R9: only the adopter can answer, not even an administrator. */
    @Transactional
    public void submit(Long id, FollowUpForm form, MultipartFile photo) {
        FollowUp followUp = findFollowUp(id);
        if (!isAdopter(followUp, userService.getCurrentUser())) {
            throw new AccessDeniedException("Only the adopter can answer this follow-up.");
        }
        followUp.submit(form.getNote().trim(), photoService.save(photo));
    }

    @Transactional
    public void review(Long id, boolean passed) {
        findFollowUp(id).review(userService.getCurrentUser(), passed);
    }

    @Transactional
    public void markMissed(Long id) {
        findFollowUp(id).markMissed(userService.getCurrentUser());
    }

    private FollowUp findFollowUp(Long id) {
        return followUpRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Follow-up not found"));
    }

    private boolean isAdopter(FollowUp followUp, User user) {
        return followUp.getApplication().getApplicant().getId().equals(user.getId());
    }
}
