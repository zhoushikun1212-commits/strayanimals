package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.ReportReviewForm;
import com.naiwa.strayanimals.model.ReportStatus;
import com.naiwa.strayanimals.service.ReportService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {
    private final ReportService service;

    public AdminReportController(ReportService service) {
        this.service = service;
    }

    @ModelAttribute("reportLocale")
    public Locale reportLocale() {
        return Locale.ENGLISH;
    }

    @GetMapping
    public String list(@RequestParam(required = false) ReportStatus status, Model model) {
        model.addAttribute("counts", service.counts());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("reports", service.search(status));
        return "admin/reports/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("report", service.detail(id));
        if (!model.containsAttribute("reportReviewForm")) {
            model.addAttribute("reportReviewForm", new ReportReviewForm(null));
        }
        return "admin/reports/detail";
    }

    @PostMapping("/{id}/{action:confirm|dismiss}")
    public String review(@PathVariable Long id, @PathVariable String action,
                         @Valid @ModelAttribute ReportReviewForm reportReviewForm,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            model.addAttribute("errorMessage", "Check the review note.");
            return detail(id, model);
        }
        boolean confirm = "confirm".equals(action);
        try {
            service.review(id, confirm, reportReviewForm.note());
            flash.addFlashAttribute("successMessage", confirm ? "Report confirmed." : "Report dismissed.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/reports/" + id;
    }
}
