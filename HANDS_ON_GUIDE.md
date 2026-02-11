# 직접 따라하기 - 가계부 Spring Boot CRUD 실습 가이드

## 이 가이드의 목표

`account` 패키지에 있는 완성된 Account CRUD 코드를 **참고**하면서,
`transaction` 패키지에 직접 코드를 작성하며 **가계부의 핵심 기능**을 만든다.

```
[참고용 - 읽기만]                              [실습용 - 여기에 직접 작성]
account.entity.Account                    →  transaction.entity.Transaction
account.repository.AccountRepository      →  transaction.repository.TransactionRepository
account.service.AccountService            →  transaction.service.TransactionService
account.controller.AccountController      →  transaction.controller.TransactionController
```

**monolithic 프로젝트와의 차이점:**
- User → Account (계좌), Self → Transaction (거래)
- 새로운 개념: `BigDecimal` (돈 계산), `@ManyToOne` (관계), `Enum` (열거형)
- 비즈니스 로직 강화: 거래 생성 시 계좌 잔액 자동 업데이트

---

## 사전 준비

### 1. MariaDB 준비

```sql
-- dev 계정 생성 (이미 있으면 건너뛰기)
CREATE USER 'dev'@'localhost' IDENTIFIED BY '1234';
-- finance_db 데이터베이스 생성
CREATE DATABASE IF NOT EXISTS finance_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- 권한 부여
GRANT ALL PRIVILEGES ON finance_db.* TO 'dev'@'localhost';
FLUSH PRIVILEGES;
```

### 2. 접속 확인

```bash
mysql -u dev -p1234 finance_db
```

`finance_db>` 프롬프트가 뜨면 성공.

### 3. 프로젝트 실행 확인

```bash
./gradlew bootRun
```

콘솔에 `Started FinanceManagerApplication` 이 보이면 성공.
`accounts` 테이블이 자동 생성되는 SQL 로그도 확인한다.

---

## 전체 흐름 한눈에 보기

```
클라이언트 (Postman)
    │
    │  HTTP 요청 (POST /api/transactions, Body: JSON)
    ▼
┌─────────────────────────────────────────────────┐
│  TransactionController  (@RestController)        │
│  - HTTP 요청을 받는 "접수 창구"                  │
│  - JSON → 자바 객체 변환                         │
│  - Service를 호출하고, 결과를 응답                │
└──────────────────┬──────────────────────────────┘
                   │ 자바 메서드 호출
                   ▼
┌─────────────────────────────────────────────────┐
│  TransactionService  (@Service)                  │
│  - 비즈니스 로직을 처리하는 "중간 관리자"        │
│  - ⭐ 거래 생성 시 계좌 잔액 자동 업데이트       │
│  - TransactionRepository + AccountRepository 사용│
└──────────────────┬──────────────────────────────┘
                   │ 자바 메서드 호출
                   ▼
┌─────────────────────────────────────────────────┐
│  TransactionRepository  (JpaRepository)          │
│  - DB와 직접 대화하는 "창고 관리인"              │
│  - 메서드 호출 → SQL 자동 생성 → DB 실행         │
└──────────────────┬──────────────────────────────┘
                   │ SQL 실행
                   ▼
┌─────────────────────────────────────────────────┐
│  MariaDB (finance_db)                            │
│  - transactions 테이블에 실제 데이터 저장        │
│  - accounts 테이블의 잔액도 함께 업데이트        │
└─────────────────────────────────────────────────┘
```

---

## STEP 0: 먼저 Account API를 테스트해보자

Transaction을 작성하기 전에, 완성된 Account API가 잘 동작하는지 확인한다.
(거래는 계좌에 연결되므로, 계좌가 먼저 있어야 한다!)

### Postman으로 계좌 생성

```
POST http://localhost:8080/api/accounts
Headers: Content-Type: application/json
Body (raw, JSON):
{
  "name": "국민은행 월급통장",
  "balance": 2500000,
  "description": "매달 월급 들어오는 통장"
}
```

**기대 응답 (201 Created):**
```json
{
  "id": 1,
  "name": "국민은행 월급통장",
  "balance": 2500000,
  "description": "매달 월급 들어오는 통장"
}
```

계좌 하나 더 만들어두자:
```json
{
  "name": "현금 지갑",
  "balance": 50000,
  "description": "용돈 관리용"
}
```

