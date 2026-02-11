// ==========================================
// [Controller] AccountController.java - 계좌 API 접수 창구
// ==========================================
// 클라이언트가 계좌 관련 HTTP 요청을 보내면 이 클래스가 제일 먼저 받는다.
// 기본 URL: http://localhost:8080/api/accounts
//
// 전체 흐름:
// 클라이언트 → [여기] → Service → Repository → DB
//
// 요청/응답 예시 (계좌 생성):
// POST /api/accounts + {"name":"국민은행","balance":2500000,"description":"월급통장"}
//   → Controller가 받음 → Service에게 넘김 → Repository가 DB에 저장
//   → 결과가 역순으로 돌아옴 → 201 Created + 저장된 계좌 JSON 응답
// ==========================================
package com.financemanager.account.controller;

import com.financemanager.account.entity.Account;
import com.financemanager.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // =============================================
    // [1] GET /api/accounts → 모든 계좌 조회
    // =============================================
    // 요청: GET http://localhost:8080/api/accounts
    // 응답: [{"id":1,"name":"국민은행","balance":2500000,"description":"월급통장"}, ...]
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    // =============================================
    // [2] GET /api/accounts/1 → ID로 계좌 1건 조회
    // =============================================
    // 요청: GET http://localhost:8080/api/accounts/1
    // 응답: {"id":1,"name":"국민은행","balance":2500000,"description":"월급통장"}
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long id) {
        Account account = accountService.getAccountById(id);
        return ResponseEntity.ok(account);
    }

    // =============================================
    // [3] POST /api/accounts → 계좌 생성
    // =============================================
    // 요청: POST http://localhost:8080/api/accounts
    // Body: {"name":"국민은행","balance":2500000,"description":"월급통장"}
    // 응답: 201 Created + 생성된 계좌
    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody Account account) {
        Account createdAccount = accountService.createAccount(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
    }

    // =============================================
    // [4] PUT /api/accounts/1 → 계좌 수정
    // =============================================
    // 요청: PUT http://localhost:8080/api/accounts/1
    // Body: {"name":"국민은행 저축통장","balance":3000000,"description":"적금용"}
    // 응답: 200 OK + 수정된 계좌
    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable Long id,
            @RequestBody Account accountDetails
    ) {
        Account updatedAccount = accountService.updateAccount(id, accountDetails);
        return ResponseEntity.ok(updatedAccount);
    }

    // =============================================
    // [5] DELETE /api/accounts/1 → 계좌 삭제
    // =============================================
    // 요청: DELETE http://localhost:8080/api/accounts/1
    // 응답: 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
