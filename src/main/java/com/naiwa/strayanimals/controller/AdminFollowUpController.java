package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.model.FollowUpStatus;
import com.naiwa.strayanimals.service.FollowUpService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages for administrators: find late follow-ups and review the answers. */
@Controller
@RequestMapping("/admin/follow-ups")
public class AdminFollowUpController {

    private final FollowUpService followUpService;

    public AdminFollowUpController(FollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) FollowUpStatus status,
                       @RequestParam(defaultValue = "false") boolean overdue, Model model) {
        model.addAttribute("followUps", followUpService.search(status, overdue));
        model.addAttribute("overdueCount", followUpService.countOverdue());
        model.addAttribute("statuses", FollowUpStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("overdue", overdue);
        return "admin/followups/list";
    }

    @PostMapping("/{id}/review")
    public String review(@PathVariable Long id, @RequestParam boolean passed, RedirectAttributes redirect) {
        return change(id, () -> followUpService.review(id, passed), "The follow-up is reviewed.", redirect);
    }

    @PostMapping("/{id}/missed")
    public String markMissed(@PathVariable Long id, RedirectAttributes redirect) {
        return change(id, () -> followUpService.markMissed(id), "The follow-up is marked as a problem.", redirect);
    }

    /** Runs one step and goes back to the follow-up, with a message about the result. */
    private String change(Long id, Runnable step, String success, RedirectAttributes redirect) {
        try {
            step.run();
            redirect.addFlashAttribute("successMessage", success);
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/follow-ups/" + id;
    }
}
