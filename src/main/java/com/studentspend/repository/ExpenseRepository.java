package com.studentspend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.studentspend.entity.Expense;
import com.studentspend.entity.User;
import com.studentspend.repository.projection.CategoryTotal;

public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

    Optional<Expense> findByIdAndUser(Long id, User user);

    List<Expense> findByUserAndExpenseDateOrderByCreatedAtDesc(User user, LocalDate expenseDate);

    List<Expense> findByUserAndExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(
            User user, LocalDate start, LocalDate end);

    @Query("""
            select coalesce(sum(e.amount), 0)
            from Expense e
            where e.user = :user and e.expenseDate between :start and :end
            """)
    Double sumByUserAndDateBetween(
            @Param("user") User user,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    @Query("""
            select e.category as category, sum(e.amount) as total
            from Expense e
            where e.user = :user and e.expenseDate between :start and :end
            group by e.category
            order by sum(e.amount) desc
            """)
    List<CategoryTotal> sumByCategoryBetween(
            @Param("user") User user,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);
}
