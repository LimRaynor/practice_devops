// ==========================================
// [Controller] CategoryController.java - 카테고리 API (MVP: 하드코딩)
// ==========================================
// MVP 단계에서는 카테고리를 DB에 저장하지 않고 코드에 직접 정의한다.
// 나중에 정식 버전에서 Category 엔티티를 만들어 DB 관리로 전환할 예정.
//
// 벤치마킹:
// - 편한가계부: 수입/지출 각각의 카테고리 분류
// - 토스: 심플한 카테고리 선택 UI
//
// URL: http://localhost:8080/api/categories
// ==========================================
package com.financemanager.category.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    // =============================================
    // MVP용 하드코딩 카테고리
    // =============================================
    // 지출 카테고리: 편한가계부 + 토스의 분류를 참고
    private static final List<String> EXPENSE_CATEGORIES = List.of(
        "음식", "교통", "쇼핑", "주거/공과금", "통신",
        "의료/건강", "교육", "엔터테인먼트", "카페/간식", "기타"
    );

    // 수입 카테고리
    private static final List<String> INCOME_CATEGORIES = List.of(
        "급여", "보너스", "용돈", "투자수익", "기타"
    );

    // =============================================
    // GET /api/categories → 전체 카테고리 목록
    // =============================================
    // 응답 예시:
    // {
    //   "expense": ["음식", "교통", "쇼핑", ...],
    //   "income": ["급여", "보너스", "용돈", ...]
    // }
    @GetMapping
    public ResponseEntity<Map<String, List<String>>> getAllCategories() {
        Map<String, List<String>> categories = new HashMap<>();
        categories.put("expense", EXPENSE_CATEGORIES);
        categories.put("income", INCOME_CATEGORIES);
        return ResponseEntity.ok(categories);
    }

    // =============================================
    // GET /api/categories/expense → 지출 카테고리만
    // =============================================
    @GetMapping("/expense")
    public ResponseEntity<List<String>> getExpenseCategories() {
        return ResponseEntity.ok(EXPENSE_CATEGORIES);
    }

    // =============================================
    // GET /api/categories/income → 수입 카테고리만
    // =============================================
    @GetMapping("/income")
    public ResponseEntity<List<String>> getIncomeCategories() {
        return ResponseEntity.ok(INCOME_CATEGORIES);
    }
}
