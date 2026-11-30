# 캘린더 일정 상세 내용(메모) 등록 — API 명세서

`POST /api/calendar/details`

# 개요

- 학생이 NEIS 학사일정에 개인 메모(상세 내용)를 등록하는 기능입니다.
- 한 일정에 메모는 한 사람당 하나만 등록할 수 있습니다.
- `neisKey`는 학사일정 조회 응답의 값을 그대로 보냅니다. 서버는 형식만 확인하고, 해당 NEIS 일정이 실제로 있는지는 확인하지 않습니다.
- 등록에 성공하면 본문 없이 201을 반환하고, 프론트는 상세 내용 조회를 다시 호출합니다.

# Request

## Header

| 이름 | 요구 | 형식 |
| --- | --- | --- |
| Content-Type | O | application/json |
| Authorization | O | Bearer {accessToken} |

## Body

```json
{
  "neisKey": "20261013_중간고사",
  "content": "수학 1~3단원 복습하기"
}
```

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| neisKey | String | O | NEIS 일정 식별 키 (`yyyyMMdd_제목`) |
| content | String | O | 상세 내용 (1~500자, 공백만 입력 불가) |

# Response

## 201 Created

### Body

- 없음

## 400 Bad Request

- `neisKey` 누락 또는 빈 문자열
- `neisKey` 형식 오류 (`yyyyMMdd_제목` 형식이 아님)
- `content` 누락 또는 공백만 입력
- `content`가 500자 초과

## 401 Unauthorized

- 토큰 없음 / 만료 / 위조

## 403 Forbidden

- 관리자 토큰으로 호출

## 404 Not Found

- 토큰의 사용자가 존재하지 않음

## 409 Conflict

- 같은 `neisKey`에 이미 내 메모가 있음

## 500 Internal Server Error

# 데이터 구조

**`calendar_detail`** — 학생의 NEIS 학사일정 메모 전용

| 컬럼 | 타입 | NULL | 비고 |
| --- | --- | --- | --- |
| calendar_detail_id | BIGINT | NOT NULL | PK |
| user_id | BIGINT | NOT NULL | FK |
| neis_key | VARCHAR(255) | NOT NULL | `(user_id, neis_key)` 유니크 |
| content | VARCHAR(500) | NOT NULL | |

# 구현 결정사항

명세에 없어 구현하면서 정한 내용입니다.

| 항목 | 결정 |
| --- | --- |
| `neisKey` 형식 | 앞 8자리가 `yyyyMMdd`(월 01~12, 일 01~31)이고 `_` 뒤에 공백이 아닌 글자가 하나 이상 있어야 한다. 받은 값을 다듬지 않고 그대로 저장한다 |
| `neisKey` 길이 | 255자를 넘으면 400. 컬럼 길이(VARCHAR(255))에 맞춘 제한이다 |
| `content` 저장 | 앞뒤 공백을 지우지 않고 받은 그대로 저장한다. 길이는 받은 값 기준으로 센다 |
| 검증 방식 | 요청 DTO의 Bean Validation(`@Valid`)으로 확인한다. 400 응답의 `errors`에 필드별 메시지가 담긴다 |
| 중복 등록 | 등록 전에 확인하고, 동시에 들어온 요청은 유니크 제약으로 막아 같은 409로 응답한다 |
| 400 응답 코드 | 모두 `VALIDATION_FAILED` |
| 409 응답 코드 | `CALENDAR_DETAIL_ALREADY_EXISTS` |
| 접근 권한 | 로그인한 사용자(authenticated). 학생이 아닌 토큰은 서비스에서 403 |
