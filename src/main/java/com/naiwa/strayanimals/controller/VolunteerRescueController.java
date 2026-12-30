package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.model.CaseStatus;
import com.naiwa.strayanimals.service.RescueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages for volunteers and administrators: search the cases, handle them and see the summary. */
@Controller
@RequestMapping("/volunteer/rescues")
public class VolunteerRescueController {

    private final RescueService rescueService;

    public VolunteerRescueController(RescueService rescueService) {
        this.rescueService = rescueService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) CaseStatus status,
                       @RequestParam(defaultValue = "") String location, Model model) {
        model.addAttribute("cases", rescueService.search(status, location));
        model.addAttribute("statuses", CaseStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("location", location);
        return "volunteer/rescues/list";
    }

    @GetMapping("/summary")
    public String summary(Model model) {
        model.addAttribute("statusCounts", rescueService.countByStatus());
        model.addAttribute("monthCounts", rescueService.countRescuedPerMonth());
        return "volunteer/rescues/summary";
    }

    @PostMapping("/{id}/take")
    public String take(@PathVariable Long id, RedirectAttributes redirect) {
        return change(id, () -> rescueService.take(id), "You are now handling this case.", redirect);
    }

    @PostMapping("/{id}/rescued")
    public String markRescued(@PathVariable Long id, RedirectAttributes redirect) {
        return change(id, () -> rescueService.markRescued(id), "The animal is marked as rescued.", redirect);
    }

    @PostMapping("/{id}/close")
    public String close(@PathVariable Long id, RedirectAttributes redirect) {
        return change(id, () -> rescueService.close(id), "The case is closed.", redirect);
    }

    /** Runs one step and goes back to the case, with a message about the result. */
    private String change(Long id, Runnable step, String success, RedirectAttributes redirect) {
        try {
            step.run();
            redirect.addFlashAttribute("successMessage", success);
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/rescues/" + id;
    }
}
