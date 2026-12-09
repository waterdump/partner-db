# JSON API 호출 예시

서버를 실행한 뒤(`./gradlew bootRun`) 터미널에서 아래처럼 호출할 수 있습니다.
데이터는 실행할 때 들어가는 가짜 업체 10개 기준입니다.

## 1. 업체 목록

```bash
curl http://localhost:8080/api/partners
```

## 2. 업체명 검색

```bash
curl "http://localhost:8080/api/partners?keyword=한빛"
```

검색어가 없거나 비어 있으면 전체 목록을 돌려줍니다.

## 3. 미접촉 업체

```bash
curl "http://localhost:8080/api/partners/inactive?days=90"
```

- `days`를 빼면 90일 기준입니다.
- 분류가 진행 · 문의인 업체 중에서 마지막 연락일이 기준일보다 오래된 업체를 오래된 순으로 돌려줍니다.

## 4. 업체 하나

```bash
curl -i http://localhost:8080/api/partners/1
```

없는 번호를 요청하면 빈 본문과 함께 `404 Not Found`를 돌려줍니다.

```bash
curl -i http://localhost:8080/api/partners/9999
```

## 응답 항목

| 항목 | 뜻 |
|---|---|
| id | 업체 번호 |
| name | 업체명 |
| email | 이메일 |
| phone | 전화번호 |
| manager | 담당자 |
| category | 분류 (진행, 문의, 제외, 구독취소 등) |
| salesStatus | 영업 상태 (미접촉, 연락함) |
| createdDate | 등록일 |
| lastContactDate | 마지막 연락일 |

휴대전화 · 주소 · 대표자 · 비고는 API로 내보내지 않습니다. 이유는 [설계 노트](design-notes.md)에 있습니다.
