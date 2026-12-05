package com.studentspend.config;

import java.util.Locale;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.studentspend.entity.ExpenseCategory;
import com.studentspend.entity.User;
import com.studentspend.service.UserService;

import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final UserService userService;

    @ModelAttribute
    public void addCommonAttributes(Model model, Authentication authentication) {
        model.addAttribute("categories", ExpenseCategory.values());

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            userService.findByEmail(authentication.getName()).ifPresent(user -> {
                model.addAttribute("currentUser", user);
                model.addAttribute("initials", initials(user));
            });
        }
    }

    private String initials(User user) {
        if (user.getFullName() == null || user.getFullName().isBlank()) {
            return "S";
        }
        String[] words = user.getFullName().trim().split("\\s+");
        String first = words[0].substring(0, 1);
        String second = words.length > 1 ? words[words.length - 1].substring(0, 1) : "";
        return (first + second).toUpperCase(Locale.ROOT);
    }
}