**확인:**
```
GET http://localhost:8080/api/accounts
```
→ 2개의 계좌가 조회되면 성공!

---

## STEP 1: Entity 작성 - Transaction.java

> 이번 실습의 새로운 개념:
> - `BigDecimal`: 돈 계산에 사용 (double은 오차 발생)
> - `@ManyToOne`: 다대일 관계 (여러 거래 → 하나의 계좌)
> - `@Enumerated`: Enum을 DB에 저장하는 방법
> - `LocalDate`: 날짜(시간 없이)를 표현

### 먼저 account 패키지의 Account.java를 읽어보자

새로운 어노테이션/타입을 확인한다:

| 항목 | 의미 |
|------|------|
| `BigDecimal` | 정확한 소수점 계산 (돈 계산에 필수) |
| `@Column(nullable = false)` | NOT NULL 제약조건 |

### Transaction.java에서 추가로 필요한 것

| 항목 | 의미 |
|------|------|
| `@ManyToOne(fetch = FetchType.LAZY)` | "여러 거래가 하나의 계좌에 연결됨" |
| `@JoinColumn(name = "account_id")` | FK(외래키) 컬럼 이름 지정 |
| `@Enumerated(EnumType.STRING)` | Enum을 문자열로 저장 ("INCOME", "EXPENSE") |
| `LocalDate` | 날짜만 (예: 2026-02-10, 시간 없음) |

### 이제 Transaction.java를 작성한다

`transaction.entity.Transaction` 파일을 열고, [TODO]를 채워보자.

**Transaction 테이블 설계:**

```
transactions 테이블
+----+------------+----------+---------+---------+-------------------+------------+
| id | account_id | type     | category| amount  | description       | date       |
+----+------------+----------+---------+---------+-------------------+------------+
| 1  | 1          | EXPENSE  | 음식    | 9500    | 점심 김치찌개     | 2026-02-10 |
| 2  | 1          | INCOME   | 급여    | 3000000 | 2월 급여          | 2026-02-01 |
+----+------------+----------+---------+---------+-------------------+------------+
```

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.financemanager.transaction.entity;

