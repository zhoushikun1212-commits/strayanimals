package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.FollowUpForm;
import com.naiwa.strayanimals.service.FollowUpService;
import com.naiwa.strayanimals.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages for the adopter: see the planned follow-ups and answer them. */
@Controller
@RequestMapping("/follow-ups")
public class FollowUpController {

    private final FollowUpService followUpService;
    private final UserService userService;

    public FollowUpController(FollowUpService followUpService, UserService userService) {
        this.followUpService = followUpService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("followUps", followUpService.findMine());
        return "followups/list";
    }

    /** One follow-up. The adopter answers here, and an administrator reviews the answer here. */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @ModelAttribute("form") FollowUpForm form, Model model) {
        return showDetail(id, model);
    }

    @PostMapping("/{id}")
    public String submit(@PathVariable Long id, @Valid @ModelAttribute("form") FollowUpForm form, BindingResult result,
                         @RequestParam(required = false) MultipartFile photo, Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showDetail(id, model);
        }
        try {
            followUpService.submit(id, form, photo);
            redirect.addFlashAttribute("successMessage", "Thank you for the update.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return showDetail(id, model);
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/follow-ups/" + id;
    }

    private String showDetail(Long id, Model model) {
        model.addAttribute("followUp", followUpService.getVisibleFollowUp(id));
        model.addAttribute("currentUser", userService.getCurrentUser());
        return "followups/detail";
    }
}
