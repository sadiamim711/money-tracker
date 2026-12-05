package com.studentspend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentspend.dto.TuitionForm;
import com.studentspend.entity.Tuition;
import com.studentspend.entity.User;
import com.studentspend.exception.ResourceNotFoundException;
import com.studentspend.repository.TuitionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TuitionService {

    private final TuitionRepository tuitionRepository;

    @Transactional(readOnly = true)
    public List<Tuition> findAll(User user) {
        return tuitionRepository.findByUserOrderByStudentOrBatchNameAscIdAsc(user);
    }

    @Transactional(readOnly = true)
    public Tuition requireOwned(User user, Long id) {
        return tuitionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Tuition batch not found"));
    }

    @Transactional
    public Tuition create(User user, TuitionForm form) {
        Tuition tuition = new Tuition();
        tuition.setUser(user);
        applyForm(tuition, form);
        return tuitionRepository.save(tuition);
    }

    @Transactional
    public Tuition update(User user, Long id, TuitionForm form) {
        Tuition tuition = requireOwned(user, id);
        applyForm(tuition, form);
        return tuitionRepository.save(tuition);
    }

    @Transactional
    public void delete(User user, Long id) {
        tuitionRepository.delete(requireOwned(user, id));
    }

    @Transactional
    public boolean togglePaid(User user, Long id) {
        Tuition tuition = requireOwned(user, id);
        tuition.setPaidThisMonth(!tuition.isPaidThisMonth());
        return tuition.isPaidThisMonth();
    }

    @Transactional
    public void incrementCompletedClasses(User user, Long id) {
        Tuition tuition = requireOwned(user, id);
        int current = tuition.getCompletedClasses() == null ? 0 : tuition.getCompletedClasses();
        tuition.setCompletedClasses(current + 1);
    }

    @Transactional
    public void resetCompletedClasses(User user, Long id) {
        Tuition tuition = requireOwned(user, id);
        tuition.setCompletedClasses(0);
    }

    public double totalExpected(List<Tuition> tuitions) {
        return tuitions.stream()
                .mapToDouble(t -> t.getMonthlySalary() == null ? 0.0 : t.getMonthlySalary())
                .sum();
    }

    public double totalReceived(List<Tuition> tuitions) {
        return tuitions.stream()
                .filter(Tuition::isPaidThisMonth)
                .mapToDouble(t -> t.getMonthlySalary() == null ? 0.0 : t.getMonthlySalary())
                .sum();
    }

    public double totalPending(List<Tuition> tuitions) {
        return totalExpected(tuitions) - totalReceived(tuitions);
    }

    private void applyForm(Tuition tuition, TuitionForm form) {
        tuition.setStudentOrBatchName(form.getStudentOrBatchName().trim());
        tuition.setSubjectOrClass(form.getSubjectOrClass().trim());
        tuition.setDaysPerWeek(form.getDaysPerWeek());
        tuition.setMonthlySalary(form.getMonthlySalary());
        tuition.setPaymentDayOfMonth(form.getPaymentDayOfMonth());
        tuition.setCompletedClasses(form.getCompletedClasses());
        tuition.setTargetClassesPerMonth(form.getTargetClassesPerMonth());
    }
}
