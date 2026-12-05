package com.studentspend.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentspend.dto.RegisterForm;
import com.studentspend.exception.DuplicateEmailException;
import com.studentspend.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String login(Authentication authentication, HttpServletRequest request) {
        if (isSignedIn(authentication)) {
            return "redirect:/dashboard";
        }
        // Make sure the CSRF token can be written before the response buffer flushes.
        request.getSession(true);
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model, HttpServletRequest request) {
        if (isSignedIn(authentication)) {
            return "redirect:/dashboard";
        }
        // The register page is long enough to commit the response before the CSRF
        // field is rendered, so create the session up front.
        request.getSession(true);
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        if (userService.emailExists(form.getEmail())) {
            bindingResult.rejectValue("email", "email.exists",
                    "An account with this email already exists");
            return "auth/register";
        }

        try {
            userService.register(form);
        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "email.exists", ex.getMessage());
            return "auth/register";
        }

        redirectAttributes.addFlashAttribute("success",
                "Your Money Tracker account is ready. Please sign in.");
        return "redirect:/login";
    }

    private boolean isSignedIn(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
