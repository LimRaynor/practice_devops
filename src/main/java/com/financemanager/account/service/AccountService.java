// ==========================================
// [Service] AccountService.java - 계좌 비즈니스 로직 처리
// ==========================================
// 계좌(Account)에 대한 모든 판단/검증/처리를 담당한다.
//
// 예시 흐름 (계좌 생성):
// 1) Controller가 "이 계좌 등록해줘" 하고 Service에게 넘김
// 2) Service가 "같은 이름의 계좌가 있나?" → Repository에게 물어봄
// 3) 중복 아니면 → Repository에게 "저장해줘" 요청
// 4) 중복이면 → 에러 발생시킴
//
// 전체 흐름:
// Controller → [여기] → Repository → DB
// ==========================================
package com.financemanager.account.service;

import com.financemanager.account.entity.Account;
import com.financemanager.account.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    // =============================================
    // [1] 전체 계좌 조회
    // =============================================
    // 흐름: Controller → 여기 → Repository.findAll() → DB
    // 결과: DB에 있는 모든 계좌를 List로 반환
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
        // SELECT * FROM accounts 실행 → 결과를 List<Account>로 반환
    }

    // =============================================
    // [2] ID로 계좌 1건 조회
    // =============================================
    // 흐름: Controller → 여기 → Repository.findById(id) → DB
    // 결과: 해당 ID의 계좌 반환, 없으면 에러
    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("계좌를 찾을 수 없습니다. ID: " + id));
    }

    // =============================================
    // [3] 계좌 생성 (비즈니스 로직: 이름 중복 체크)
    // =============================================
    // 흐름: Controller → 여기 → Repository.save(account) → DB
    // 비즈니스 로직: 같은 이름의 계좌가 이미 있는지 확인
    public Account createAccount(Account account) {
        // [비즈니스 로직] 계좌 이름 중복 확인
        if (accountRepository.existsByName(account.getName())) {
            throw new RuntimeException("이미 존재하는 계좌 이름입니다: " + account.getName());
        }

        // 중복 아니면 저장
        return accountRepository.save(account);
        // INSERT INTO accounts (name, balance, description) VALUES (?, ?, ?) 실행
    }

    // =============================================
    // [4] 계좌 정보 수정
    // =============================================
    // 흐름: Controller → 여기 → Repository.save(수정된account) → DB
    public Account updateAccount(Long id, Account accountDetails) {
        // 수정할 계좌가 DB에 있는지 확인
        Account account = getAccountById(id);

        // 기존 객체의 값을 새로운 값으로 변경
        account.setName(accountDetails.getName());
        account.setBalance(accountDetails.getBalance());
        account.setDescription(accountDetails.getDescription());

        // 변경된 객체를 다시 저장 (id가 이미 있으므로 UPDATE 실행)
        return accountRepository.save(account);
        // UPDATE accounts SET name=?, balance=?, description=? WHERE id=? 실행
    }

    // =============================================
    // [5] 계좌 삭제
    // =============================================
    // 흐름: Controller → 여기 → Repository.delete(account) → DB
    public void deleteAccount(Long id) {
        Account account = getAccountById(id);
        accountRepository.delete(account);
        // DELETE FROM accounts WHERE id = ? 실행
    }
}
