package com.studentspend.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "expenses", indexes = {
        @Index(name = "idx_expense_user_date", columnList = "user_id, expense_date"),
        @Index(name = "idx_expense_user_category", columnList = "user_id, category")
})
@Getter
@Setter
@NoArgsConstructor
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExpenseCategory category;

    /**
     * Comma-separated category names for combined entries. Older or
     * single-category expenses may leave this empty and fall back to
     * {@link #category}.
     */
    @Column(length = 255)
    private String categories;

    @Column(length = 255)
    private String note;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    /**
     * Categories shown as badges in the UI. Combined entries keep their full
     * tag list; single entries fall back to the primary category.
     */
    public List<ExpenseCategory> getCategoryTags() {
        if (categories == null || categories.isBlank()) {
            return category == null ? List.of() : List.of(category);
        }
        return Arrays.stream(categories.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(ExpenseCategory::valueOf)
                .distinct()
                .toList();
    }

    public String getCategoryLabels() {
        return String.join(", ", getCategoryTags().stream()
                .map(ExpenseCategory::getLabel)
                .toList());
    }
}
