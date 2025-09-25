# Momsitter API

## Summary
 - Java 개발자로써 Kotlin은 거의 처음 사용해서 공부하면서 만들었습니다.
 - DB는 자동 생성되지만 혹시 몰라서 /docs 파일에 DDL과 ERD를 만들어 두었습니다.
 - DB데이터는 /data에 있습니다. 초기화 시 postgresql 디렉토리를 삭제하면 됩니다.
 - JPA, Mybatis, Jdbctemplate 모두 사용한 경험이 있지만 DDD의 Aggregate Root 개념을 활용하기 위하여 JPA로 구현하였습니다.
 - 애플리케이션 실행 시 테스트가 진행되며 그로 인해 테이블 id의 SEQUENCE 값이 증가되어 있으니 양해 부탁드립니다.

## 간단 실행 방법

* **사전 준비:** 도커 데스크탑 실행과 gradlew, run.sh, stop.sh 파일에 실행 권한 부여

### 애플리케이션 실행(DB 자동으로 올라감)
* **윈도우:** `run.bat` 더블클릭 / PowerShell or IDE 터미널에서 `.\run.bat`
* **리눅스/맥:** `./run.sh`

### 애플리케이션 중지
* **윈도우:** `stop.bat` 더블클릭 / PowerShell or IDE 터미널에서 `.\stop.bat`
* **리눅스/맥:** `./stop.sh`

## 사용법

1. **애플리케이션 실행**: DB 시작 → 앱 빌드 → 앱 실행
2. **애플리케이션 중지**: 앱 중지 → DB 중지

## 접속 주소
- **API**: http://localhost:8398
- **Swagger**: http://localhost:8398/swagger-ui/index.html

## 테스트 구조

### 단위테스트
- `UserServiceTest` - 사용자 서비스 로직
- `AuthServiceTest` - 인증 서비스 로직  
- `PasswordProviderImplTest` - 비밀번호 암호화
- `TokenProviderImplTest` - 토큰 관리
- `UserFacadeTest` - 파사드 레이어

### 통합테스트
- `UserFacadeIntegrationTest` - 전체 플로우 테스트
- `AuthServiceIntegrationTest` - 인증 통합 테스트

## 프로젝트 구조

```
src/
├── main/kotlin/com/taehan/momsitter/
│   ├── users/
│   │   ├── application/          # 애플리케이션 레이어
│   │   ├── domain/              # 도메인 레이어
│   │   ├── infrastructure/      # 인프라 레이어
│   │   └── interfaces/          # 인터페이스 레이어
│   └── MomsitterApplication.kt
└── test/kotlin/                 # 테스트 코드
```

## ERD
<img width="439" alt="image" src="./docs/ERD.png">

## Docker 구성

- `Dockerfile` - 애플리케이션 (테스트 포함)
- `Dockerfile.db` - PostgreSQL 데이터베이스
- `docker-compose.yml` - 데이터베이스만 실행