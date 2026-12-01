# 선생님 교무실 위치 조회 — API 명세서

`GET /api/teachers/locations`

# 개요

- 로그인한 사용자가 **소속 학교 선생님 전체의 교무실 위치**를 조회하는 기능입니다.
- 이름 검색은 화면에서 처리하므로, 이 API는 **검색어를 받지 않고 전체를 반환**합니다.
- 학생만 조회할 수 있습니다. 관리자는 `/api/admin/teachers`에서 선생님 목록을 조회합니다.

# Request

## Header

| 이름 | 요구 | 형식 |
| --- | --- | --- |
| Authorization | O | Bearer {accessToken} |

## Query Parameter

없습니다.

# Response

## 200 OK

### Body

```json
{
  "teachers": [
    {
      "teacherId": 11,
      "teacherName": "김선생A",
      "placeName": "1학년 교무실",
      "floor": 2
    },
    {
      "teacherId": 12,
      "teacherName": "김선생B",
      "placeName": "3학년 교무실",
      "floor": 4
    },
    {
      "teacherId": 7,
      "teacherName": "박보검",
      "placeName": null,
      "floor": null
    }
  ]
}
```

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| teachers | Array | O | 소속 학교 선생님 전체. 없으면 빈 배열 |
| teachers[].teacherId | Long | O | 선생님 식별값 |
| teachers[].teacherName | String | O | 선생님 이름. 동명이인은 구분 문자가 붙은 이름 |
| teachers[].placeName | String | X | 배정된 교무실 이름. 배정이 없으면 `null` |
| teachers[].floor | Integer | X | 교무실이 있는 층. 배정이 없으면 `null` |

- 정렬은 **이름 가나다순**이고, 같은 이름이면 구분 문자 순입니다. (김선생A → 김선생B → 박보검) 구분 문자가 없는 선생님은 같은 이름의 구분 문자가 붙은 선생님보다 앞에 옵니다.
- 배정된 위치가 없으면 `placeName`과 `floor`가 **둘 다 `null`** 입니다. '위치 정보 없음' 문구는 화면에서 붙입니다.
- 장소 유형이 **교무실**인 장소만 위치로 봅니다. 이동교실이 배정돼 있어도 `placeName`과 `floor`는 `null`입니다.
- 검색 결과가 없을 때의 '검색 결과가 없습니다'도 화면 몫입니다. 서버는 전체만 내려줍니다.

## 400 Bad Request

해당 없음. 받는 입력이 없습니다.

## 401 Unauthorized

- 토큰이 없거나 만료됨

## 403 Forbidden

- 유저 외 토큰으로 요청 — `FORBIDDEN`

## 404 Not Found

- 토큰의 사용자를 찾을 수 없음 — `USER_NOT_FOUND`

## 409 Conflict

해당 없음.

## 500 Internal Server Error

- 서버 내부 오류 — `INTERNAL_SERVER_ERROR`

# 구현 결정사항

명세에 없어 구현하면서 정한 내용입니다.

| 항목 | 결정 |
| --- | --- |
| 경로를 나눈 이유 | `/api/admin/**`는 `SecurityConfig`에서 관리자 전용이라 학생이 닿지 못한다. 학생용 조회라 역할 중립 경로에 두고 역할 검사는 서비스에서 한다 |
| 403 대상 | 유저 전용이라 관리자·선생님 토큰은 모두 403. 에러코드는 `FORBIDDEN`을 쓴다 |
| 404 응답 코드 | 토큰의 학생을 찾지 못하면 `USER_NOT_FOUND` |
| 정렬 기준 | `name` 오름차순, 같은 이름이면 `suffix` 오름차순, 그래도 같으면 `teacher_id` 오름차순. MySQL은 오름차순에서 NULL을 먼저 두므로 구분 문자가 없는 선생님이 앞에 온다 |
| 가나다순 처리 | DB 정렬에 맡긴다. 한글 완성형은 코드포인트 순서가 가나다순과 같다 |
| 교무실 판별 | `place.type`이 `TEACHER_OFFICE`인 경우만 위치로 내린다. 다른 유형이 배정돼 있으면 `placeName`·`floor` 모두 `null` |
| `floor` 타입 | `place.floor`는 NOT NULL이지만 미배정이면 `null`이어야 해서 응답 DTO는 `Integer` |
| 조회 쿼리 | 학교 전체를 한 번에 내리므로 `place`를 `left join fetch` 해 N+1을 피한다 |

