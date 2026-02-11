// ==========================================
// [시작점] FinanceManagerApplication.java
// ==========================================
// Spring Boot 앱의 "전원 버튼"이다.
// 실행하면 내장 톰캣 서버가 8080 포트로 시작되고,
// com.financemanager 패키지 아래에 있는 모든 클래스를 자동으로 등록한다.
//
// 전체 흐름에서의 위치:
// [여기] → Controller → Service → Repository → DB
// ==========================================
package com.financemanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FinanceManagerApplication {

    public static void main(String[] args) {
        // 이 한 줄이 실행되면:
        // 1) 내장 톰캣(웹서버)이 8080 포트로 시작됨
        // 2) @Controller, @Service, @Repository 붙은 클래스들이 자동 등록됨
        // 3) MariaDB 데이터베이스가 연결됨
        // 4) http://localhost:8080 으로 요청을 받을 준비 완료
        SpringApplication.run(FinanceManagerApplication.class, args);
    }
}
