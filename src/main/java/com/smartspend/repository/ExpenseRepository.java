package com.smartspend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.smartspend.dto.CategoryTotal;
import com.smartspend.model.Expense;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserUsernameOrderByExpenseDateDescIdDesc(String username);

    // Only expenses between two dates (both included), for the month filter
    List<Expense> findByUserUsernameAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(
            String username, LocalDate start, LocalDate end);

    List<Expense> findByUserUsername(String username);

    Optional<Expense> findByIdAndUserUsername(Long id, String username);

    @Query("SELECT new com.smartspend.dto.CategoryTotal(e.category.name, SUM(e.amount)) "
         + "FROM Expense e "
         + "WHERE e.user.username = :username "
         + "GROUP BY e.category.name "
         + "ORDER BY SUM(e.amount) DESC")
    List<CategoryTotal> findTotalsByCategory(@Param("username") String username);
}