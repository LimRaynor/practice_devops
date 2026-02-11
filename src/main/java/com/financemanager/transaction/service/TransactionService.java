// ==========================================
// [Service] TransactionService.java - 거래 비즈니스 로직 처리
// ==========================================
// 거래(Transaction)에 대한 모든 판단/검증/처리를 담당한다.
//
// 핵심 비즈니스 로직:
// - 거래 생성 시 → 해당 계좌의 잔액을 자동으로 업데이트
//   예: 지출 9500원 → 계좌 잔액에서 9500원 차감
//   예: 수입 3000000원 → 계좌 잔액에 3000000원 추가
//
// 벤치마킹:
// - 후잉가계부: 거래 기록 시 자산(통장 잔고)이 자동으로 연동
// - 토스: 심플한 거래 추가 흐름
//
// 전체 흐름:
// Controller → [여기] → Repository → DB
// ==========================================
package com.financemanager.transaction.service;

// [TODO] 1. 필요한 import 추가
//   - Transaction, TransactionType (transaction.entity 패키지)
//   - TransactionRepository (transaction.repository 패키지)
//   - Account (account.entity 패키지)
//   - AccountRepository (account.repository 패키지)
//   - @Autowired, @Service
//   - List, BigDecimal

// [TODO] 2. @Service 어노테이션 추가
public class TransactionService {

    // [TODO] 3. @Autowired로 TransactionRepository 주입

    // [TODO] 4. @Autowired로 AccountRepository 주입
    //   (거래 생성/삭제 시 계좌 잔액을 업데이트해야 하므로 필요)


    // =============================================
    // [메서드 1] 전체 거래 조회 - getAllTransactions()
    // =============================================
    // 흐름: Controller → 여기 → Repository.findAll() → DB
    // 반환: List<Transaction>
    // [TODO] 구현하기


    // =============================================
    // [메서드 2] ID로 1건 조회 - getTransactionById(Long id)
    // =============================================
    // 흐름: Controller → 여기 → Repository.findById(id) → DB
    // 반환: Transaction (없으면 RuntimeException)
    // [TODO] 구현하기


    // =============================================
    // [메서드 3] 거래 생성 - createTransaction(Transaction transaction)
    // =============================================
    // ⭐ 가장 중요한 메서드! 비즈니스 로직이 핵심
    //
    // 처리 순서:
    // 1) 연결된 계좌(account_id)가 실제로 존재하는지 확인
    // 2) 거래를 DB에 저장
    // 3) 계좌 잔액 업데이트:
    //    - INCOME(수입) → 잔액 + 금액  (account.balance += amount)
    //    - EXPENSE(지출) → 잔액 - 금액  (account.balance -= amount)
    // 4) 업데이트된 계좌를 DB에 저장
    //
    // 힌트 코드:
    //   Account account = accountRepository.findById(transaction.getAccount().getId())
    //       .orElseThrow(() -> new RuntimeException("계좌를 찾을 수 없습니다"));
    //
    //   if (transaction.getType() == TransactionType.INCOME) {
    //       account.setBalance(account.getBalance().add(transaction.getAmount()));
    //   } else {
    //       account.setBalance(account.getBalance().subtract(transaction.getAmount()));
    //   }
    //   accountRepository.save(account);
    //
    // [TODO] 구현하기


    // =============================================
    // [메서드 4] 거래 삭제 - deleteTransaction(Long id)
    // =============================================
    // 삭제할 때도 잔액 복원 필요!
    // - 수입 거래를 삭제하면 → 잔액에서 금액을 빼야 함
    // - 지출 거래를 삭제하면 → 잔액에 금액을 더해야 함
    // (생성의 반대!)
    //
    // [TODO] 구현하기


    // =============================================
    // [메서드 5] 계좌별 거래 조회 - getTransactionsByAccountId(Long accountId)
    // =============================================
    // 흐름: Controller → 여기 → Repository.findByAccountId(accountId) → DB
    // 반환: List<Transaction>
    // [TODO] 구현하기


    // =============================================
    // [메서드 6] 유형별 거래 조회 - getTransactionsByType(TransactionType type)
    // =============================================
    // 수입만 보기 또는 지출만 보기
    // [TODO] 구현하기
}