import com.financemanager.account.entity.Account;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 다대일 관계: 여러 거래 → 하나의 계좌
    // LAZY: 거래를 조회할 때 계좌 정보는 필요할 때만 가져옴 (성능 최적화)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    // Enum을 문자열로 DB에 저장
    // EnumType.STRING → "INCOME" 또는 "EXPENSE" 문자열로 저장
    // EnumType.ORDINAL (쓰지 말 것) → 0, 1 숫자로 저장 (나중에 순서 바뀌면 위험)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private BigDecimal amount;

    private String description;

    @Column(nullable = false)
    private LocalDate date;

    // 기본 생성자 (JPA 필수)
    public Transaction() {
    }

    // 매개변수 있는 생성자
    public Transaction(Account account, TransactionType type, String category,
                       BigDecimal amount, String description, LocalDate date) {
        this.account = account;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    // Getter
    public Long getId() { return id; }
    public Account getAccount() { return account; }
    public TransactionType getType() { return type; }
    public String getCategory() { return category; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }

    // Setter
    public void setId(Long id) { this.id = id; }
    public void setAccount(Account account) { this.account = account; }
    public void setType(TransactionType type) { this.type = type; }
    public void setCategory(String category) { this.category = category; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(LocalDate date) { this.date = date; }
}
```
</details>

### 확인 포인트

앱을 재실행하면 콘솔에서 테이블 생성 SQL을 확인:

```sql
Hibernate:
    create table transactions (
        id bigint not null auto_increment,
        account_id bigint not null,
        type varchar(255) not null,
        category varchar(255) not null,
        amount decimal(38,2) not null,
        description varchar(255),
        date date not null,
        primary key (id)
    ) engine=InnoDB

Hibernate:
    alter table transactions
        add constraint FK...
        foreign key (account_id)
        references accounts (id)
```

**MariaDB에서 직접 확인:**
```sql
mysql -u dev -p1234 finance_db
SHOW TABLES;           -- accounts, transactions 둘 다 있어야 함
DESC transactions;     -- 컬럼 구조 확인
```

---

## STEP 2: Repository 작성 - TransactionRepository.java

### 먼저 account 패키지의 AccountRepository.java를 읽어보자

Account 때와 동일한 패턴이지만, 커스텀 메서드가 더 다양하다.

### Transaction에서 필요한 커스텀 메서드들

```
findByAccountId(Long accountId)               → WHERE account_id = ?
findByType(TransactionType type)              → WHERE type = ?
findByCategory(String category)               → WHERE category = ?
findByDateBetween(LocalDate start, LocalDate end) → WHERE date BETWEEN ? AND ?
```

`findByDateBetween`이 새로운 개념이다:
```
findBy + 필드명 + Between → WHERE 필드 BETWEEN ? AND ?
두 개의 파라미터를 받아서 범위를 지정한다.
```

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.financemanager.transaction.repository;

import com.financemanager.transaction.entity.Transaction;
import com.financemanager.transaction.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // 계좌별 거래 조회
    List<Transaction> findByAccountId(Long accountId);

    // 수입만 / 지출만 조회
    List<Transaction> findByType(TransactionType type);

    // 카테고리별 조회
    List<Transaction> findByCategory(String category);

    // 날짜 범위로 조회 (이번 달 거래 등)
    List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate);
}
```

**주의: `class` → `interface`로 바꿔야 한다!**
</details>

---

## STEP 3: Service 작성 - TransactionService.java

> ⭐ 이번 실습의 핵심! monolithic 프로젝트보다 비즈니스 로직이 복잡해진다.

### Account의 Service와 다른 점

1. **2개의 Repository를 사용**: TransactionRepository + AccountRepository
2. **거래 생성 시 계좌 잔액 자동 업데이트**:
   - 수입 → 잔액 증가
   - 지출 → 잔액 감소
3. **거래 삭제 시 잔액 복원**

### 잔액 업데이트 로직 상세 설명

```
거래 생성: POST "9500원 지출"
    ↓
1. 거래(Transaction)를 DB에 저장
    ↓
2. 연결된 계좌(Account)를 DB에서 꺼냄
    ↓
3. 잔액 계산:
   지출이므로 → account.balance = 2,500,000 - 9,500 = 2,490,500
    ↓
4. 변경된 계좌를 DB에 다시 저장
```

```
거래 삭제: DELETE "9500원 지출 거래 삭제"
    ↓
1. 삭제할 거래를 DB에서 꺼냄
    ↓
2. 잔액 복원:
   지출을 삭제하므로 → account.balance = 2,490,500 + 9,500 = 2,500,000
    ↓
3. 변경된 계좌를 DB에 저장
    ↓
4. 거래를 DB에서 삭제
```

### BigDecimal 사용법 (돈 계산)

```java
// ❌ 절대 이렇게 하지 말 것!
double balance = 2500000.0;
balance = balance - 9500.0;  // 오차 발생 가능

// ✅ 이렇게 해야 한다!
BigDecimal balance = new BigDecimal("2500000");
balance = balance.subtract(new BigDecimal("9500"));  // 빼기
balance = balance.add(new BigDecimal("3000000"));     // 더하기
```

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.financemanager.transaction.service;

import com.financemanager.account.entity.Account;
import com.financemanager.account.repository.AccountRepository;
import com.financemanager.transaction.entity.Transaction;
import com.financemanager.transaction.entity.TransactionType;
import com.financemanager.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    // [1] 전체 조회
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // [2] ID로 조회
    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("거래를 찾을 수 없습니다. ID: " + id));
    }

    // [3] ⭐ 거래 생성 + 잔액 업데이트
    public Transaction createTransaction(Transaction transaction) {
        // 1) 연결된 계좌가 존재하는지 확인
        Account account = accountRepository.findById(transaction.getAccount().getId())
            .orElseThrow(() -> new RuntimeException("계좌를 찾을 수 없습니다"));

        // 2) 거래에 실제 계좌 객체를 연결
        transaction.setAccount(account);

        // 3) 거래 저장
        Transaction savedTransaction = transactionRepository.save(transaction);

        // 4) 계좌 잔액 업데이트
        if (transaction.getType() == TransactionType.INCOME) {
            // 수입 → 잔액 증가
            account.setBalance(account.getBalance().add(transaction.getAmount()));
        } else {
            // 지출 → 잔액 감소
            account.setBalance(account.getBalance().subtract(transaction.getAmount()));
        }
        accountRepository.save(account);

        return savedTransaction;
    }

    // [4] ⭐ 거래 삭제 + 잔액 복원
    public void deleteTransaction(Long id) {
        Transaction transaction = getTransactionById(id);
        Account account = transaction.getAccount();

        // 잔액 복원 (생성의 반대!)
        if (transaction.getType() == TransactionType.INCOME) {
            // 수입을 삭제 → 잔액에서 빼기
            account.setBalance(account.getBalance().subtract(transaction.getAmount()));
        } else {
            // 지출을 삭제 → 잔액에 더하기
            account.setBalance(account.getBalance().add(transaction.getAmount()));
        }
        accountRepository.save(account);

        transactionRepository.delete(transaction);
    }

    // [5] 계좌별 조회
    public List<Transaction> getTransactionsByAccountId(Long accountId) {
        return transactionRepository.findByAccountId(accountId);
    }

    // [6] 유형별 조회
    public List<Transaction> getTransactionsByType(TransactionType type) {
        return transactionRepository.findByType(type);
    }
}
```
</details>

---

## STEP 4: Controller 작성 - TransactionController.java

### Account의 Controller와 다른 점

- 새 API: 계좌별 조회 (`/account/{accountId}`)
- 새 API: 유형별 조회 (`/type?type=INCOME`)
- POST 요청 Body에 `account.id`가 포함됨

<details>
<summary>정답 확인 (직접 작성한 후에 펼치기)</summary>

```java
package com.financemanager.transaction.controller;

