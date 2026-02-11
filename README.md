# 💰 가계부 (Personal Finance Manager)

데브옵스 프로젝트 - Spring Boot + MariaDB + Docker

## 프로젝트 소개

수입/지출을 기록하고 계좌별 잔액을 자동으로 관리하는 개인 가계부 서비스입니다.

**벤치마킹 서비스:**
- 편한가계부: 수입/지출 분류, 카테고리 구조, 달력 UI
- 후잉가계부: 계좌 잔액 자동 연동, API 설계
- 토스(TOSS): 심플한 UX, "얼마 썼는지" 집중 화면

## 기술 스택

| 구분 | 기술 |
|------|------|
| 백엔드 | Spring Boot 3.2 + Java 17 |
| 데이터베이스 | MariaDB |
| 빌드 도구 | Gradle |
| 컨테이너 | Docker + Docker Compose |

## 프로젝트 구조

```
finance-manager/
├── HANDS_ON_GUIDE.md              ← 📖 실습 가이드 (이것부터 읽기!)
├── CLAUDE.md                      ← 프로젝트 정보 요약
├── build.gradle                   ← Gradle 빌드 설정
├── Dockerfile                     ← Docker 이미지 빌드
├── docker-compose.yml             ← Docker Compose 설정
└── src/main/java/com/financemanager/
    ├── FinanceManagerApplication.java
    ├── account/                   ← [참고용] 계좌 CRUD (완성)
    ├── transaction/               ← [실습용] 거래 CRUD (TODO)
    ├── category/                  ← 카테고리 API (하드코딩)
    └── dashboard/                 ← 대시보드 API
```

## 빠른 시작

### 방법 1: 로컬 실행 (개발용)

```bash
# 1. MariaDB 준비
mysql -u root -p
CREATE DATABASE finance_db CHARACTER SET utf8mb4;
CREATE USER 'dev'@'localhost' IDENTIFIED BY '1234';
GRANT ALL ON finance_db.* TO 'dev'@'localhost';

# 2. 앱 실행
./gradlew bootRun

# 3. 테스트
# http://localhost:8080/api/accounts
```

### 방법 2: Docker 실행 (데브옵스)

```bash
# 한 줄로 전체 시스템 시작 (MariaDB + Spring Boot)
docker-compose up -d

# 상태 확인
docker-compose ps

# 종료
docker-compose down
```

## API 엔드포인트

| 메서드 | URL | 설명 |
|--------|-----|------|
| GET | `/api/accounts` | 계좌 목록 |
| POST | `/api/accounts` | 계좌 생성 |
| GET | `/api/accounts/{id}` | 계좌 상세 |
| PUT | `/api/accounts/{id}` | 계좌 수정 |
| DELETE | `/api/accounts/{id}` | 계좌 삭제 |
| GET | `/api/transactions` | 거래 목록 |
| POST | `/api/transactions` | 거래 생성 |
| DELETE | `/api/transactions/{id}` | 거래 삭제 |
| GET | `/api/categories` | 카테고리 목록 |
| GET | `/api/dashboard` | 대시보드 |

## 학습 순서

1. `HANDS_ON_GUIDE.md` 읽기
2. Account 코드 읽고 이해하기 (참고용)
3. Transaction 코드 직접 작성하기 (실습용)
4. Postman으로 API 테스트
5. Docker로 배포 연습
