package com.naiwa.strayanimals.controller;

import com.naiwa.strayanimals.form.RegisterForm;
import com.naiwa.strayanimals.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Shows the log in and register pages. Spring Security handles POST /login and POST /logout itself. */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegister(@ModelAttribute("form") RegisterForm form) {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                userService.register(form);
                redirect.addFlashAttribute("successMessage", "Your account is ready. Please log in.");
                return "redirect:/login";
            } catch (IllegalArgumentException e) {
                result.rejectValue("email", "taken", e.getMessage());
            }
        }
        return "auth/register";
    }
}
