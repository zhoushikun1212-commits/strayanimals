package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.RoleForm;
import com.naiwa.strayanimals.form.SuspensionForm;
import com.naiwa.strayanimals.model.Role;
import com.naiwa.strayanimals.model.User;
import com.naiwa.strayanimals.service.UserManagementService;
import com.naiwa.strayanimals.service.UserManagementService.Status;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserManagementService service;

    public AdminUserController(UserManagementService service) {
        this.service = service;
    }

    @ModelAttribute("roles")
    Role[] roles() {
        return Role.values();
    }

    @GetMapping
    public String list(@RequestParam(required = false) Role role,
                       @RequestParam(required = false) Status status, Model model) {
        model.addAttribute("accounts", service.search(role, status));
        model.addAttribute("statuses", Status.values());
        model.addAttribute("selectedRole", role);
        model.addAttribute("selectedStatus", status);
        return "admin/users/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        User account = service.get(id);
        model.addAttribute("account", account);
        model.addAttribute("self", service.adminId().equals(id));
        if (!model.containsAttribute("roleForm")) {
            model.addAttribute("roleForm", new RoleForm(account.getRole()));
        }
        if (!model.containsAttribute("suspensionForm")) {
            model.addAttribute("suspensionForm", new SuspensionForm(null));
        }
        return "admin/users/detail";
    }

    @PostMapping("/{id}/role")
    public String role(@PathVariable Long id, @Valid @ModelAttribute RoleForm roleForm,
                       BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            model.addAttribute("errorMessage", "Choose a valid role.");
            return detail(id, model);
        }
        return update(id, flash, () -> service.changeRole(id, roleForm.role()), "Role updated.");
    }

    @PostMapping("/{id}/disable")
    public String disable(@PathVariable Long id, RedirectAttributes flash) {
        return update(id, flash, () -> service.setActive(id, false), "Account disabled.");
    }

    @PostMapping("/{id}/enable")
    public String enable(@PathVariable Long id, RedirectAttributes flash) {
        return update(id, flash, () -> service.setActive(id, true), "Account enabled.");
    }

    @PostMapping("/{id}/suspend")
    public String suspend(@PathVariable Long id, @Valid @ModelAttribute SuspensionForm suspensionForm,
                          BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            model.addAttribute("errorMessage", "Check the suspension reason.");
            return detail(id, model);
        }
        return update(id, flash, () -> service.suspend(id, suspensionForm.reason()), "Adoption suspended.");
    }

    @PostMapping("/{id}/restore")
    public String restore(@PathVariable Long id, RedirectAttributes flash) {
        return update(id, flash, () -> service.restore(id), "Adoption eligibility restored.");
    }

    private String update(Long id, RedirectAttributes flash, Runnable action, String message) {
        try {
            action.run();
            flash.addFlashAttribute("successMessage", message);
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }
}
