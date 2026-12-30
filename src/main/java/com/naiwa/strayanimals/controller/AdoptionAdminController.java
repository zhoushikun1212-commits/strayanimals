package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.model.ApplicationStatus;
import com.naiwa.strayanimals.repository.ApplicationSummaryRepository;
import java.util.EnumMap;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdoptionAdminController {
    private final ApplicationSummaryRepository repository;

    public AdoptionAdminController(ApplicationSummaryRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/admin/applications")
    public String index(@RequestParam(defaultValue = "") String animal,
                        @RequestParam(required = false) ApplicationStatus status, Model model) {
        model.addAttribute("rows", repository.search(animal.trim(), status));
        model.addAttribute("animal", animal);
        model.addAttribute("selected", status);
        model.addAttribute("statuses", ApplicationStatus.values());
        return "admin/adoption/list";
    }

    @GetMapping("/admin/applications/statistics")
    public String statistics(Model model) {
        var counts = new EnumMap<ApplicationStatus, Long>(ApplicationStatus.class);
        for (var status : ApplicationStatus.values()) counts.put(status, 0L);
        for (var row : repository.totals()) counts.put(row.getStatus(), row.getTotal());
        long approved = counts.get(ApplicationStatus.APPROVED);
        long decided = approved + counts.get(ApplicationStatus.REJECTED);
        model.addAttribute("counts", counts);
        model.addAttribute("rate", decided == 0 ? "No decisions yet"
                : String.format(Locale.ROOT, "%.1f%%", approved * 100.0 / decided));
        return "admin/adoption/statistics";
    }
}
