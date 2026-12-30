package com.naiwa.strayanimals.form;

import com.naiwa.strayanimals.model.AdoptionApplication;
import com.naiwa.strayanimals.model.HousingType;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Only fields that an applicant is allowed to change. */
public class AdoptionForm {
    @NotNull(message = "Choose where the animal will live.")
    private HousingType housingType;
    private boolean hasExperience;
    @Size(max = 200, message = "Use at most 200 characters.")
    private String currentPets;
    @NotBlank(message = "Explain why you want to adopt.")
    @Size(max = 1000, message = "Use at most 1,000 characters.")
    private String reason;
    @AssertTrue(message = "Please accept the adoption terms.")
    private boolean agreedTerms;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Future(message = "Choose a future date.")
    private LocalDate neuterDueOn;

    public static AdoptionForm from(AdoptionApplication a) {
        AdoptionForm f = new AdoptionForm();
        f.housingType = a.getHousingType();
        f.hasExperience = a.isHasExperience();
        f.currentPets = a.getCurrentPets();
        f.reason = a.getReason();
        f.agreedTerms = a.isAgreedTerms();
        f.neuterDueOn = a.getNeuterDueOn();
        return f;
    }

    public void applyTo(AdoptionApplication a, boolean needsDate) {
        a.setHousingType(housingType);
        a.setHasExperience(hasExperience);
        a.setCurrentPets(currentPets);
        a.setReason(reason.trim());
        a.setAgreedTerms(agreedTerms);
        a.setNeuterDueOn(needsDate ? neuterDueOn : null);
    }
    public HousingType getHousingType() { return housingType; }
    public void setHousingType(HousingType value) { housingType = value; }
    public boolean isHasExperience() { return hasExperience; }
    public void setHasExperience(boolean value) { hasExperience = value; }
    public String getCurrentPets() { return currentPets; }
    public void setCurrentPets(String value) { currentPets = value; }
    public String getReason() { return reason; }
    public void setReason(String value) { reason = value; }
    public boolean isAgreedTerms() { return agreedTerms; }
    public void setAgreedTerms(boolean value) { agreedTerms = value; }
    public LocalDate getNeuterDueOn() { return neuterDueOn; }
    public void setNeuterDueOn(LocalDate value) { neuterDueOn = value; }
}
