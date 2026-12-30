package com.naiwa.strayanimals;

import com.naiwa.strayanimals.form.ReportForm;
import com.naiwa.strayanimals.model.*;
import com.naiwa.strayanimals.repository.*;
import com.naiwa.strayanimals.service.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {
    private final ReportRepository reports = mock(ReportRepository.class);
    private final AnimalRepository animals = mock(AnimalRepository.class);
    private final AdoptionApplicationRepository applications = mock(AdoptionApplicationRepository.class);
    private final UserService users = mock(UserService.class);
    private final PhotoService photos = mock(PhotoService.class);
    private final ReportService service = new ReportService(reports, animals, applications, users, photos);
    private final User reporter = new User();
    private final User admin = new User();
    private final Animal animal = new Animal();
    private final AdoptionApplication adoption = new AdoptionApplication();

    @BeforeEach
    void setup() {
        admin.setRole(Role.ADMIN);
        animal.setStatus("ADOPTED");
        adoption.setAnimal(animal);
        adoption.setApplicant(new User());
        when(users.getCurrentUser()).thenReturn(reporter);
        when(animals.findById(3L)).thenReturn(Optional.of(animal));
        when(applications.findByAnimalIdAndStatus(3L, ApplicationStatus.APPROVED))
                .thenReturn(List.of(adoption));
    }

    @Test
    void attachesApprovedApplicationAndAuthenticatedReporter() {
        var file = new MockMultipartFile("photo", new byte[]{1});
        when(photos.save(file)).thenReturn("photo.jpg");
        service.submit(3L, new ReportForm("x".repeat(1000), file));
        var saved = ArgumentCaptor.forClass(Report.class);
        verify(reports).save(saved.capture());
        Report report = saved.getValue();
        assertSame(adoption, report.getApplication());
        assertSame(reporter, report.getReporter());
        assertEquals(ReportStatus.OPEN, report.getStatus());
        assertEquals("photo.jpg", report.getPhotoPath());
    }

    @Test
    void rejectsInvalidDescriptionBeforeUpload() {
        for (String text : List.of(" ", "x".repeat(1001))) {
            assertThrows(IllegalArgumentException.class, () -> service.submit(3L, new ReportForm(text, null)));
        }
        verifyNoInteractions(photos, reports);
    }

    @Test
    void rejectsUnadoptedAndMissingAnimals() {
        animal.setStatus("AVAILABLE");
        assertThrows(IllegalStateException.class, () -> service.submit(3L, new ReportForm("Concern", null)));
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.animalName(8L))
                .getStatusCode().value());
        verifyNoInteractions(reports);
    }

    @Test
    void onlyAdminCanSeeReporterOrReview() {
        for (Role role : List.of(Role.ADOPTER, Role.VOLUNTEER)) {
            reporter.setRole(role);
            assertEquals(403, assertThrows(ResponseStatusException.class, () -> service.detail(1L))
                    .getStatusCode().value());
            assertThrows(ResponseStatusException.class, () -> service.review(1L, true, "Checked"));
        }
        verifyNoInteractions(reports);
    }

    @Test
    void bothDecisionsAreFinalAndDoNotSuspend() {
        when(users.getCurrentUser()).thenReturn(admin);
        for (boolean confirm : List.of(true, false)) {
            Report report = new Report(adoption, reporter, "Concern", null);
            when(reports.findForReview(1L)).thenReturn(Optional.of(report));
            service.review(1L, confirm, "Checked");
            assertThrows(IllegalStateException.class, () -> service.review(1L, !confirm, "Changed"));
            assertEquals(confirm ? ReportStatus.CONFIRMED : ReportStatus.DISMISSED, report.getStatus());
            assertSame(admin, report.getHandler());
            assertNotNull(report.getHandledAt());
            assertEquals("Checked", report.getAdminNote());
            assertTrue(adoption.getApplicant().isCanAdopt());
        }
    }

    @Test
    void invalidNotesLeaveReportOpen() {
        Report report = new Report(adoption, reporter, "Concern", null);
        assertThrows(IllegalArgumentException.class, () -> report.dismiss(admin, " "));
        assertThrows(IllegalArgumentException.class, () -> report.confirm(admin, "x".repeat(1001)));
        assertEquals(ReportStatus.OPEN, report.getStatus());
        assertNull(report.getHandler());
    }
}
