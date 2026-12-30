package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.repository.AnimalRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Controller: receives the request, asks the Model for data, picks the View. */
@Controller
public class AnimalController {

    private final AnimalRepository animalRepository;

    public AnimalController(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
    }

    @GetMapping("/animals")
    public String list(Model model) {
        model.addAttribute("animals", animalRepository.findAll());
        return "animals/list";
    }
}
