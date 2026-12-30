package com.naiwa.strayanimals.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "animals")
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 暂时先存 rescue_case_id 字段，等 ZHOU 合并 RescueCase 后可加上 @ManyToOne(fetch = FetchType.LAZY)
    @Column(name = "rescue_case_id", nullable = false)
    private Long rescueCaseId;

    @NotBlank(message = "Animal name is required")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String name;

    @NotBlank(message = "Species is required")
    @Column(nullable = false, length = 10)
    private String species; // CAT, DOG, OTHER

    @Column(nullable = false, length = 10)
    private String sex = "UNKNOWN"; // MALE, FEMALE, UNKNOWN

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @Size(max = 255)
    @Column(name = "photo_path", length = 255)
    private String photoPath;

    @Column(nullable = false, length = 20)
    private String status = "IN_CARE"; // IN_CARE, AVAILABLE, ADOPTED

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // 1:N 关联治疗记录，设置 LAZY + CascadeType.ALL + orphanRemoval = true
    @OneToMany(mappedBy = "animal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<AnimalTreatment> treatments = new ArrayList<>();

    // M:N 关联性格标签，通过 animal_traits 中间表维护，不级联删除 Trait
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "animal_traits",
        joinColumns = @JoinColumn(name = "animal_id"),
        inverseJoinColumns = @JoinColumn(name = "trait_id")
    )
    private Set<Trait> traits = new HashSet<>();

    public Animal() {
    }

    // 辅助方法：同步维护双向关联
    public void addTreatment(AnimalTreatment treatment) {
        treatments.add(treatment);
        treatment.setAnimal(this);
    }

    public void removeTreatment(AnimalTreatment treatment) {
        treatments.remove(treatment);
        treatment.setAnimal(null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<AnimalTreatment> getTreatments() {
        return treatments;
    }

    public void setTreatments(List<AnimalTreatment> treatments) {
        this.treatments = treatments;
    }

    public Set<Trait> getTraits() {
        return traits;
    }

    public void setTraits(Set<Trait> traits) {
        this.traits = traits;
    }
}