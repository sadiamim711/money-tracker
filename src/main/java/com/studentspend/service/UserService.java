package com.studentspend.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentspend.dto.ProfileForm;
import com.studentspend.dto.RegisterForm;
import com.studentspend.entity.User;
import com.studentspend.exception.DuplicateEmailException;
import com.studentspend.exception.ResourceNotFoundException;
import com.studentspend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public User requireByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found"));
    }

    public java.util.Optional<User> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    @Transactional
    public User register(RegisterForm form) {
        String email = normalizeEmail(form.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setInstitution(form.getInstitution().trim());
        user.setDepartment(form.getDepartment().trim());
        user.setSemester(form.getSemester().trim());
        user.setWeeklyGoal(0.0);
        user.setMonthlyBudget(0.0);
        return userRepository.save(user);
    }

    @Transactional
    public User updateProfile(String email, ProfileForm form) {
        User user = requireByEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setInstitution(form.getInstitution().trim());
        user.setDepartment(form.getDepartment().trim());
        user.setSemester(form.getSemester().trim());
        user.setWeeklyGoal(form.getWeeklyGoal());
        user.setMonthlyBudget(form.getMonthlyBudget());
        return userRepository.save(user);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmailIgnoreCase(normalizeEmail(email));
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
