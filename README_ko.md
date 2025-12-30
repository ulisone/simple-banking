# 간단한 뱅킹 시스템

이 프로젝트는 금융 SI (System Integration) 포트폴리오를 위한 연습용 프로젝트로, Java와 Spring Boot 프레임워크를 사용하여 구축되었습니다. 사용자 관리, 계좌 처리, 거래 및 배치 처리와 같은 핵심 기능들을 갖춘 간단한 뱅킹 시스템을 시뮬레이션합니다.

## 주요 기능

- **사용자 관리**
  - 사용자 등록 (`/api/auth/register`)
  - JWT 인증을 통한 사용자 로그인 (`/api/auth/login`)

- **계좌 관리**
  - 새 은행 계좌 생성 (`POST /api/accounts`)
  - 인증된 사용자의 모든 계좌 목록 조회 (`GET /api/accounts`)
  - 특정 계좌의 상세 정보 조회 (`GET /api/accounts/{accountNumber}`)

- **거래 관리**
  - 계좌로 입금 (`POST /api/transactions/{accountNumber}/deposit`)
  - 계좌에서 출금 (`POST /api/transactions/{accountNumber}/withdrawal`)
  - 두 계좌 간 자금 이체 (`POST /api/transactions/transfer`)
  - 날짜 필터링을 통한 계좌 거래 내역 조회 (`GET /api/transactions/{accountNumber}`)

- **배치 처리**
  - 매일 새벽 2시에 실행되도록 예약된 배치 작업이 모든 계좌에 대한 이자를 계산하고 적용합니다.

## 기술 스택

- **백엔드**: Java 17, Spring Boot 3.2.5
- **데이터베이스**: Oracle Database (Docker를 통해 구동)
- **데이터 접근**: Spring Data JPA, Hibernate
- **보안**: Spring Security, JWT (JSON Web Tokens)
- **배치**: Spring Batch
- **API 문서화**: SpringDoc OpenAPI (Swagger UI)
- **빌드 도구**: Gradle

## 실행 방법

### 1. 전제 조건
- Java 17 이상
- Docker 및 Docker Compose

### 2. 데이터베이스 시작
프로젝트는 Docker 컨테이너에서 실행되는 Oracle 데이터베이스에 연결하도록 구성되어 있습니다.

프로젝트의 루트 디렉토리 (`simple-banking`)로 이동하여 다음 명령을 실행하여 데이터베이스를 백그라운드에서 시작합니다:
```bash
docker-compose up -d
```
데이터베이스는 `localhost:1521`에서 사용 가능합니다.

### 3. 애플리케이션 빌드 및 실행
프로젝트에는 Gradle Wrapper가 포함되어 있지 않습니다. 프로젝트를 빌드하고 실행하려면 시스템에 Gradle이 설치되어 있어야 합니다.

**Gradle Wrapper 생성 (최초 한 번 설정):**
`gradlew` 파일이 없는 경우, 다음 명령으로 생성할 수 있습니다:
```bash
gradle wrapper
```

**프로젝트 빌드:**
```bash
./gradlew build
```

**애플리케이션 실행:**
```bash
./gradlew bootRun
```
또는, IDE에서 `SimpleBankingApplication` 클래스를 실행하여 애플리케이션을 실행할 수 있습니다.

애플리케이션은 `localhost:8080`에서 시작됩니다.

## API 사용 방법

애플리케이션이 실행되면 Swagger UI를 사용하여 API를 탐색하고 상호 작용할 수 있습니다.

웹 브라우저를 열고 다음 주소로 이동합니다:
[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

API는 JWT로 보호됩니다. 보호된 엔드포인트에 접근하려면:
1. `/api/auth/register` 엔드포인트를 사용하여 새 사용자를 생성합니다.
2. `/api/auth/login` 엔드포인트를 사용하여 새 사용자의 자격 증명으로 JWT 토큰을 받습니다.
3. Swagger UI에서 "Authorize" 버튼을 클릭하고 `Bearer <your_token>` 형식으로 토큰을 입력합니다.
4. 이제 모든 보호된 엔드포인트에 접근할 수 있습니다.
