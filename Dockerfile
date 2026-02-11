# ==========================================
# Dockerfile - Spring Boot 앱을 Docker 이미지로 만들기
# ==========================================
# Docker란?
# - 앱을 "컨테이너"라는 격리된 환경에서 실행하는 기술
# - 내 PC에서 되는데 서버에서 안 돼요 → Docker 쓰면 어디서든 동일하게 동작
# - 데브옵스의 핵심 도구!
#
# 이미지 빌드 명령:
#   docker build -t finance-manager .
#
# 컨테이너 실행 명령:
#   docker run -p 8080:8080 finance-manager
# ==========================================

# ===== 1단계: 빌드 (Gradle로 JAR 파일 생성) =====
# 멀티스테이지 빌드: 빌드용 이미지와 실행용 이미지를 분리
# → 최종 이미지 크기가 작아짐 (빌드 도구가 포함되지 않으므로)
FROM gradle:8.5-jdk17 AS builder

# 작업 디렉토리 설정
WORKDIR /app

# Gradle 설정 파일을 먼저 복사 (의존성 캐시 활용)
COPY build.gradle settings.gradle ./

# 의존성 다운로드 (소스 변경 시 이 단계는 캐시됨)
RUN gradle dependencies --no-daemon || true

# 소스 코드 복사
COPY src ./src

# JAR 파일 빌드 (테스트 건너뛰기)
RUN gradle bootJar --no-daemon -x test


# ===== 2단계: 실행 (JAR 파일만 가져와서 실행) =====
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 빌드 단계에서 만든 JAR 파일만 복사
COPY --from=builder /app/build/libs/*.jar app.jar

# 8080 포트 노출 (문서화 목적, 실제 포트 매핑은 docker run -p 에서)
EXPOSE 8080

# 앱 실행
# SPRING_PROFILES_ACTIVE=docker → docker 프로필 사용 (DB 호스트가 다르므로)
ENTRYPOINT ["java", "-jar", "app.jar"]
