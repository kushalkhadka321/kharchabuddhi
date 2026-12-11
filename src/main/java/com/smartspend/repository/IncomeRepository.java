package com.smartspend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartspend.model.Income;

@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findByUserUsernameOrderByIncomeDateDescIdDesc(String username);

    // Only income between two dates (both included), for the month filter
    List<Income> findByUserUsernameAndIncomeDateBetweenOrderByIncomeDateDescIdDesc(
            String username, LocalDate start, LocalDate end);

    List<Income> findByUserUsername(String username);

    Optional<Income> findByIdAndUserUsername(Long id, String username);
}