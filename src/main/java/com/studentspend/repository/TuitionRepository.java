package com.studentspend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentspend.entity.Tuition;
import com.studentspend.entity.User;

public interface TuitionRepository extends JpaRepository<Tuition, Long> {

    List<Tuition> findByUserOrderByStudentOrBatchNameAscIdAsc(User user);

    Optional<Tuition> findByIdAndUser(Long id, User user);
}
