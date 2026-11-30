# 캘린더 일정 상세 내용(메모) 삭제 — API 명세서

`DELETE /api/calendar/details/{calendarDetailId}`

# 개요

- 학생이 NEIS 학사일정에 등록한 자신의 메모(상세 내용)를 삭제하는 기능입니다.
- 본인이 등록한 메모만 삭제할 수 있고, 삭제한 메모는 복구할 수 없습니다.

# Request

## Header

| 이름 | 요구 | 형식 |
| --- | --- | --- |
| Authorization | O | Bearer {accessToken} |

## Path Variable

| 이름 | 타입 | 필수 | 예시 |
| --- | --- | --- | --- |
| calendarDetailId | Long | O | `7` |

# Response

## 204 No Content

### Body

- 없음

## 400 Bad Request

- `calendarDetailId`가 숫자가 아님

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
| 삭제 방식 | DB에서 행을 바로 지운다(hard delete). 복구 수단은 없다 |
| 이미 삭제한 메모를 다시 삭제 | 메모가 없으므로 404(`CALENDAR_DETAIL_NOT_FOUND`) |
| 삭제 후 같은 일정에 다시 등록 | 행이 지워지므로 같은 `neisKey`로 다시 등록할 수 있다 (유니크 제약에 걸리지 않음) |
| 선생님 토큰 | 등록·수정과 같이 학생이 아닌 토큰은 모두 403(`FORBIDDEN`) |
| 404 응답 코드 | 메모 없음·다른 사람의 메모 모두 `CALENDAR_DETAIL_NOT_FOUND` (다른 사람 메모의 존재 여부를 드러내지 않는다). 사용자 없음은 `USER_NOT_FOUND` |
| 400 응답 코드 | `VALIDATION_FAILED` |
