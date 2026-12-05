package com.studentspend.dto;

import com.studentspend.entity.Tuition;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TuitionForm {

    @NotBlank(message = "Student or batch name is required")
    @Size(max = 120, message = "Name is too long")
    private String studentOrBatchName;

    @NotBlank(message = "Subject or class is required")
    @Size(max = 120, message = "Subject or class is too long")
    private String subjectOrClass;

    @NotNull(message = "Days per week is required")
    @Min(value = 1, message = "At least 1 day per week")
    @Max(value = 7, message = "Cannot exceed 7 days per week")
    private Integer daysPerWeek = 3;

    @NotNull(message = "Monthly salary is required")
    @DecimalMin(value = "0.01", message = "Salary must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Enter a valid amount")
    private Double monthlySalary;

    @NotNull(message = "Payment day is required")
    @Min(value = 1, message = "Choose a day between 1 and 31")
    @Max(value = 31, message = "Choose a day between 1 and 31")
    private Integer paymentDayOfMonth = 1;

    @NotNull(message = "Completed classes is required")
    @Min(value = 0, message = "Completed classes cannot be negative")
    @Max(value = 500, message = "Enter a realistic class count")
    private Integer completedClasses = 0;

    @NotNull(message = "Target classes is required")
    @Min(value = 1, message = "Target must be at least 1")
    @Max(value = 500, message = "Enter a realistic class count")
    private Integer targetClassesPerMonth = 12;

    public static TuitionForm from(Tuition tuition) {
        TuitionForm form = new TuitionForm();
        form.setStudentOrBatchName(tuition.getStudentOrBatchName());
        form.setSubjectOrClass(tuition.getSubjectOrClass());
        form.setDaysPerWeek(tuition.getDaysPerWeek());
        form.setMonthlySalary(tuition.getMonthlySalary());
        form.setPaymentDayOfMonth(tuition.getPaymentDayOfMonth());
        form.setCompletedClasses(tuition.getCompletedClasses());
        form.setTargetClassesPerMonth(tuition.getTargetClassesPerMonth());
        return form;
    }
}
