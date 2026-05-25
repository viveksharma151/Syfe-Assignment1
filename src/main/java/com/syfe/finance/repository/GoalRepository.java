package com.syfe.finance.repository;

import com.syfe.finance.entity.SavingsGoal;
import com.syfe.finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoalRepository extends JpaRepository<SavingsGoal, Long> {

    List<SavingsGoal> findByUser(User user);
}
