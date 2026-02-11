// ==========================================
// [Repository] TransactionRepository.java - 거래 DB 접근 계층
// ==========================================
// 거래(Transaction) 테이블에 대한 CRUD를 담당한다.
//
// JpaRepository 자동 메서드 + 커스텀 메서드 조합:
// - findAll()                    → 전체 거래 조회
// - save(transaction)            → 거래 저장/수정
// - findByAccountId(accountId)   → 특정 계좌의 거래만 조회
// - findByType(type)             → 수입만 또는 지출만 조회
//
// 전체 흐름:
// Controller → Service → [여기] → DB
// ==========================================
package com.financemanager.transaction.repository;

// [TODO] 1. 필요한 import 추가
//   - Transaction 엔티티
//   - TransactionType 열거형
//   - JpaRepository
//   - @Repository
//   - List, Optional

// [TODO] 2. @Repository 어노테이션 추가
// [TODO] 3. interface로 선언하고 JpaRepository<Transaction, Long> 상속
//   주의: class가 아니라 interface로 작성해야 한다!
public class TransactionRepository {

    // [TODO] 4. 계좌 ID로 거래 목록 조회
    //   List<Transaction> findByAccountId(Long accountId)
    //   → SELECT * FROM transactions WHERE account_id = ?

    // [TODO] 5. 거래 유형으로 조회 (수입만 / 지출만)
    //   List<Transaction> findByType(TransactionType type)
    //   → SELECT * FROM transactions WHERE type = 'INCOME' (또는 'EXPENSE')

    // [TODO] 6. 특정 카테고리의 거래 조회
    //   List<Transaction> findByCategory(String category)
    //   → SELECT * FROM transactions WHERE category = ?

    // [TODO] 7. 날짜 범위로 거래 조회 (이번 달 거래 등)
    //   List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate)
    //   → SELECT * FROM transactions WHERE date BETWEEN ? AND ?
}
