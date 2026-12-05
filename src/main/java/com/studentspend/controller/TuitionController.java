package com.studentspend.controller;

import java.time.YearMonth;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentspend.dto.TuitionForm;
import com.studentspend.entity.Tuition;
import com.studentspend.entity.User;
import com.studentspend.service.PageSupport;
import com.studentspend.service.TuitionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/tuition")
@RequiredArgsConstructor
public class TuitionController {

    private final PageSupport pageSupport;
    private final TuitionService tuitionService;

    @GetMapping
    public String list(Model model, Authentication authentication) {
        User user = pageSupport.currentUser(authentication);
        List<Tuition> tuitions = tuitionService.findAll(user);

        model.addAttribute("tuitions", tuitions);
        model.addAttribute("expectedIncome", tuitionService.totalExpected(tuitions));
        model.addAttribute("receivedIncome", tuitionService.totalReceived(tuitions));
        model.addAttribute("pendingIncome", tuitionService.totalPending(tuitions));
        model.addAttribute("paidCount",
                tuitions.stream().filter(Tuition::isPaidThisMonth).count());
        model.addAttribute("currentMonth", YearMonth.from(pageSupport.today()));

        pageSupport.addQuickExpenseForm(model);
        return "tuition/index";
    }

    @GetMapping("/new")
    public String newTuition(Model model) {
        model.addAttribute("tuitionForm", new TuitionForm());
        model.addAttribute("formMode", "add");
        pageSupport.addQuickExpenseForm(model);
        return "tuition/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("tuitionForm") TuitionForm form,
                         BindingResult bindingResult,
                         Model model,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        model.addAttribute("formMode", "add");
        if (bindingResult.hasErrors()) {
            pageSupport.addQuickExpenseForm(model);
            return "tuition/form";
        }

        User user = pageSupport.currentUser(authentication);
        tuitionService.create(user, form);
        redirectAttributes.addFlashAttribute("success", "Tuition batch added successfully.");
        return "redirect:/tuition";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, Authentication authentication) {
        User user = pageSupport.currentUser(authentication);
        Tuition tuition = tuitionService.requireOwned(user, id);
        model.addAttribute("tuitionForm", TuitionForm.from(tuition));
        model.addAttribute("formMode", "edit");
        model.addAttribute("tuitionId", id);
        pageSupport.addQuickExpenseForm(model);
        return "tuition/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("tuitionForm") TuitionForm form,
                         BindingResult bindingResult,
                         Model model,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        model.addAttribute("formMode", "edit");
        model.addAttribute("tuitionId", id);
        if (bindingResult.hasErrors()) {
            pageSupport.addQuickExpenseForm(model);
            return "tuition/form";
        }

        User user = pageSupport.currentUser(authentication);
        tuitionService.update(user, id, form);
        redirectAttributes.addFlashAttribute("success", "Tuition batch updated.");
        return "redirect:/tuition";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        User user = pageSupport.currentUser(authentication);
        tuitionService.delete(user, id);
        redirectAttributes.addFlashAttribute("success", "Tuition batch removed.");
        return "redirect:/tuition";
    }

    @PostMapping("/{id}/toggle-paid")
    public String togglePaid(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        User user = pageSupport.currentUser(authentication);
        boolean paid = tuitionService.togglePaid(user, id);
        redirectAttributes.addFlashAttribute("success",
                paid ? "Marked this month's tuition as received." : "Marked this month's tuition as pending.");
        return "redirect:/tuition";
    }

    @PostMapping("/{id}/add-class")
    public String addClass(@PathVariable Long id,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        User user = pageSupport.currentUser(authentication);
        tuitionService.incrementCompletedClasses(user, id);
        redirectAttributes.addFlashAttribute("success", "Class count updated.");
        return "redirect:/tuition";
    }

    @PostMapping("/{id}/reset-classes")
    public String resetClasses(@PathVariable Long id,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        User user = pageSupport.currentUser(authentication);
        tuitionService.resetCompletedClasses(user, id);
        redirectAttributes.addFlashAttribute("success", "Class counter reset for the new month.");
        return "redirect:/tuition";
    }
}
