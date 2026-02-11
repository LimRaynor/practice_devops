// ==========================================
// [Controller] DashboardController.java - 대시보드 API
// ==========================================
// 가계부 메인 화면에 보여줄 요약 데이터를 제공한다.
// URL: http://localhost:8080/api/dashboard
//
// 벤치마킹:
// - 토스: 심플한 메인 화면 ("이번 달 쓴 돈 150,000원")
// - 편한가계부: 한눈에 보이는 수입/지출 요약
// ==========================================
package com.financemanager.dashboard.controller;

import com.financemanager.dashboard.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    // =============================================
    // GET /api/dashboard → 대시보드 요약 데이터
    // =============================================
    // 응답 예시:
    // {
    //   "totalBalance": 3550000,
    //   "monthlyIncome": 3000000,
    //   "monthlyExpense": 150000,
    //   "recentTransactions": [...],
    //   "accounts": [...]
    // }
    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        return ResponseEntity.ok(dashboard);
    }
}
