# Claude Code 활용 가이드

본 프로젝트는 Spring Boot 아키텍처별 성능 비교 벤치마크 프로젝트입니다. Claude Code를 효과적으로 활용할 수 있는 가이드입니다.

## 프로젝트 개요

- **목적**: RDB Only, RDB+Redis, NoSQL 세 가지 아키텍처의 성능 비교
- **테스트 도구**: k6 (부하 테스트)
- **언어/프레임워크**: Java, Spring Boot, Gradle

---

## 1. 프로젝트 구조 파악

```
performanceTest/
├── src/
│   ├── main/java/com/daeseong/performancetest/
│   └── test/
├── k6/                    # 성능 테스트 스크립트 (생성 필요)
│   ├── write_test.js
│   ├── read_test.js
│   ├── load_test.js
│   └── common/
├── build.gradle
└── gradlew
```

---

## 2. Claude Code에 업무 요청 예시

### 2.1 아키텍처 구현 요청

**RDB Only 구현**
```
RDB Only 아키텍처를 구현해줘.
- Spring Boot + JPA + H2/MySQL
- 도메인: Product (id, name, price, description, createdAt)
- REST API: POST /api/products, GET /api/products/{id}
- Repository 패턴 사용
```

**RDB + Redis 구현**
```
RDB + Redis 아키텍처를 추가해줘.
- Spring Data Redis 사용
- Read-Through Cache 전략
- TTL: 5분
- @Cacheable 어노테이션 활용
```

**NoSQL 구현**
```
NoSQL (MongoDB) 아키텍처를 구현해줘.
- Spring Data MongoDB
- Document 기반 데이터 모델
- 동일한 API 스펙 유지
```

### 2.2 k6 테스트 스크립트 작성

**Write 테스트**
```
k6/write_test.js를 작성해줘.
- 단건 Insert 테스트
- VUs: 100, Duration: 5분
- Threshold: p(95) < 500ms, error rate < 1%
- 랜덤 payload 생성
```

**Read 테스트**
```
k6/read_test.js를 작성해줘.
- 단건 조회 + 반복 조회 (Hot Data)
- Cache Hit률 100% 시나리오
- P95/P99 Latency 측정
```

**부하 테스트 (Ramp-up)**
```
k6/load_test.js를 작성해줘.
- VUs: 10 → 50 → 100 → 300 → 500 (단계적 증가)
- 각 단계 2분 유지
- throughput-limit 확인
```

### 2.3 테스트 데이터 생성

```
100만 건의 테스트 데이터를 생성하는 스크립트를 만들어줘.
- JPA Bulk Insert 사용
- Batch size: 1000
- 메모리 최적화 고려
```

### 2.4 성능 최적화

```
RDB 조회 성능을 최적화해줘.
- N+1 문제 확인 및 해결
- 인덱스 추가 검토
- Connection Pool 설정 튜닝
```

### 2.5 모니터링/로깅

```
성능 모니터링을 추가해줘.
- Spring Boot Actuator
- Micrometer + Prometheus
- Slow Query 로깅
```

### 2.6 결과 분석/시각화

```
k6 테스트 결과를 분석하는 스크립트를 만들어줘.
- JSON 결과 파싱
- 그래프 생성 (optional)
- 세 아키텍처 비교표 출력
```

---

## 3. 유용한 프롬프트 패턴

### 계획 단계 (Plan Mode)
```
/plan NoSQL 아키텍처를 구현해줘.
- MongoDB 사용
- 기존 API와 호환성 유지
- 테스트 코드 포함
```

### 테스트 우선 (TDD)
```
/tdd Product CRUD API를 구현해줘.
- 먼저 테스트 코드 작성
- Repository, Service, Controller 계층 구조
```

### 리팩토링
```
ProductService를 리팩토링해줘.
- 함수 분리 (50줄 이하)
- 중복 코드 제거
- 가독성 개선
```

### 코드 리뷰
```
/code-review 전체 코드베이스를 리뷰해줘.
- 성능 이슈 확인
- 보안 취약점 검토
- 베스트 프랙티스 검토
```

---

## 4. 공통 작업 흐름

```
1. 구현 요청 → /plan 또는 직접 요청
2. Claude가 코드 작성
3. /code-review로 코드 검토
4. ./gradlew build 로 빌드 확인
5. /test-coverage로 테스트 커버리지 확인
6. k6 테스트 실행 및 결과 분석
```

---

## 5. 참고: 프로젝트 설정 확인

**build.gradle**
```
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-data-redis'
    implementation 'org.springframework.boot:spring-boot-starter-data-mongodb'
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    runtimeOnly 'com.h2database:h2'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

**application.yml 예시**
```yaml
spring:
  profiles:
    active: ${PROFILE: rdb-only}  # rdb-only, rdb-redis, nosql
```
