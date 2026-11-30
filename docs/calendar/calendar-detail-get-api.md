# 캘린더 일정 상세 내용 조회 — API 명세서

`GET /api/calendar/details`

# 개요

- 캘린더에서 일정을 눌렀을 때 그 일정의 상세 내용을 조회하는 기능입니다.
- 수행평가와 등록 학사일정은 관리자가 작성한 상세 내용을, NEIS 학사일정은 내가 작성한 메모를 반환합니다.
- 쿼리 파라미터 세 개 중 **정확히 하나**만 보냅니다.

| 파라미터 | 일정 종류 | 읽는 곳 | 볼 수 있는 사람 |
| --- | --- | --- | --- |
| assessmentId | 수행평가 | `assessment.content` | 같은 학교 학생·관리자 |
| academicId | 등록 학사일정 | `academic.content` | 같은 학교 학생·관리자 |
| neisKey | NEIS 학사일정 | `calendar_detail` (내 메모) | 작성한 학생 본인 |

- 상세 내용이 없으면 에러가 아니라 200에 `content: null`로 응답합니다.
- `neisKey`는 학사일정 조회 응답의 값을 그대로 보냅니다. 서버는 해당 NEIS 일정이 실제로 있는지 확인하지 않고, 내 메모가 있는지만 찾습니다.

# Request

## Header

| 이름 | 요구 | 형식 |
| --- | --- | --- |
| Authorization | O | Bearer {accessToken} |

## Query Parameter

| 이름 | 타입 | 필수 | 기본값 | 예시 |
| --- | --- | --- | --- | --- |
| assessmentId | Long | 셋 중 하나 | - | `15` |
| academicId | Long | 셋 중 하나 | - | `3` |
| neisKey | String | 셋 중 하나 | - | `20261013_중간고사` |

# Response

## 200 OK

### Body

- 수행평가 · 등록 학사일정 (상세 내용 있음)

```json
{
  "calendarDetailId": null,
  "content": "준비물: 실험 가운, 보고서 양식은 과학실에서 배부"
}
```

- NEIS 학사일정 (내 메모 있음)

```json
{
  "calendarDetailId": 7,
  "content": "수학 1~3단원 복습하기"
}
```

- 상세 내용 없음 (종류 공통)

```json
{
  "calendarDetailId": null,
  "content": null
}
```

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| calendarDetailId | Long | X | 내 NEIS 메모의 아이디 (수정·삭제에 사용). 수행평가·등록 학사일정이거나 메모가 없으면 `null` |
| content | String | X | 상세 내용. 없으면 `null` |

## 400 Bad Request

- 식별값이 하나도 없음
- 식별값을 둘 이상 보냄
- `assessmentId`, `academicId`가 숫자가 아님
- `neisKey`가 빈 문자열

## 401 Unauthorized

- 토큰 없음 / 만료 / 위조

## 403 Forbidden

- 관리자 토큰으로 `neisKey` 조회

## 404 Not Found

- 토큰의 사용자가 존재하지 않음
- 수행평가 또는 등록 학사일정이 없거나 다른 학교의 일정

## 500 Internal Server Error

# 데이터 구조

이번 기능에서 컬럼을 추가했습니다(ERD 기준). DB에는 직접 반영해야 합니다(`ddl-auto` 기본값 `none`).

| 테이블 | 컬럼 | 타입 | NULL | 비고 |
| --- | --- | --- | --- | --- |
| assessment | content | VARCHAR(500) | NULL | 관리자가 작성하는 상세 내용 |
| academic | content | VARCHAR(500) | NULL | 관리자가 작성하는 상세 내용 |

# 구현 결정사항

명세에 없어 구현하면서 정한 내용입니다.

| 항목 | 결정 |
| --- | --- |
| `content` 길이 | ERD에 길이가 없어 `calendar_detail.content`와 같은 500자로 두었다 |
| 빈 `neisKey` | 공백만 있는 값(`?neisKey=` 포함)도 400. 형식(`yyyyMMdd_제목`)은 검사하지 않고, 형식이 달라도 메모가 없으므로 `content: null`로 응답한다 |
| 빈 `assessmentId`·`academicId` | `?assessmentId=`처럼 값 없이 보내면 보내지 않은 것으로 본다 (스프링 기본 동작) |
| 선생님 토큰 | 명세에 대상으로 없어 403(`FORBIDDEN`) |
| 수행평가 대상 반 | 같은 학교면 다른 반·학년·학년도의 수행평가도 조회된다 (명세의 "같은 학교" 기준) |
| 캘린더 표시 설정 | `calendar_setting`의 표시 여부와 관계없이 조회된다 |
| 관리자 학교 확인 | 관리자 토큰의 `sub`는 `admin_id`라 `admin` 테이블에서 학교를 찾는다. 관리자가 없으면 404(`USER_NOT_FOUND`) |
| 400 응답 코드 | 모두 `VALIDATION_FAILED` |
| 404 응답 코드 | 일정 없음·다른 학교 모두 `CALENDAR_SCHEDULE_NOT_FOUND` (다른 학교 일정의 존재 여부를 드러내지 않는다) |
