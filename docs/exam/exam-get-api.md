# 학생 시험 시간표 조회 API

`GET /api/exams`

## 개요

- 관리자가 등록한 시험 시간표 중 로그인한 학생의 학교·학년에 해당하는 시험 하나를 조회하는 기능입니다.
- 시험은 학년도·학기·종류(중간/기말)로 구분합니다.
- 오늘 기준 진행 중이거나 가장 가까운 다음 시험을 반환하고, 다음 시험이 없으면 가장 최근 시험을 반환합니다.
- 현재 학년도의 시험만 대상이며, 학년도는 3월 1일에 바뀝니다.
- 등록된 시험이 없으면 에러가 아니라 200에 `exam: null`로 응답합니다.

## Request

### Header

| 이름 | 요구 | 형식 |
| --- | --- | --- |
| Authorization | O | Bearer {accessToken} |

## Response

### 200 OK

- 시험이 있을 경우

```json
{
  "exam": {
    "schoolYear": 2026,
    "semester": 2,
    "type": "FINAL",
    "grade": 2,
    "days": [
      {
        "date": "2026-12-08",
        "subjects": [
          { "period": 1, "subjectName": "국어" },
          { "period": 2, "subjectName": "수학" }
        ]
      }
    ]
  }
}
```

- 등록된 시험이 없을 경우

```json
{
  "exam": null
}
```

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| exam | Object | X | 시험 정보. 없으면 `null` |
| exam.schoolYear | Integer | O | 학년도 |
| exam.semester | Integer | O | 학기 (1, 2) |
| exam.type | String(ENUM) | O | `MIDTERM`(중간), `FINAL`(기말) |
| exam.grade | Integer | O | 대상 학년 |
| exam.days | Array | O | 시험 날짜 목록 (날짜 오름차순) |
| exam.days[].date | String | O | 시험 날짜 (`yyyy-MM-dd`) |
| exam.days[].subjects | Array | O | 그날의 과목 목록 (교시 오름차순) |
| exam.days[].subjects[].period | Integer | O | 교시 |
| exam.days[].subjects[].subjectName | String | O | 과목 이름 |

### 401 Unauthorized

- 토큰 없음 / 만료 / 위조

### 403 Forbidden

- 관리자 토큰으로 호출

### 404 Not Found

- 토큰의 사용자가 존재하지 않음

### 500 Internal Server Error

## 구현 결정사항

| 항목 | 결정 |
| --- | --- |
| 조회 기준 반 | 관리자 시험 시간표(`PUT /api/admin/exam-timetables`)가 **반별**로 저장되므로 학교·학년에 더해 **학생 본인의 반**으로 조회한다. 학년만으로 조회하면 같은 교시가 반 수만큼 중복된다. |
| 허용 역할 | `STUDENT`만 허용. `ADMIN`과 `TEACHER`는 403 (선생님은 학년·반 정보가 없음) |
| 시험 선택 | 학기+종류로 묶은 뒤 시작일 순으로 정렬해, **마지막 날이 오늘 이후인 첫 시험**(진행 중 포함)을 고른다. 없으면 가장 최근 시험 |
| 자습 교시 | `subject_id`가 비어 있는 교시는 관리자 조회와 같이 `subjectName: "자습"`으로 내려준다 |

## 참고

- `exam_table`은 `ExamTimetable` 엔티티로 관리한다. `ddl-auto=update`로 서버를 실행하면 테이블이 만들어진다.
- `type` 컬럼은 MySQL enum 타입이 아니라 `varchar(20)`으로 만든다.
