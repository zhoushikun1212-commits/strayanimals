package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class TreatmentRecordForm {

    @NotNull(message = "Please select a treatment.")
    private Long treatmentId;

    @NotNull(message = "Treatment date is required.")
    @PastOrPresent(message = "Treatment date cannot be in the future.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate treatedOn = LocalDate.now();

    @Size(max = 120, message = "Clinic name must be at most 120 characters.")
    private String clinic;

    @Size(max = 500, message = "Note must be at most 500 characters.")
    private String note;

    public Long getTreatmentId() {
        return treatmentId;
    }

    public void setTreatmentId(Long treatmentId) {
        this.treatmentId = treatmentId;
    }

    public LocalDate getTreatedOn() {
        return treatedOn;
    }

    public void setTreatedOn(LocalDate treatedOn) {
        this.treatedOn = treatedOn;
    }

    public String getClinic() {
        return clinic;
    }

    public void setClinic(String clinic) {
        this.clinic = clinic;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
