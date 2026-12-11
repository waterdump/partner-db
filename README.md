# partner-db

회사에서 엑셀 매크로로 관리하던 영업 업체 DB를 Spring Boot 웹 백오피스로 옮기는 개인 프로젝트입니다.

## 만든 이유

회사에서 영업할 업체 연락처를 엑셀 파일 하나로 관리하고 있습니다. 새 업체를 넣을 때마다 이미 있는 업체인지 Ctrl+F로 하나씩 찾아야 했고, 같은 업체에 두 번 연락하는 일이 생겼습니다.

그래서 VBA 매크로로 중복 검사와 등록을 자동화해 운영하고 있었는데, 엑셀이라 생기는 한계가 있었습니다.

- 한 사람만 파일을 열어 작업할 수 있음
- 마스터 시트를 실수로 직접 고쳐도 막을 수 없음
- 오래 연락하지 않은 업체를 찾으려면 매번 필터를 직접 걸어야 함

이 프로젝트는 엑셀 매크로에서 쓰던 규칙을 웹 화면과 DB로 옮기면서, 위 한계를 줄이는 것을 목표로 합니다.

## 기능

### 1단계 (완료)

- 업체 등록 · 목록 · 업체명 검색 · 수정 · 삭제
- 등록할 때 입력일(오늘)과 영업상태(미접촉) 자동 입력
- 구분(진행 / 문의 / 제외 / 구독취소)과 영업상태를 색으로 표시
- 처음 실행할 때 시연용 가짜 업체 10건 자동 입력

### 2단계 (완료)

- [x] 업체명 정리: `주식회사 ABC` → `(주)ABC`처럼 저장할 때 표기를 통일
- [x] 같은 업체 판단: `(주)ABC`, `ABC(주)`, `주식회사ABC`를 같은 업체로 비교
- [x] 중복 검증
  - 구독취소 · 제외 업체와 업체명이 같으면 등록 차단
  - 이메일이 같은 업체가 있으면 등록 차단
  - 이메일이 없으면 업체명으로 중복 확인
  - 업체명이 같아도 이메일이 다르면 같은 회사의 다른 담당자로 보고 등록
- [x] 미접촉 업체: 진행 · 문의 업체 중 90일 / 180일 / 1년 넘게 연락하지 않은 곳을 오래된 순으로 보기, "오늘 연락함" 버튼으로 마지막 연락일 갱신
- [x] 업체 조회 JSON API (아래 표 참고)

엑셀에서는 여러 건을 한꺼번에 붙여넣기 때문에 "중복된 값만 비우고 저장"하는 규칙이 있었지만, 웹은 한 건씩 등록하므로 중복이면 막고 이유를 안내하는 방식으로 바꿨습니다.

### JSON API

화면과 별개로, 다른 시스템이 업체 정보를 가져갈 수 있도록 조회용 API를 만들었습니다.

| 주소 | 내용 |
|---|---|
| `GET /api/partners` | 전체 업체 목록 |
| `GET /api/partners?keyword=한빛` | 업체명 검색 |
| `GET /api/partners/{id}` | 업체 하나 (없으면 404) |
| `GET /api/partners/inactive?days=90` | 미접촉 업체 목록 |

### 개선한 것

- [x] API 응답 분리: 엔티티를 그대로 내보내지 않고, 필요한 칸만 담은 응답 전용 클래스(`PartnerResponse`)로 분리. 휴대전화 · 주소 · 대표자 · 비고는 API로 내보내지 않음
- [x] 이메일 중복 검증: 전체 업체를 불러와 하나씩 비교하던 방식을 DB에서 바로 찾는 방식으로 변경 (대소문자 무시)
- [x] 업체명 중복 검증: `(주)` · 공백을 지운 비교용 이름(`nameKey`)을 칸으로 저장해, 전체 업체를 불러오지 않고 DB에서 바로 찾도록 변경. 칸을 추가하기 전에 저장된 업체는 프로그램이 켜질 때 자동으로 채움
- [x] 테스트 코드: 업체명 정리 규칙(`NameNormalizerTest`)과 중복 검증 규칙 5가지(`PartnerServiceTest`)를 자동으로 확인
- [x] API 테스트: MockMvc로 조회 API 4가지(단건 조회, 휴대전화·주소 미노출, 없는 번호 404, 검색)를 자동으로 확인 (`PartnerApiControllerTest`)
- [x] H2 → MySQL 전환: MySQL 드라이버와 `mysql` 프로필 설정을 추가해, 설정만 바꾸면 같은 코드가 MySQL로 동작하도록 함. 비밀번호는 설정 파일에 적지 않고 환경변수(`DB_PASSWORD`)로 받음

### 앞으로 할 것

- [ ] 서버 배포 (AWS)

설계하면서 내린 결정과 이유는 [설계 노트](docs/design-notes.md)에, API 호출 예시는 [API 예시](docs/api-examples.md)에 정리했습니다.

## 기술 스택

- Java 21
- Spring Boot 4.1
- Spring Data JPA
- Thymeleaf
- H2 Database (기본) / MySQL (`mysql` 프로필)
- Gradle

## 구조

```
브라우저
  → PartnerController   주소를 받고 화면을 고름
  → PartnerService      등록 · 수정 규칙 (2단계 중복 검증도 여기에 들어감)
  → PartnerRepository   Spring Data JPA로 DB 저장 · 조회
  → DB (partner 테이블)
```

| 엑셀 | partner-db |
|---|---|
| 마스터DB 시트 | partner 테이블 |
| 시트의 한 행 | Partner 엔티티 |
| 신규입력 시트 + 이관 버튼 | 업체 등록 화면 |
| VBA 중복 검사 | PartnerService |

## 실행 방법

JDK 21이 필요합니다.

```
./gradlew bootRun
```

실행 후 브라우저에서 `http://localhost:8080`에 접속하면 됩니다.

DB 내용은 `http://localhost:8080/h2-console`에서 볼 수 있습니다. (JDBC URL: `jdbc:h2:~/partnerdb`, 사용자명: `sa`)

### MySQL로 실행하기

기본은 H2로 실행됩니다. MySQL로 실행하려면 `partnerdb` DB와 `partner` 사용자를 만든 뒤 아래처럼 실행합니다.

```
DB_PASSWORD='비밀번호' ./gradlew bootRun --args='--spring.profiles.active=mysql'
```

## 데이터 안내

저장소에 들어 있는 업체는 모두 시연용 가짜 데이터입니다. 실제 회사 업체 데이터는 저장소에 올리지 않습니다.

## 테스트 실행

```bash
./gradlew test
```

- NameNormalizerTest: 업체명 정리 규칙 확인
- PartnerServiceTest: 중복 등록 차단 규칙 5가지 확인
- PartnerApiControllerTest: 조회 API 응답과 404 처리 확인
