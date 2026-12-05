package com.studentspend.service;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.studentspend.dto.QuickExpenseForm;
import com.studentspend.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PageSupport {

    private final UserService userService;
    private final Clock clock;

    public User currentUser(Authentication authentication) {
        return userService.requireByEmail(authentication.getName());
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /**
     * Makes the shared quick-add expense modal available on a page.
     */
    public void addQuickExpenseForm(Model model) {
        if (!model.containsAttribute("quickExpenseForm")) {
            QuickExpenseForm form = new QuickExpenseForm();
            form.setExpenseDate(today());
            model.addAttribute("quickExpenseForm", form);
        }
    }
}
