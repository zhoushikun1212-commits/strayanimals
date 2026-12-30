package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.form.RescueForm;
import com.naiwa.strayanimals.model.CaseStatus;
import com.naiwa.strayanimals.model.RescueCase;
import com.naiwa.strayanimals.model.Role;
import com.naiwa.strayanimals.model.User;
import com.naiwa.strayanimals.repository.MonthCount;
import com.naiwa.strayanimals.repository.RescueCaseRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Rules for rescue cases: who can see, change and finish a case. */
@Service
public class RescueService {

    private final RescueCaseRepository rescueCaseRepository;
    private final UserService userService;
    private final PhotoService photoService;

    public RescueService(RescueCaseRepository rescueCaseRepository, UserService userService,
                         PhotoService photoService) {
        this.rescueCaseRepository = rescueCaseRepository;
        this.userService = userService;
        this.photoService = photoService;
    }

    /** The cases that the logged-in user reported. */
    public List<RescueCase> findMine() {
        return rescueCaseRepository.findByReporterIdOrderByReportedAtDesc(userService.getCurrentUser().getId());
    }

    /** All cases, for volunteers and administrators. */
    public List<RescueCase> search(CaseStatus status, String location) {
        return rescueCaseRepository.search(status, location.trim());
    }

    /** One case. An adopter can only open a case that he or she reported. */
    public RescueCase getVisibleCase(Long id) {
        RescueCase rescueCase = findCase(id);
        User user = userService.getCurrentUser();
        if (user.getRole() == Role.ADOPTER && !isReporter(rescueCase, user)) {
            throw new AccessDeniedException("This case belongs to another user.");
        }
        return rescueCase;
    }

    /** One case that the reporter can still change: nobody has taken it yet. */
    public RescueCase getEditableCase(Long id) {
        RescueCase rescueCase = findCase(id);
        if (!isReporter(rescueCase, userService.getCurrentUser())) {
            throw new AccessDeniedException("Only the reporter can change this case.");
        }
        if (rescueCase.getStatus() != CaseStatus.REPORTED) {
            throw new IllegalStateException("A volunteer has taken this case, so it can no longer be changed.");
        }
        return rescueCase;
    }

    @Transactional
    public RescueCase report(RescueForm form, MultipartFile photo) {
        RescueCase rescueCase = new RescueCase();
        rescueCase.setReporter(userService.getCurrentUser());
        fill(rescueCase, form, photo);
        return rescueCaseRepository.save(rescueCase);
    }

    @Transactional
    public void update(Long id, RescueForm form, MultipartFile photo) {
        fill(getEditableCase(id), form, photo);
    }

    @Transactional
    public void delete(Long id) {
        rescueCaseRepository.delete(getEditableCase(id));
    }

    @Transactional
    public void take(Long id) {
        findCase(id).assignTo(userService.getCurrentUser());
    }

    @Transactional
    public void markRescued(Long id) {
        getHandledCase(id).markRescued();
    }

    @Transactional
    public void close(Long id) {
        getHandledCase(id).close();
    }

    /** Summary report: the number of cases for every status, zero included. */
    public Map<CaseStatus, Long> countByStatus() {
        Map<CaseStatus, Long> counts = new LinkedHashMap<>();
        for (CaseStatus status : CaseStatus.values()) {
            counts.put(status, rescueCaseRepository.countByStatus(status));
        }
        return counts;
    }

    public List<MonthCount> countRescuedPerMonth() {
        return rescueCaseRepository.countRescuedPerMonth();
    }

    private RescueCase findCase(Long id) {
        return rescueCaseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Case not found"));
    }

    /** A case that was taken can only be finished by its own volunteer or by an administrator. */
    private RescueCase getHandledCase(Long id) {
        RescueCase rescueCase = findCase(id);
        User user = userService.getCurrentUser();
        User volunteer = rescueCase.getVolunteer();
        if (volunteer != null && !volunteer.getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new IllegalStateException("Another volunteer is handling this case.");
        }
        return rescueCase;
    }

    private boolean isReporter(RescueCase rescueCase, User user) {
        return rescueCase.getReporter().getId().equals(user.getId());
    }

    /** The old photo stays when no new photo was chosen. */
    private void fill(RescueCase rescueCase, RescueForm form, MultipartFile photo) {
        String photoName = photoService.save(photo);
        if (photoName != null) {
            rescueCase.setPhotoPath(photoName);
        }
        rescueCase.setLocation(form.getLocation().trim());
        rescueCase.setDescription(form.getDescription().trim());
    }
}
