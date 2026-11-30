# 캘린더 일정 상세 내용(메모) 수정 — API 명세서

`PATCH /api/calendar/details/{calendarDetailId}`

# 개요

- 학생이 NEIS 학사일정에 등록한 자신의 메모(상세 내용)를 수정하는 기능입니다.
- 본인이 등록한 메모만 수정할 수 있고, 메모가 연결된 일정(`neisKey`)은 바꿀 수 없습니다.
- 수정에 성공하면 본문 없이 204를 반환하고, 프론트는 상세 내용 조회를 다시 호출합니다.

# Request

## Header

| 이름 | 요구 | 형식 |
| --- | --- | --- |
| Content-Type | O | application/json |
| Authorization | O | Bearer {accessToken} |

## Path Variable

| 이름 | 타입 | 필수 | 예시 |
| --- | --- | --- | --- |
| calendarDetailId | Long | O | `7` |

## Body

```json
{
  "content": "수학 1~4단원 복습하기"
}
```

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| content | String | O | 상세 내용 (1~500자, 공백만 입력 불가) |

# Response

## 204 No Content

### Body

- 없음

## 400 Bad Request

- `calendarDetailId`가 숫자가 아님
- `content` 누락 또는 공백만 입력
- `content`가 500자 초과

## 401 Unauthorized

- 토큰 없음 / 만료 / 위조

## 403 Forbidden

- 관리자 토큰으로 호출

## 404 Not Found

- 토큰의 사용자가 존재하지 않음
- 메모가 없거나 다른 사람의 메모

## 500 Internal Server Error

# 구현 결정사항

명세에 없어 구현하면서 정한 내용입니다.

| 항목 | 결정 |
| --- | --- |
| `content` 저장 | 등록과 같이 앞뒤 공백을 지우지 않고 받은 그대로 저장한다. 길이는 받은 값 기준으로 센다 |
| 검증 방식 | 요청 DTO의 Bean Validation(`@Valid`)으로 확인한다. 400 응답의 `errors`에 필드별 메시지가 담긴다 |
| 같은 내용으로 수정 | 에러 없이 204 |
| 본문의 다른 필드 | `neisKey` 등 `content` 외의 필드는 무시한다 (수정 대상 아님) |
| 선생님 토큰 | 등록과 같이 학생이 아닌 토큰은 모두 403(`FORBIDDEN`) |
| 404 응답 코드 | 메모 없음·다른 사람의 메모 모두 `CALENDAR_DETAIL_NOT_FOUND` (다른 사람 메모의 존재 여부를 드러내지 않는다). 사용자 없음은 `USER_NOT_FOUND` |
| 400 응답 코드 | 모두 `VALIDATION_FAILED` |
