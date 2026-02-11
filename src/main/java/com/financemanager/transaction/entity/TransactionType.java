// ==========================================
// [Enum] TransactionType.java - 거래 유형 정의
// ==========================================
// 가계부에서 돈의 움직임은 크게 2가지:
//   INCOME  = 수입 (들어오는 돈: 급여, 보너스, 용돈 등)
//   EXPENSE = 지출 (나가는 돈: 식비, 교통비, 쇼핑 등)
//
// Enum(열거형)이란?
// - 정해진 값만 사용할 수 있게 제한하는 타입
// - "INCOME"과 "EXPENSE" 외에 다른 값은 넣을 수 없음
// - DB에는 문자열로 저장됨 (@Enumerated(EnumType.STRING) 사용 시)
//
// 벤치마킹: 편한가계부의 수입/지출/이체 분류 체계
//          (MVP에서는 수입/지출만, 이체는 나중에 추가)
// ==========================================
package com.financemanager.transaction.entity;

public enum TransactionType {
    INCOME,   // 수입
    EXPENSE   // 지출
}
