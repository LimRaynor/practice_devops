// ==========================================
// [Service] DashboardService.java - 대시보드 데이터 조합
// ==========================================
// 대시보드에 보여줄 요약 데이터를 만든다.
// 여러 Repository를 조합해서 하나의 응답을 만드는 좋은 예시.
//
// 벤치마킹:
// - 토스: "이번 달 쓴 돈" 한 화면에 요약
// - 편한가계부: 달력에 일별 지출 표시
//
// 전체 흐름:
// Controller → [여기] → 여러 Repository → DB
// ==========================================
package com.financemanager.dashboard.service;

import com.financemanager.account.entity.Account;
import com.financemanager.account.repository.AccountRepository;
import com.financemanager.transaction.entity.Transaction;
import com.financemanager.transaction.entity.TransactionType;
import com.financemanager.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // =============================================
    // 대시보드 요약 데이터 생성
    // =============================================
    // 반환하는 데이터:
    // {
    //   "totalBalance": 3550000,        ← 모든 계좌 잔액 합계
    //   "monthlyIncome": 3000000,       ← 이번 달 수입 합계
    //   "monthlyExpense": 150000,       ← 이번 달 지출 합계
    //   "recentTransactions": [...]     ← 최근 5건 거래
    // }
    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();

        // [1] 전체 잔액 계산: 모든 계좌의 balance를 합산
        List<Account> accounts = accountRepository.findAll();
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (Account account : accounts) {
            totalBalance = totalBalance.add(account.getBalance());
        }
        dashboard.put("totalBalance", totalBalance);

        // [2] 이번 달 수입/지출 계산
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);          // 이번 달 1일
        LocalDate monthEnd = now.withDayOfMonth(now.lengthOfMonth()); // 이번 달 마지막 날

        List<Transaction> monthlyTransactions =
            transactionRepository.findByDateBetween(monthStart, monthEnd);

        BigDecimal monthlyIncome = BigDecimal.ZERO;
        BigDecimal monthlyExpense = BigDecimal.ZERO;

        for (Transaction tx : monthlyTransactions) {
            if (tx.getType() == TransactionType.INCOME) {
                monthlyIncome = monthlyIncome.add(tx.getAmount());
            } else {
                monthlyExpense = monthlyExpense.add(tx.getAmount());
            }
        }
        dashboard.put("monthlyIncome", monthlyIncome);
        dashboard.put("monthlyExpense", monthlyExpense);

        // [3] 최근 5건 거래
        List<Transaction> allTransactions = transactionRepository.findAll();
        // 최근 5건만 가져오기 (간단한 방법)
        int size = allTransactions.size();
        int fromIndex = Math.max(0, size - 5);
        List<Transaction> recentTransactions = allTransactions.subList(fromIndex, size);
        dashboard.put("recentTransactions", recentTransactions);

        // [4] 계좌 목록도 포함
        dashboard.put("accounts", accounts);

        return dashboard;
    }
}
