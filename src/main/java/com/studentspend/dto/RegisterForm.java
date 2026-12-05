package com.studentspend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterForm {

    @NotBlank(message = "Please tell us your full name")
    @Size(max = 120, message = "Name is too long")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 190, message = "Email is too long")
    private String email;

    @NotBlank(message = "Create a password")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;

    @NotBlank(message = "Institution is required")
    @Size(max = 160, message = "Institution name is too long")
    private String institution;

    @NotBlank(message = "Department is required")
    @Size(max = 120, message = "Department name is too long")
    private String department;

    @NotBlank(message = "Semester is required")
    @Size(max = 60, message = "Semester is too long")
    private String semester;

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordConfirmed() {
        return password != null && password.equals(confirmPassword);
    }
}
