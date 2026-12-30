package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AnimalForm {

    @NotNull(message = "Please select a rescued case.")
    private Long rescueCaseId;

    @NotBlank(message = "Animal name is required.")
    @Size(max = 120, message = "Name must be at most 120 characters.")
    private String name;

    @NotBlank(message = "Species is required.")
    private String species;

    private String sex = "UNKNOWN";

    @PastOrPresent(message = "Birth date cannot be in the future.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @Size(max = 2000, message = "Description must be at most 2000 characters.")
    private String description;

    private List<Long> traitIds = new ArrayList<>();

    public Long getRescueCaseId() {
        return rescueCaseId;
    }

    public void setRescueCaseId(Long rescueCaseId) {
        this.rescueCaseId = rescueCaseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Long> getTraitIds() {
        return traitIds;
    }

    public void setTraitIds(List<Long> traitIds) {
        this.traitIds = (traitIds != null) ? traitIds : new ArrayList<>();
    }
}
