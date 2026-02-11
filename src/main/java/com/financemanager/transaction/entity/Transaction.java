// ==========================================
// [엔티티] Transaction.java - DB의 "transactions" 테이블
// ==========================================
// 이 클래스는 가계부의 핵심인 "거래 내역"을 나타낸다.
// 예: "2월 10일, 점심 식비, 9500원 지출"
//
// DB의 transactions 테이블:
// +----+------------+----------+---------+---------+-------------------+------------+
// | id | account_id | type     | category| amount  | description       | date       |
// +----+------------+----------+---------+---------+-------------------+------------+
// | 1  | 1          | EXPENSE  | 음식    | 9500    | 점심 김치찌개     | 2026-02-10 |
// | 2  | 1          | INCOME   | 급여    | 3000000 | 2월 급여          | 2026-02-01 |
// | 3  | 2          | EXPENSE  | 교통    | 1400    | 지하철            | 2026-02-10 |
// +----+------------+----------+---------+---------+-------------------+------------+
//
// 벤치마킹:
// - 편한가계부: 수입/지출 분류 + 카테고리 구조
// - 토스: 심플한 거래 내역 표시 ("얼마 썼는지"에 집중)
// - 후잉가계부: 계좌(자산)와 연동되는 거래 기록
//
// 전체 흐름에서의 위치:
// 모든 계층에서 공통으로 사용하는 "거래 데이터 그릇"
// ==========================================
package com.financemanager.transaction.entity;

import com.financemanager.account.entity.Account;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// [TODO] 1. @Entity 어노테이션 추가
// [TODO] 2. @Table(name = "transactions") 어노테이션 추가
public class Transaction {

    // [TODO] 3. id 필드 - Long 타입, @Id, @GeneratedValue 추가
    private Long id;

    // [TODO] 4. account 필드 - Account 타입
    //   힌트: @ManyToOne(fetch = FetchType.LAZY) + @JoinColumn(name = "account_id", nullable = false)
    //   의미: 하나의 계좌에 여러 거래가 있다 (다대일 관계)
    //   예: "국민은행 통장"(1개)에 "점심값, 교통비, 월급"(여러개) 거래가 연결됨
    private Account account;

    // [TODO] 5. type 필드 - TransactionType 타입
    //   힌트: @Enumerated(EnumType.STRING) + @Column(nullable = false)
    //   의미: INCOME 또는 EXPENSE 문자열로 DB에 저장됨
    private TransactionType type;

    // [TODO] 6. category 필드 - String 타입, NOT NULL
    //   예: "음식", "교통", "쇼핑", "급여" 등
    private String category;

    // [TODO] 7. amount 필드 - BigDecimal 타입, NOT NULL
    //   힌트: 돈 계산에는 반드시 BigDecimal! (double은 오차 발생)
    private BigDecimal amount;

    // [TODO] 8. description 필드 - String 타입, NULL 허용
    //   예: "점심 김치찌개", "2월 급여"
    private String description;

    // [TODO] 9. date 필드 - LocalDate 타입, NOT NULL
    //   힌트: LocalDate = 날짜만 (시간 없음), 예: 2026-02-10
    private LocalDate date;

    // [TODO] 10. 기본 생성자 (JPA 필수)

    // [TODO] 11. 매개변수 있는 생성자
    //   (Account account, TransactionType type, String category,
    //    BigDecimal amount, String description, LocalDate date)

    // [TODO] 12. 모든 필드의 Getter / Setter
    //   getId, setId, getAccount, setAccount, getType, setType,
    //   getCategory, setCategory, getAmount, setAmount,
    //   getDescription, setDescription, getDate, setDate
}
