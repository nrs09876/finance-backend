package com.finance.backend.service;

import com.finance.backend.dto.DashboardSummaryDto;
import com.finance.backend.dto.TransactionDto;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Month;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;

    public DashboardSummaryDto getSummary(int year) {
        BigDecimal totalIncome   = transactionRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = transactionRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);

        // Category-wise totals
        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        for (Object[] row : transactionRepository.sumByCategory()) {
            categoryTotals.put((String) row[0], (BigDecimal) row[1]);
        }

        // Monthly trends
        Map<String, DashboardSummaryDto.MonthlyTrendDto> trendMap = new LinkedHashMap<>();
        for (Object[] row : transactionRepository.monthlyTrend(year)) {
            int month      = ((Number) row[0]).intValue();
            int yr         = ((Number) row[1]).intValue();
            String type    = row[2].toString();
            BigDecimal amt = (BigDecimal) row[3];
            String key     = yr + "-" + String.format("%02d", month);

            trendMap.computeIfAbsent(key, k -> DashboardSummaryDto.MonthlyTrendDto.builder()
                    .year(yr).month(month)
                    .monthName(Month.of(month).name())
                    .income(BigDecimal.ZERO).expenses(BigDecimal.ZERO)
                    .build());

            DashboardSummaryDto.MonthlyTrendDto trend = trendMap.get(key);
            if ("INCOME".equals(type))  trend.setIncome(amt);
            else                        trend.setExpenses(amt);
        }

        // Recent transactions
        List<TransactionDto.Response> recent = transactionRepository
                .findTop10ByDeletedFalseOrderByCreatedAtDesc()
                .stream().map(tx -> {
                    TransactionDto.Response r = new TransactionDto.Response();
                    r.setId(tx.getId());
                    r.setAmount(tx.getAmount());
                    r.setType(tx.getType());
                    r.setCategory(tx.getCategory());
                    r.setDate(tx.getDate());
                    r.setNotes(tx.getNotes());
                    r.setCreatedBy(tx.getCreatedBy().getUsername());
                    r.setCreatedAt(tx.getCreatedAt());
                    r.setUpdatedAt(tx.getUpdatedAt());
                    return r;
                }).toList();

        return DashboardSummaryDto.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .categoryTotals(categoryTotals)
                .monthlyTrends(new ArrayList<>(trendMap.values()))
                .recentTransactions(recent)
                .build();
    }
}
