package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.ReviewForm;
import com.naiwa.strayanimals.service.AdoptionReviewService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/applications/{id}")
public class AdoptionReviewController {
    private final AdoptionReviewService reviews;

    public AdoptionReviewController(AdoptionReviewService reviews) {
        this.reviews = reviews;
    }

    @GetMapping
    public String details(@PathVariable Long id, @ModelAttribute ReviewForm reviewForm, Model model) {
        model.addAttribute("app", reviews.find(id));
        return "admin/adoption/review";
    }

    @PostMapping
    public String review(@PathVariable Long id, @Valid @ModelAttribute ReviewForm reviewForm,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            return details(id, reviewForm, model);
        }
        try {
            reviews.decide(id, reviewForm.getDecision(), reviewForm.getNote());
        } catch (IllegalStateException ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/applications/" + id;
        }
        flash.addFlashAttribute("successMessage", "APPROVE".equals(reviewForm.getDecision())
                ? "Application approved. Three follow-ups scheduled." : "Application rejected.");
        return "redirect:/admin/applications";
    }
}
