// ==========================================
// [엔티티] Account.java - DB의 "accounts" 테이블을 자바 클래스로 표현한 것
// ==========================================
// 이 클래스는 가계부의 "계좌(통장)"을 나타낸다.
// 예: "국민은행 월급통장", "현금 지갑", "신한카드" 등
//
// DB의 accounts 테이블:
// +----+-------------------+-----------+
// | id | name              | balance   |
// +----+-------------------+-----------+
// | 1  | 국민은행 월급통장  | 2500000   |
// | 2  | 현금 지갑          | 50000     |
// | 3  | 비상금 통장        | 1000000   |
// +----+-------------------+-----------+
//
// 이 클래스의 역할:
// - DB에서 꺼낸 계좌 데이터를 담는 그릇
// - 클라이언트에서 보낸 JSON 데이터를 담는 그릇
// - 모든 계층(Controller, Service, Repository)에서 데이터를 주고받을 때 사용
//
// 벤치마킹: 편한가계부의 다중 계좌 관리, 토스의 통장 잔액 표시
// ==========================================
package com.financemanager.account.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

// @Entity: "이 클래스는 DB 테이블이다"라고 Spring에게 알려줌
@Entity
// @Table(name = "accounts"): DB에서 테이블 이름을 "accounts"로 지정
@Table(name = "accounts")
public class Account {

    // --- [컬럼 1] id: 계좌 고유 번호 (Primary Key) ---
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- [컬럼 2] name: 계좌 이름 ---
    // 예: "국민은행 월급통장", "현금 지갑"
    @Column(nullable = false)
    private String name;

    // --- [컬럼 3] balance: 잔액 ---
    // BigDecimal: 돈 계산에는 double/float 대신 BigDecimal을 사용해야 한다!
    // 이유: double은 0.1 + 0.2 = 0.30000000000000004 같은 오차가 발생함
    // BigDecimal은 정확한 소수점 계산을 보장
    @Column(nullable = false)
    private BigDecimal balance;

    // --- [컬럼 4] description: 계좌 설명 (선택사항) ---
    // 예: "매달 월급 들어오는 통장", "용돈 관리용"
    private String description;

    // --- 기본 생성자 ---
    // JPA가 DB에서 데이터를 꺼내서 Account 객체를 만들 때 사용
    // 반드시 있어야 함 (없으면 에러)
    public Account() {
    }

    // --- 값을 넣어서 만드는 생성자 ---
    // 예: new Account("국민은행 월급통장", new BigDecimal("2500000"), "월급통장")
    public Account(String name, BigDecimal balance, String description) {
        this.name = name;
        this.balance = balance;
        this.description = description;
    }

    // --- Getter: 값을 읽어오는 메서드 ---
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getDescription() {
        return description;
    }

    // --- Setter: 값을 변경하는 메서드 ---
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
