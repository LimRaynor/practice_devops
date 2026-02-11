// ==========================================
// [Controller] TransactionController.java - 거래 API 접수 창구
// ==========================================
// 클라이언트가 거래 관련 HTTP 요청을 보내면 이 클래스가 제일 먼저 받는다.
// 기본 URL: http://localhost:8080/api/transactions
//
// 전체 흐름:
// 클라이언트 → [여기] → Service → Repository → DB
//
// API 목록:
// GET    /api/transactions          → 전체 거래 조회
// GET    /api/transactions/{id}     → ID로 1건 조회
// POST   /api/transactions          → 거래 생성
// DELETE /api/transactions/{id}     → 거래 삭제
// GET    /api/transactions/account/{accountId} → 계좌별 거래 조회
// GET    /api/transactions/type?type=INCOME    → 유형별 거래 조회
// ==========================================
package com.financemanager.transaction.controller;

// [TODO] 1. 필요한 import 추가
//   - Transaction, TransactionType (transaction.entity 패키지)
//   - TransactionService (transaction.service 패키지)
//   - @Autowired
//   - HttpStatus, ResponseEntity
//   - @RestController, @RequestMapping, @GetMapping, @PostMapping, @DeleteMapping
//   - @PathVariable, @RequestParam, @RequestBody
//   - List

// [TODO] 2. @RestController 어노테이션
// [TODO] 3. @RequestMapping("/api/transactions") 어노테이션
public class TransactionController {

    // [TODO] 4. @Autowired로 TransactionService 주입


    // =============================================
    // [API 1] GET /api/transactions → 전체 거래 조회
    // =============================================
    // 응답: 200 OK + List<Transaction> (JSON 배열)
    // [TODO] 구현하기


    // =============================================
    // [API 2] GET /api/transactions/{id} → ID로 1건 조회
    // =============================================
    // 응답: 200 OK + Transaction (JSON 객체)
    // [TODO] 구현하기


    // =============================================
    // [API 3] POST /api/transactions → 거래 생성
    // =============================================
    // 요청 Body 예시:
    // {
    //   "account": {"id": 1},
    //   "type": "EXPENSE",
    //   "category": "음식",
    //   "amount": 9500,
    //   "description": "점심 김치찌개",
    //   "date": "2026-02-10"
    // }
    // 응답: 201 Created + 생성된 Transaction
    // [TODO] 구현하기


    // =============================================
    // [API 4] DELETE /api/transactions/{id} → 거래 삭제
    // =============================================
    // 응답: 204 No Content
    // [TODO] 구현하기


    // =============================================
    // [API 5] GET /api/transactions/account/{accountId} → 계좌별 거래 조회
    // =============================================
    // 예: GET /api/transactions/account/1 → 국민은행 통장의 모든 거래
    // [TODO] 구현하기


    // =============================================
    // [API 6] GET /api/transactions/type?type=INCOME → 유형별 거래 조회
    // =============================================
    // 예: ?type=INCOME → 수입만, ?type=EXPENSE → 지출만
    // 힌트: @RequestParam TransactionType type
    // [TODO] 구현하기
}
