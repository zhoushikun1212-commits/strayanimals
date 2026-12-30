package com.naiwa.strayanimals.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
@Table(
    name = "animal_treatments",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_animal_treatment_day",
        columnNames = {"animal_id", "treatment_id", "treated_on"}
    )
)
public class AnimalTreatment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LAZY must be set explicitly, because @ManyToOne is EAGER by default
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "treatment_id", nullable = false)
    private Treatment treatment;

    @NotNull(message = "Treatment date is required")
    @Column(name = "treated_on", nullable = false)
    private LocalDate treatedOn;

    @Size(max = 100)
    @Column(length = 100)
    private String clinic;

    @Size(max = 500)
    @Column(length = 500)
    private String note;

    public AnimalTreatment() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public Treatment getTreatment() {
        return treatment;
    }

    public void setTreatment(Treatment treatment) {
        this.treatment = treatment;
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