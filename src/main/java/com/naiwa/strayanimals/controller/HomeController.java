package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.service.AnimalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Shows the home page with the newest animals that are ready for adoption. */
@Controller
public class HomeController {

    private static final int ANIMALS_SHOWN = 2;

    private final AnimalService animalService;

    public HomeController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("animals", animalService.getAnimalsByStatus("AVAILABLE").stream()
                .limit(ANIMALS_SHOWN)
                .toList());
        return "index";
    }
}
