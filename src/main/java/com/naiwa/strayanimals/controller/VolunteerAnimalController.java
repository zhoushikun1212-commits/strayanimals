package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.AnimalForm;
import com.naiwa.strayanimals.form.TreatmentRecordForm;
import com.naiwa.strayanimals.model.Animal;
import com.naiwa.strayanimals.model.CaseStatus;
import com.naiwa.strayanimals.model.RescueCase;
import com.naiwa.strayanimals.model.Trait;
import com.naiwa.strayanimals.repository.AnimalRepository;
import com.naiwa.strayanimals.repository.RescueCaseRepository;
import com.naiwa.strayanimals.service.AnimalService;
import com.naiwa.strayanimals.service.AnimalTreatmentService;
import com.naiwa.strayanimals.service.PhotoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/volunteer/animals")
public class VolunteerAnimalController {

    private final AnimalRepository animalRepository;
    private final RescueCaseRepository rescueCaseRepository;
    private final AnimalService animalService;
    private final AnimalTreatmentService animalTreatmentService;
    private final PhotoService photoService;

    public VolunteerAnimalController(
            AnimalRepository animalRepository,
            RescueCaseRepository rescueCaseRepository,
            AnimalService animalService,
            AnimalTreatmentService animalTreatmentService,
            PhotoService photoService) {
        this.animalRepository = animalRepository;
        this.rescueCaseRepository = rescueCaseRepository;
        this.animalService = animalService;
        this.animalTreatmentService = animalTreatmentService;
        this.photoService = photoService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status,
                       @RequestParam(required = false) String species,
                       @RequestParam(required = false) Long traitId,
                       Model model) {
        List<Animal> animals = animalRepository.searchAnimals(status, species, traitId);
        Map<Long, List<String>> missingTreatmentsMap = new LinkedHashMap<>();
        for (Animal animal : animals) {
            missingTreatmentsMap.put(animal.getId(), animalService.getMissingRequiredTreatments(animal));
        }
        model.addAttribute("animals", animals);
        model.addAttribute("missingTreatmentsMap", missingTreatmentsMap);
        model.addAttribute("traits", animalTreatmentService.getAllTraits());
        model.addAttribute("inCareCount", animalRepository.countByStatus("IN_CARE"));
        model.addAttribute("availableCount", animalRepository.countByStatus("AVAILABLE"));
        model.addAttribute("adoptedCount", animalRepository.countByStatus("ADOPTED"));
        model.addAttribute("selectedStatus", status != null ? status : "");
        model.addAttribute("selectedSpecies", species != null ? species : "");
        model.addAttribute("selectedTraitId", traitId);
        return "volunteer/animals/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@ModelAttribute("form") AnimalForm form, Model model) {
        populateFormOptions(model);
        return "volunteer/animals/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") AnimalForm form,
                         BindingResult result,
                         @RequestParam(value = "photo", required = false) MultipartFile photo,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateFormOptions(model);
            return "volunteer/animals/form";
        }
        try {
            RescueCase rescueCase = rescueCaseRepository.findById(form.getRescueCaseId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected rescue case was not found."));
            String photoPath = photoService.save(photo);
            Animal animal = new Animal();
            animal.setRescueCase(rescueCase);
            animal.setName(form.getName().trim());
            animal.setSpecies(form.getSpecies());
            animal.setSex(form.getSex());
            animal.setBirthDate(form.getBirthDate());
            animal.setDescription(form.getDescription());
            animal.setPhotoPath(photoPath);
            Animal saved = animalService.createAnimal(animal, form.getTraitIds());
            redirect.addFlashAttribute("successMessage", "Animal record created.");
            return "redirect:/volunteer/animals/" + saved.getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            populateFormOptions(model);
            return "volunteer/animals/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("treatmentForm")) {
            model.addAttribute("treatmentForm", new TreatmentRecordForm());
        }
        populateDetailModel(id, model);
        return "volunteer/animals/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Animal animal = animalService.getAnimalById(id);
        AnimalForm form = new AnimalForm();
        if (animal.getRescueCase() != null) {
            form.setRescueCaseId(animal.getRescueCase().getId());
        }
        form.setName(animal.getName());
        form.setSpecies(animal.getSpecies());
        form.setSex(animal.getSex());
        form.setBirthDate(animal.getBirthDate());
        form.setDescription(animal.getDescription());
        form.setTraitIds(animal.getTraits().stream().map(Trait::getId).toList());
        model.addAttribute("form", form);
        model.addAttribute("animal", animal);
        populateFormOptions(model);
        return "volunteer/animals/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") AnimalForm form,
                         BindingResult result,
                         @RequestParam(value = "photo", required = false) MultipartFile photo,
                         Model model,
                         RedirectAttributes redirect) {
        Animal existing = animalService.getAnimalById(id);
        if (result.hasErrors()) {
            model.addAttribute("animal", existing);
            populateFormOptions(model);
            return "volunteer/animals/form";
        }
        try {
            String photoPath = photoService.save(photo);
            Animal updated = new Animal();
            updated.setName(form.getName().trim());
            updated.setSpecies(form.getSpecies());
            updated.setSex(form.getSex());
            updated.setBirthDate(form.getBirthDate());
            updated.setDescription(form.getDescription());
            updated.setPhotoPath(photoPath);
            animalService.updateAnimal(id, updated, form.getTraitIds());
            redirect.addFlashAttribute("successMessage", "Animal record updated.");
            return "redirect:/volunteer/animals/" + id;
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("animal", existing);
            model.addAttribute("errorMessage", e.getMessage());
            populateFormOptions(model);
            return "volunteer/animals/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            animalService.deleteAnimal(id);
            redirect.addFlashAttribute("successMessage", "Animal record deleted.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMessage", "Cannot delete this animal record because it is linked to existing records.");
        }
        return "redirect:/volunteer/animals";
    }

    @PostMapping("/{id}/available")
    public String markAsAvailable(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            animalService.markAsAvailable(id);
            redirect.addFlashAttribute("successMessage", "Animal is now marked as available for adoption.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/volunteer/animals/" + id;
    }

    @PostMapping("/{id}/treatments")
    public String addTreatment(@PathVariable Long id,
                               @Valid @ModelAttribute("treatmentForm") TreatmentRecordForm treatmentForm,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateDetailModel(id, model);
            return "volunteer/animals/detail";
        }
        try {
            animalTreatmentService.recordTreatment(
                    id, treatmentForm.getTreatmentId(), treatmentForm.getTreatedOn(),
                    treatmentForm.getClinic(), treatmentForm.getNote());
            redirect.addFlashAttribute("successMessage", "Treatment record added.");
            return "redirect:/volunteer/animals/" + id;
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            populateDetailModel(id, model);
            return "volunteer/animals/detail";
        }
    }

    @PostMapping("/{id}/treatments/{recordId}/delete")
    public String deleteTreatment(@PathVariable Long id, @PathVariable Long recordId, RedirectAttributes redirect) {
        try {
            animalTreatmentService.deleteTreatmentRecord(recordId);
            redirect.addFlashAttribute("successMessage", "Treatment record deleted.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/volunteer/animals/" + id;
    }

    private void populateFormOptions(Model model) {
        List<RescueCase> rescuedCases = rescueCaseRepository.findAll().stream()
                .filter(rc -> rc.getStatus() == CaseStatus.RESCUED)
                .toList();
        model.addAttribute("rescuedCases", rescuedCases);
        model.addAttribute("traits", animalTreatmentService.getAllTraits());
    }

    private void populateDetailModel(Long id, Model model) {
        Animal animal = animalService.getAnimalById(id);
        model.addAttribute("animal", animal);
        model.addAttribute("ageMonths", animalService.calculateAgeInMonths(animal.getBirthDate()));
        model.addAttribute("missingTreatments", animalService.getMissingRequiredTreatments(animal));
        model.addAttribute("canMarkAvailable", "IN_CARE".equals(animal.getStatus()) && animalService.hasCompletedRequiredTreatments(animal));
        model.addAttribute("treatments", animalTreatmentService.getTreatmentsForAnimal(id));
        model.addAttribute("allTreatments", animalTreatmentService.getAllTreatments());
    }
}
