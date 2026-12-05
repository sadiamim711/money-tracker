package com.studentspend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tuitions", indexes = {
        @Index(name = "idx_tuition_user", columnList = "user_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Tuition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "student_or_batch_name", nullable = false, length = 120)
    private String studentOrBatchName;

    @Column(name = "subject_or_class", nullable = false, length = 120)
    private String subjectOrClass;

    @Column(name = "days_per_week", nullable = false)
    private Integer daysPerWeek = 0;

    @Column(name = "monthly_salary", nullable = false)
    private Double monthlySalary = 0.0;

    @Column(name = "payment_day_of_month", nullable = false)
    private Integer paymentDayOfMonth = 1;

    @Column(name = "is_paid_this_month", nullable = false)
    private boolean isPaidThisMonth = false;

    @Column(name = "completed_classes", nullable = false)
    private Integer completedClasses = 0;

    @Column(name = "target_classes_per_month", nullable = false)
    private Integer targetClassesPerMonth = 12;
}
