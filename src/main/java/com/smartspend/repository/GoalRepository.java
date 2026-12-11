package com.smartspend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartspend.model.Goal;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {

    List<Goal> findByUserUsernameOrderByDeadlineAsc(String username);

    Optional<Goal> findByIdAndUserUsername(Long id, String username);
}