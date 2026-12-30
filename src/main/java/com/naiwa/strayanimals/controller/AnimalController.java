package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.model.Animal;
import com.naiwa.strayanimals.repository.AnimalRepository;
import com.naiwa.strayanimals.service.AnimalService;
import com.naiwa.strayanimals.service.AnimalTreatmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AnimalController {

    private final AnimalRepository animalRepository;
    private final AnimalService animalService;
    private final AnimalTreatmentService animalTreatmentService;

    public AnimalController(
            AnimalRepository animalRepository,
            AnimalService animalService,
            AnimalTreatmentService animalTreatmentService) {
        this.animalRepository = animalRepository;
        this.animalService = animalService;
        this.animalTreatmentService = animalTreatmentService;
    }

    @GetMapping("/animals")
    public String list(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) Long traitId,
            Model model) {
        model.addAttribute("animals", animalRepository.searchAnimals(null, species, traitId));
        model.addAttribute("traits", animalTreatmentService.getAllTraits());
        model.addAttribute("selectedSpecies", species != null ? species : "");
        model.addAttribute("selectedTraitId", traitId);
        return "animals/list";
    }

    @GetMapping("/animals/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Animal animal = animalService.getAnimalById(id);
        model.addAttribute("animal", animal);
        model.addAttribute("ageMonths", animalService.calculateAgeInMonths(animal.getBirthDate()));
        model.addAttribute("treatments", animalTreatmentService.getTreatmentsForAnimal(id));
        model.addAttribute("requiresNeuterAgreement", animalService.requiresNeuterAgreement(animal));
        return "animals/detail";
    }
}
