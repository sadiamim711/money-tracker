package com.studentspend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentspend.dto.ProfileForm;
import com.studentspend.entity.User;
import com.studentspend.service.PageSupport;
import com.studentspend.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final PageSupport pageSupport;
    private final UserService userService;

    @GetMapping
    public String profile(Model model, Authentication authentication) {
        User user = pageSupport.currentUser(authentication);
        model.addAttribute("currentUser", user);
        model.addAttribute("profileForm", ProfileForm.from(user));
        pageSupport.addQuickExpenseForm(model);
        return "profile";
    }

    @PostMapping
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult bindingResult,
                                Model model,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", pageSupport.currentUser(authentication));
            pageSupport.addQuickExpenseForm(model);
            return "profile";
        }

        userService.updateProfile(authentication.getName(), form);
        redirectAttributes.addFlashAttribute("success", "Profile and budget goals updated.");
        return "redirect:/profile";
    }
}
