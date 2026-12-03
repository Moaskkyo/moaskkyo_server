# 관리자 API 정리

모든 API는 `Authorization: Bearer {관리자 accessToken}`이 필요하다. 학생 · 선생님 토큰은 403.
날짜는 `yyyy-MM-dd`, 시간은 `HH:mm`.

## 비밀번호 변경

`PATCH /api/admin/password`는 로그인한 관리자의 비밀번호를 변경한다.
요청 본문에 `currentPassword`와 `newPassword`를 보낸다. 새 비밀번호는 최소 8자이고 UTF-8 기준 72바이트 이하여야 한다.
변경에 성공하면 200과 `{ "message": "비밀번호를 변경했습니다." }`를 반환한다.
현재 비밀번호가 틀리면 400 `INVALID_CURRENT_PASSWORD`, 입력값이 유효하지 않으면 400 `VALIDATION_FAILED`를 반환한다.

## 학사 일정 삭제

`DELETE /api/admin/academics/{academicId}` → 204. 없는 일정이면 404 `CALENDAR_SCHEDULE_NOT_FOUND`

## 하교 시간 (`/api/admin/home-times`)

하루에 하나만 등록할 수 있다. 학생 홈의 "하교까지 남은 시간"이 이 값을 쓴다.

| 메서드 | 경로 | 요청 | 응답 |
| --- | --- | --- | --- |
| GET | `?startDate=&endDate=` (최대 42일) | | `{ "items": [{ "homeTimeId", "date", "dismissalTime" }] }` |
| POST | | `{ "date": "2026-12-07", "dismissalTime": "16:30" }` | 201, 항목 하나. 같은 날짜가 있으면 409 `HOME_TIME_ALREADY_EXISTS` |
| PATCH | `/{homeTimeId}` | `{ "dismissalTime": "15:30" }` | 200, 항목 하나 |
| DELETE | `/{homeTimeId}` | | 204 |

- 관리자 토큰으로 `GET /api/countdowns`도 호출할 수 있다. (학교의 오늘 하교 시간)

## 수행평가 (`/api/admin/assessments`)

| 메서드 | 경로 | 요청 | 응답 |
| --- | --- | --- | --- |
| GET | `?schoolYear=` (비우면 현재 학년도) | | `{ "schoolYear", "items": [수행평가] }` |
| POST | | 아래 본문 | 201, 수행평가 |
| PATCH | `/{assessmentId}` | 아래 본문 (전체 값) | 200, 수행평가 |
| DELETE | `/{assessmentId}` | | 204 |

```json
{
  "subjectId": 3,
  "title": "수학 탐구 보고서",
  "grade": 2,
  "classNumbers": [1, 2, 3],
  "startDate": "2026-11-03",
  "endDate": "2026-11-03",
  "content": "A4 2쪽"
}
```

- 응답 수행평가: `assessmentId, subjectId, subjectName, title, schoolYear, grade, classNumbers, startDate, endDate, content`
- 화면에 마감일만 있으면 `startDate`, `endDate`에 같은 날짜를 보낸다.
- "전체 반"이면 그 학년의 반을 모두 `classNumbers`에 넣는다.
- 학년도는 `startDate` 기준으로 서버가 정한다. (3월 1일에 바뀜)
- 목록의 과목 · 학년 · 반 필터와 검색은 화면에서 한다.

## 시험 시간표 삭제

`DELETE /api/admin/exam-timetables?schoolYear=2026&semester=2&type=FINAL&grade=2[&classNumber=3]` → 204

- `classNumber`를 비우면 그 학년의 모든 반을 지운다. 지울 것이 없어도 204.
- 조회 `GET`, 등록 · 수정 `PUT`은 기존과 같다.

## 자습 감독 (`/api/admin/supervisors`)

| 메서드 | 경로 | 요청 | 응답 |
| --- | --- | --- | --- |
| GET | `?date=2026-12-07` | | `{ "date", "supervisors": [{ "floor", "teacherId", "teacherName" }] }` (2 · 3 · 4층, 비어 있으면 null) |
| PUT | | `{ "date": "2026-12-07", "floor": 3, "teacherId": 7 }` | 200, `{ "floor", "teacherId", "teacherName" }` |

- 이미 배정된 날짜 · 층에 PUT하면 새 선생님으로 바뀐다. (등록과 변경을 함께 처리)

## 선생님 교무실 (`/api/admin/teachers`)

- 등록 `POST` · 수정 `PATCH` 요청의 `floor`, `officeName` 대신 `placeId`를 보낸다.
- 교무실은 장소 관리(`/api/admin/places`)에 먼저 등록한 것 중에서 고른다. 없는 장소면 404 `PLACE_NOT_FOUND`.
- 수정에서 `"placeId": null`을 보내면 교무실 연결을 해제한다. 응답의 `floor`, `officeName`, `placeId`는 기존과 같다.

## 학교 정보 (`/api/admin/school`)

`GET /api/admin/school` → 200

```json
{ "schoolName": "대덕소프트웨어마이스터고등학교", "inviteCode": "MOA123" }
```

- `inviteCode`는 학생 회원가입에 쓰는 학교 초대 코드다. 설정 화면의 "학교 코드"에 보여 준다.
