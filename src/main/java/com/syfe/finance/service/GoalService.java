package com.syfe.finance.service;

import com.syfe.finance.dto.GoalRequest;
import com.syfe.finance.dto.GoalResponse;
import com.syfe.finance.entity.SavingsGoal;
import com.syfe.finance.entity.User;
import com.syfe.finance.repository.GoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class GoalService {

    private final GoalRepository goalRepo;

    public GoalService(GoalRepository goalRepo) {
        this.goalRepo = goalRepo;
    }

    public GoalResponse create(User user, GoalRequest req) {
        SavingsGoal goal = new SavingsGoal();
        goal.setUser(user);
        goal.setName(req.name());
        goal.setTargetAmount(req.targetAmount());
        goal.setCurrentAmount(req.currentAmount() != null ? req.currentAmount() : BigDecimal.ZERO);
        goal.setTargetDate(req.targetDate());

        SavingsGoal saved = goalRepo.save(goal);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> getAll(User user) {
        return goalRepo.findByUser(user).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GoalResponse getById(User user, Long id) {
        SavingsGoal goal = goalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Savings goal not found"));
        checkOwnership(goal, user);
        return toResponse(goal);
    }

    public GoalResponse update(User user, Long id, GoalRequest req) {
        SavingsGoal goal = goalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Savings goal not found"));
        checkOwnership(goal, user);

        goal.setName(req.name());
        goal.setTargetAmount(req.targetAmount());
        if (req.currentAmount() != null) {
            goal.setCurrentAmount(req.currentAmount());
        }
        goal.setTargetDate(req.targetDate());

        return toResponse(goalRepo.save(goal));
    }

    public void delete(User user, Long id) {
        SavingsGoal goal = goalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Savings goal not found"));
        checkOwnership(goal, user);
        goalRepo.delete(goal);
    }

    private void checkOwnership(SavingsGoal goal, User user) {
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You don't have access to this savings goal");
        }
    }

    private GoalResponse toResponse(SavingsGoal g) {
        return new GoalResponse(
                g.getId(), g.getName(), g.getTargetAmount(),
                g.getCurrentAmount(), g.getTargetDate(), g.getCreatedAt()
        );
    }
}
