package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.ReportForm;
import com.naiwa.strayanimals.service.ReportService;
import jakarta.validation.Valid;
import java.io.UncheckedIOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/animals/{animalId}/report")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping
    public String form(@PathVariable Long animalId, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("animalId", animalId);
            model.addAttribute("animalName", service.animalName(animalId));
            if (!model.containsAttribute("reportForm")) {
                model.addAttribute("reportForm", new ReportForm(null, null));
            }
            return "reports/form";
        } catch (IllegalStateException ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/animals/" + animalId;
        }
    }

    @PostMapping
    public String submit(@PathVariable Long animalId, @Valid @ModelAttribute ReportForm reportForm,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        if (!errors.hasErrors()) {
            try {
                service.submit(animalId, reportForm);
                flash.addFlashAttribute("successMessage", "Your report was submitted for review.");
                return "redirect:/animals/" + animalId;
            } catch (IllegalArgumentException ex) {
                errors.rejectValue("photo", "invalidPhoto", ex.getMessage());
            } catch (UncheckedIOException ex) {
                errors.rejectValue("photo", "uploadFailed", "The photo could not be saved. Please try again.");
            } catch (IllegalStateException ex) {
                flash.addFlashAttribute("errorMessage", ex.getMessage());
                return "redirect:/animals/" + animalId;
            }
        }
        model.addAttribute("errorMessage", "Check the report and select your photo again if needed.");
        return form(animalId, model, flash);
    }
}
