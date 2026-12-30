package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.AdoptionForm;
import com.naiwa.strayanimals.model.AdoptionApplication;
import com.naiwa.strayanimals.service.AdoptionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdoptionController {
    private final AdoptionService service;

    public AdoptionController(AdoptionService service) {
        this.service = service;
    }

    @GetMapping("/applications")
    public String list(Model model) {
        model.addAttribute("applications", service.mine());
        return "adoption/list";
    }

    @GetMapping("/applications/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("app", service.own(id));
        return "adoption/details";
    }

    @GetMapping({"/animals/{animalId}/apply", "/applications/{editId}/edit"})
    public String show(@PathVariable(required = false) Long animalId,
                       @PathVariable(required = false) Long editId, Model model) {
        AdoptionApplication app = service.prepare(animalId, editId);
        model.addAttribute("form", AdoptionForm.from(app));
        return display(app, model);
    }

    private String display(AdoptionApplication app, Model model) {
        model.addAttribute("animal", app.getAnimal());
        model.addAttribute("needsDate", service.needsDate(app.getAnimal()));
        model.addAttribute("applicationId", app.getId());
        model.addAttribute("editing", app.getId() != null);
        return "adoption/form";
    }

    @PostMapping({"/animals/{animalId}/apply", "/applications/{editId}/edit"})
    public String save(@PathVariable(required = false) Long animalId,
                       @PathVariable(required = false) Long editId,
                       @Valid @ModelAttribute("form") AdoptionForm form, BindingResult errors,
                       Model model, RedirectAttributes redirect) {
        AdoptionApplication app = service.prepare(animalId, editId);
        if (!errors.hasFieldErrors("neuterDueOn") && service.needsDate(app.getAnimal())
                && form.getNeuterDueOn() == null) {
            errors.rejectValue("neuterDueOn", "required", "Choose a planned neutering date.");
        }
        if (errors.hasErrors()) return display(app, model);
        service.save(animalId, editId, form);
        redirect.addFlashAttribute("successMessage", editId == null
                ? "Application submitted." : "Application updated.");
        return "redirect:/applications";
    }

    @PostMapping("/applications/{id}/withdraw")
    public String withdraw(@PathVariable Long id, RedirectAttributes redirect) {
        service.withdraw(id);
        redirect.addFlashAttribute("successMessage", "Application withdrawn.");
        return "redirect:/applications";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String unavailable(IllegalArgumentException error, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", error.getMessage());
        return "redirect:/applications";
    }
}

