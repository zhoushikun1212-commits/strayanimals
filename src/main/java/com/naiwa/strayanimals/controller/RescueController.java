package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.RescueForm;
import com.naiwa.strayanimals.model.RescueCase;
import com.naiwa.strayanimals.service.RescueService;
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

/** Pages for the person who reports a stray animal. */
@Controller
@RequestMapping("/rescues")
public class RescueController {

    private final RescueService rescueService;
    private final UserService userService;

    public RescueController(RescueService rescueService, UserService userService) {
        this.rescueService = rescueService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("cases", rescueService.findMine());
        return "rescues/list";
    }

    /** One case, for its reporter and for every volunteer and administrator. */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("rescueCase", rescueService.getVisibleCase(id));
        model.addAttribute("currentUser", userService.getCurrentUser());
        return "rescues/detail";
    }

    @GetMapping("/new")
    public String showNew(@ModelAttribute("form") RescueForm form) {
        return "rescues/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") RescueForm form, BindingResult result,
                         @RequestParam(required = false) MultipartFile photo, Model model,
                         RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                RescueCase saved = rescueService.report(form, photo);
                redirect.addFlashAttribute("successMessage", "Thank you. A volunteer will look at your report.");
                return "redirect:/rescues/" + saved.getId();
            } catch (IllegalArgumentException e) {
                model.addAttribute("errorMessage", e.getMessage());
            }
        }
        return "rescues/form";
    }

    @GetMapping("/{id}/edit")
    public String showEdit(@PathVariable Long id, @ModelAttribute("form") RescueForm form, Model model,
                           RedirectAttributes redirect) {
        try {
            RescueCase rescueCase = rescueService.getEditableCase(id);
            form.setLocation(rescueCase.getLocation());
            form.setDescription(rescueCase.getDescription());
            model.addAttribute("rescueCase", rescueCase);
            return "rescues/form";
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/rescues/" + id;
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") RescueForm form, BindingResult result,
                         @RequestParam(required = false) MultipartFile photo, Model model,
                         RedirectAttributes redirect) {
        try {
            model.addAttribute("rescueCase", rescueService.getEditableCase(id));
            if (result.hasErrors()) {
                return "rescues/form";
            }
            rescueService.update(id, form, photo);
            redirect.addFlashAttribute("successMessage", "Your report was updated.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "rescues/form";
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/rescues/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            rescueService.delete(id);
            redirect.addFlashAttribute("successMessage", "Your report was deleted.");
            return "redirect:/rescues";
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/rescues/" + id;
        }
    }
}
