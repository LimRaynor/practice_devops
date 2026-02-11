# Project: 가계부 (Personal Finance Manager)

## 프로젝트 정보
- Spring Boot 3 + JPA + MariaDB
- Java 17+, Gradle 빌드
- DB: MariaDB `finance_db` (계정: `dev` / 비밀번호: `1234`)
- 데브옵스: Docker + Docker Compose

## 아키텍처
```
Client → Controller → Service → Repository → DB(MariaDB)
            (접수원)    (매니저)   (창고관리인)
```
- **Entity**: 계층이 아님. DB 테이블과 1:1 매핑되는 데이터 객체 (모든 계층에서 공유)

## 패키지 구조
```
com.financemanager
├── FinanceManagerApplication.java            # 진입점
├── account/                                  # [참고용 - 완성된 코드]
│   ├── entity/Account.java                   # accounts 테이블 (id, name, balance, description)
│   ├── repository/AccountRepository.java
│   ├── service/AccountService.java
│   └── controller/AccountController.java
├── transaction/                              # [실습용 - 사용자가 직접 작성]
│   ├── entity/Transaction.java               # transactions 테이블 (id, account_id, type, category, amount, description, date)
│   ├── entity/TransactionType.java           # INCOME / EXPENSE 열거형
│   ├── repository/TransactionRepository.java
│   ├── service/TransactionService.java
│   └── controller/TransactionController.java
├── category/
│   └── controller/CategoryController.java    # 하드코딩 카테고리 (MVP)
└── dashboard/
    ├── service/DashboardService.java
    └── controller/DashboardController.java
```

## API 엔드포인트
| 메서드 | URL | 설명 | 상태 |
|--------|-----|------|------|
| GET | `/api/accounts` | 계좌 목록 | ✅ 완성 |
| POST | `/api/accounts` | 계좌 생성 | ✅ 완성 |
| GET | `/api/accounts/{id}` | 계좌 상세 | ✅ 완성 |
| PUT | `/api/accounts/{id}` | 계좌 수정 | ✅ 완성 |
| DELETE | `/api/accounts/{id}` | 계좌 삭제 | ✅ 완성 |
| GET | `/api/transactions` | 거래 목록 | 🔨 실습 |
| POST | `/api/transactions` | 거래 생성 | 🔨 실습 |
| DELETE | `/api/transactions/{id}` | 거래 삭제 | 🔨 실습 |
| GET | `/api/categories` | 카테고리 목록 | ✅ 완성 |
| GET | `/api/dashboard` | 대시보드 | ✅ 완성 |

## 데브옵스 구성
- `Dockerfile`: 멀티스테이지 빌드 (빌드 → 실행 분리)
- `docker-compose.yml`: MariaDB + Spring Boot 한번에 실행

## 학습 도우미 역할 지침
- 한국어로 소통한다
- 사용자가 직접 코드를 작성하며 배우는 것이 목표
- 정답을 바로 주지 말고 단계별 힌트를 먼저 제공
- monolithic 프로젝트의 User CRUD를 참고 패턴으로 활용
