// ==========================================
// [Repository] AccountRepository.java - DB와 직접 대화하는 계층
// ==========================================
// 계좌(Account) 테이블에 대한 CRUD를 담당한다.
//
// JpaRepository를 상속받으면 기본 메서드가 자동으로 만들어진다:
// - findAll()      → SELECT * FROM accounts
// - findById(1)    → SELECT * FROM accounts WHERE id = 1
// - save(account)  → INSERT 또는 UPDATE
// - delete(account)→ DELETE FROM accounts WHERE id = ?
// - count()        → SELECT COUNT(*) FROM accounts
//
// 전체 흐름:
// Controller → Service → [여기] → DB
// ==========================================
package com.financemanager.account.repository;

import com.financemanager.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
//                                              ↓ 다룰 엔티티    ↓ ID 타입
public interface AccountRepository extends JpaRepository<Account, Long> {

    // --- [커스텀 메서드 1] 계좌 이름으로 찾기 ---
    // findByName → SELECT * FROM accounts WHERE name = ?
    Optional<Account> findByName(String name);

    // --- [커스텀 메서드 2] 계좌 이름 존재 여부 확인 ---
    // existsByName → SELECT COUNT(*) > 0 FROM accounts WHERE name = ?
    // 중복 계좌명 방지에 사용
    boolean existsByName(String name);
}
