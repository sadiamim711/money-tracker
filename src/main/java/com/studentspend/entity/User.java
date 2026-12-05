package com.studentspend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true, length = 190)
    private String email;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String password;

    @Column(length = 160)
    private String institution;

    @Column(length = 120)
    private String department;

    @Column(length = 60)
    private String semester;

    @Column(name = "weekly_goal", nullable = false)
    private Double weeklyGoal = 0.0;

    @Column(name = "monthly_budget", nullable = false)
    private Double monthlyBudget = 0.0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (weeklyGoal == null) {
            weeklyGoal = 0.0;
        }
        if (monthlyBudget == null) {
            monthlyBudget = 0.0;
        }
    }
}
