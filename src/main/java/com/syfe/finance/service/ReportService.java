package com.syfe.finance.service;

import com.syfe.finance.dto.CategorySummaryResponse;
import com.syfe.finance.dto.MonthlySummaryResponse;
import com.syfe.finance.entity.User;
import com.syfe.finance.enums.TransactionType;
import com.syfe.finance.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final TransactionRepository txnRepo;

    public ReportService(TransactionRepository txnRepo) {
        this.txnRepo = txnRepo;
    }

    public MonthlySummaryResponse getMonthlySummary(User user, String month) {
        YearMonth ym = YearMonth.parse(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        BigDecimal income = txnRepo.sumByTypeAndDateRange(user, TransactionType.INCOME, start, end);
        BigDecimal expense = txnRepo.sumByTypeAndDateRange(user, TransactionType.EXPENSE, start, end);
        BigDecimal net = income.subtract(expense);

        return new MonthlySummaryResponse(month, income, expense, net);
    }

    public List<CategorySummaryResponse> getCategorySummary(User user, String month) {
        YearMonth ym = YearMonth.parse(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Object[]> rows = txnRepo.sumByCategoryAndDateRange(
                user, TransactionType.EXPENSE, start, end);

        return rows.stream()
                .map(row -> new CategorySummaryResponse((String) row[0], (BigDecimal) row[1]))
                .collect(Collectors.toList());
    }
}