import com.financemanager.transaction.entity.Transaction;
import com.financemanager.transaction.entity.TransactionType;
import com.financemanager.transaction.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // [1] GET /api/transactions
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    // [2] GET /api/transactions/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        Transaction transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }

    // [3] POST /api/transactions
    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@RequestBody Transaction transaction) {
        Transaction created = transactionService.createTransaction(transaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // [4] DELETE /api/transactions/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    // [5] GET /api/transactions/account/{accountId}
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Transaction>> getTransactionsByAccount(
            @PathVariable Long accountId) {
        List<Transaction> transactions = transactionService.getTransactionsByAccountId(accountId);
        return ResponseEntity.ok(transactions);
    }

    // [6] GET /api/transactions/type?type=INCOME
    @GetMapping("/type")
    public ResponseEntity<List<Transaction>> getTransactionsByType(
            @RequestParam TransactionType type) {
        List<Transaction> transactions = transactionService.getTransactionsByType(type);
        return ResponseEntity.ok(transactions);
    }
}
```
</details>

---

## STEP 5: 실행 및 API 테스트

### 앱 실행

```bash
./gradlew bootRun
```

### Postman 테스트 순서

#### 1) 계좌 생성 (먼저!)

```
POST http://localhost:8080/api/accounts
Body:
{
  "name": "국민은행 월급통장",
  "balance": 2500000,
  "description": "월급통장"
}
```

#### 2) 거래 생성 - 지출

```
POST http://localhost:8080/api/transactions
Body:
{
  "account": {"id": 1},
  "type": "EXPENSE",
  "category": "음식",
  "amount": 9500,
  "description": "점심 김치찌개",
  "date": "2026-02-10"
}
```

**기대 응답 (201 Created):**
```json
{
  "id": 1,
  "account": {"id": 1, "name": "국민은행 월급통장", "balance": 2490500, ...},
  "type": "EXPENSE",
  "category": "음식",
  "amount": 9500,
  "description": "점심 김치찌개",
  "date": "2026-02-10"
}
```

**핵심 확인:** 계좌 잔액이 2,500,000 → 2,490,500 으로 자동 차감되었는지!

#### 3) 거래 생성 - 수입

```json
{
  "account": {"id": 1},
  "type": "INCOME",
  "category": "급여",
  "amount": 3000000,
  "description": "2월 급여",
  "date": "2026-02-01"
}
```

**확인:** 계좌 잔액이 2,490,500 + 3,000,000 = 5,490,500 이 되었는지!

#### 4) 전체 거래 조회

```
GET http://localhost:8080/api/transactions
```

#### 5) 계좌별 거래 조회

```
GET http://localhost:8080/api/transactions/account/1
```

#### 6) 수입만 조회

```
GET http://localhost:8080/api/transactions/type?type=INCOME
```

#### 7) 카테고리 목록 확인

```
GET http://localhost:8080/api/categories
```

#### 8) 대시보드 확인

```
GET http://localhost:8080/api/dashboard
```

**기대 응답:**
```json
{
  "totalBalance": 5490500,
  "monthlyIncome": 3000000,
  "monthlyExpense": 9500,
  "recentTransactions": [...],
  "accounts": [...]
}
```

#### 9) 거래 삭제 후 잔액 복원 확인

```
DELETE http://localhost:8080/api/transactions/1
```

그 후 계좌를 조회해서 잔액이 원래대로 돌아왔는지 확인:
```
GET http://localhost:8080/api/accounts/1
```

#### 10) MariaDB에서 직접 확인

```sql
mysql -u dev -p1234 finance_db
SELECT * FROM accounts;
SELECT * FROM transactions;
```

---

## STEP 6: 흐름 추적 (println)

### createTransaction 흐름

Controller와 Service에 println을 추가해서 흐름을 확인한다:

**TransactionController.java:**
```java
@PostMapping
public ResponseEntity<Transaction> createTransaction(@RequestBody Transaction transaction) {
    System.out.println(">>> [1] Controller: 거래 요청 받음 - " + transaction.getCategory() + " " + transaction.getAmount() + "원");
    Transaction created = transactionService.createTransaction(transaction);
    System.out.println(">>> [5] Controller: 응답 반환 - id=" + created.getId());
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

**TransactionService.java:**
```java
public Transaction createTransaction(Transaction transaction) {
    System.out.println(">>> [2] Service: 계좌 확인 - account_id=" + transaction.getAccount().getId());
    Account account = accountRepository.findById(transaction.getAccount().getId())
        .orElseThrow(() -> new RuntimeException("계좌를 찾을 수 없습니다"));

    transaction.setAccount(account);
    Transaction saved = transactionRepository.save(transaction);
    System.out.println(">>> [3] Service: 거래 저장 완료");

    if (transaction.getType() == TransactionType.INCOME) {
        account.setBalance(account.getBalance().add(transaction.getAmount()));
    } else {
        account.setBalance(account.getBalance().subtract(transaction.getAmount()));
    }
    accountRepository.save(account);
    System.out.println(">>> [4] Service: 잔액 업데이트 - 새 잔액=" + account.getBalance());

    return saved;
}
```

**콘솔 출력 예시:**
```
>>> [1] Controller: 거래 요청 받음 - 음식 9500원
>>> [2] Service: 계좌 확인 - account_id=1
Hibernate: select ... from accounts where id=?
>>> [3] Service: 거래 저장 완료
Hibernate: insert into transactions (...) values (?, ?, ?, ?, ?, ?)
>>> [4] Service: 잔액 업데이트 - 새 잔액=2490500
Hibernate: update accounts set balance=?, ... where id=?
>>> [5] Controller: 응답 반환 - id=1
```

---

## STEP 7: Docker로 배포 (데브옵스)

코드 작성이 끝났으면, Docker로 배포하는 연습을 한다.

### 7.1 Docker Compose로 한번에 실행

```bash
# 프로젝트 루트에서 실행
docker-compose up -d
```

이 명령 하나로:
1. MariaDB 컨테이너가 시작됨
2. MariaDB가 준비되면 Spring Boot 앱이 빌드되고 시작됨
3. http://localhost:8080 에서 접속 가능

### 7.2 상태 확인

```bash
docker-compose ps        # 컨테이너 상태 확인
docker-compose logs -f   # 로그 보기 (Ctrl+C로 종료)
docker-compose logs app  # 앱 로그만 보기
docker-compose logs db   # DB 로그만 보기
```

### 7.3 종료

```bash
docker-compose down      # 컨테이너 종료 + 삭제
docker-compose down -v   # 컨테이너 + DB 데이터까지 삭제 (초기화)
```

### 7.4 Docker 명령어 정리

```
docker-compose up -d       ← 전체 시작 (백그라운드 실행)
docker-compose down        ← 전체 종료
docker-compose ps          ← 상태 확인
docker-compose logs -f     ← 실시간 로그
docker-compose restart app ← 앱만 재시작
docker images              ← 빌드된 이미지 목록
docker ps                  ← 실행 중인 컨테이너 목록
```

---

## 자주 발생하는 에러와 해결법

### 1. `could not execute statement; SQL ... constraint`
거래의 account_id에 해당하는 계좌가 없음.
→ 계좌를 먼저 생성한 후 거래를 추가해야 한다.

### 2. `JSON parse error: Cannot deserialize value of type 'TransactionType'`
type 값이 "INCOME" 또는 "EXPENSE"가 아님.
→ 대문자로 정확히 입력: `"type": "EXPENSE"`

### 3. `JSON parse error: Cannot deserialize value of type 'LocalDate'`
날짜 형식이 틀림.
→ `"date": "2026-02-10"` (yyyy-MM-dd 형식)

### 4. `infinite recursion` / 응답이 끝나지 않음
Account ↔ Transaction 간 순환 참조 문제.
→ Transaction Entity의 account 필드에 `@JsonIgnoreProperties({"hibernateLazyInitializer"})` 추가

### 5. Docker: `Connection refused` / `Communications link failure`
앱이 DB보다 먼저 시작됨.
→ docker-compose.yml의 `depends_on` + `healthcheck` 설정 확인

### 6. monolithic 프로젝트의 에러 해결법도 동일하게 적용
Port 충돌, Bean 에러, 어노테이션 누락 등은 monolithic 가이드 참고.

---

## 체크리스트

### 백엔드 기본
- [ ] MariaDB에 finance_db 데이터베이스 생성
- [ ] 앱 실행 시 accounts, transactions 테이블 자동 생성 확인
- [ ] Postman으로 계좌 CRUD 테스트 완료

### Transaction 실습
- [ ] Transaction Entity 작성 (@Entity, @ManyToOne, @Enumerated 등)
- [ ] TransactionRepository 작성 (interface, 커스텀 메서드 4개)
- [ ] TransactionService 작성 (거래 생성 시 잔액 업데이트 로직 ⭐)
- [ ] TransactionController 작성 (6개 API)
- [ ] Postman으로 거래 생성 후 계좌 잔액 자동 변경 확인
- [ ] Postman으로 거래 삭제 후 잔액 복원 확인
- [ ] 계좌별 조회, 유형별 조회 테스트
- [ ] 카테고리 API 테스트
- [ ] 대시보드 API 테스트

### 흐름 이해
- [ ] println으로 Controller → Service → Repository 흐름 추적
- [ ] Hibernate SQL 로그에서 INSERT, UPDATE 순서 확인
- [ ] MariaDB에서 실제 데이터 확인 (SELECT * FROM ...)

### 데브옵스
- [ ] docker-compose up -d 로 전체 시스템 시작 성공
- [ ] Docker 환경에서 API 테스트 성공
- [ ] docker-compose logs 로 로그 확인
- [ ] docker-compose down 으로 종료

---

## 각 계층 역할 정리 (최종 확인)

| 계층 | 파일 | 역할 | 핵심 어노테이션 |
|------|------|------|----------------|
| Entity | Account.java, Transaction.java | DB 테이블 = 자바 클래스 | @Entity, @Table, @Id, @ManyToOne |
| Repository | AccountRepository, TransactionRepository | DB 접근. SQL 자동 생성 | @Repository, JpaRepository |
| Service | AccountService, TransactionService | 비즈니스 로직 (잔액 계산!) | @Service, @Autowired |
| Controller | AccountController, TransactionController | HTTP 요청 접수 | @RestController, @RequestMapping |

**이번에 새로 배운 것:**
- `BigDecimal` → 돈 계산에는 반드시! (add, subtract 메서드)
- `@ManyToOne` → 테이블 간 관계 (거래 → 계좌)
- `@Enumerated(EnumType.STRING)` → Enum을 문자열로 저장
- `LocalDate` → 날짜 표현 (시간 없이)
- 2개의 Repository를 조합하는 Service 로직

---

## 다음 단계

이 실습이 끝나면:
1. ✅ monolithic 프로젝트 (User CRUD) → 기본기
2. ✅ finance-manager (Account + Transaction CRUD) → 관계형 데이터 + 비즈니스 로직
3. ✅ Docker 배포 → 데브옵스 기초
4. 🔜 JWT 인증 추가 → 보안
5. 🔜 Vue.js 프론트엔드 → 화면 만들기
6. 🔜 CI/CD 파이프라인 → GitHub Actions로 자동 배포
