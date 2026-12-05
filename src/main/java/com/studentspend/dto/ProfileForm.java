package com.studentspend.dto;

import com.studentspend.entity.User;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileForm {

    @NotBlank(message = "Full name is required")
    @Size(max = 120, message = "Name is too long")
    private String fullName;

    @NotBlank(message = "Institution is required")
    @Size(max = 160, message = "Institution name is too long")
    private String institution;

    @NotBlank(message = "Department is required")
    @Size(max = 120, message = "Department name is too long")
    private String department;

    @NotBlank(message = "Semester is required")
    @Size(max = 60, message = "Semester is too long")
    private String semester;

    @NotNull(message = "Weekly goal is required")
    @DecimalMin(value = "0.00", message = "Weekly goal cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Enter a valid amount")
    private Double weeklyGoal = 0.0;

    @NotNull(message = "Monthly budget is required")
    @DecimalMin(value = "0.00", message = "Monthly budget cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Enter a valid amount")
    private Double monthlyBudget = 0.0;

    public static ProfileForm from(User user) {
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setInstitution(user.getInstitution());
        form.setDepartment(user.getDepartment());
        form.setSemester(user.getSemester());
        form.setWeeklyGoal(user.getWeeklyGoal());
        form.setMonthlyBudget(user.getMonthlyBudget());
        return form;
    }
}
