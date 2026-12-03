package com.moaskkyo.server.domain.exam.service;

import com.moaskkyo.server.domain.exam.domain.ExamTimetable;
import com.moaskkyo.server.domain.exam.domain.repository.ExamTimetableRepository;
import com.moaskkyo.server.domain.exam.presentation.dto.response.ExamDayResponse;
import com.moaskkyo.server.domain.exam.presentation.dto.response.ExamResponse;
import com.moaskkyo.server.domain.exam.presentation.dto.response.ExamSubjectResponse;
import com.moaskkyo.server.domain.exam.presentation.dto.response.GetExamResponse;
import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetExamService {

    // 학년도는 3월 1일에 바뀐다.
    private static final int SCHOOL_YEAR_START_MONTH = 3;

    private final UserRepository userRepository;
    private final ExamTimetableRepository examTimetableRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public GetExamResponse execute(Long userId, Role role) {
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        LocalDate today = LocalDate.now(clock);
        int schoolYear = today.getMonthValue() >= SCHOOL_YEAR_START_MONTH ? today.getYear() : today.getYear() - 1;

        // 시험 시간표는 반별로 저장되므로 학생의 반 기준으로 조회한다. (날짜 · 교시 오름차순)
        List<ExamTimetable> examTimetables = examTimetableRepository.findAllByClass(
                user.getSchool().getSchoolId(), schoolYear, user.getGrade(), user.getClassNumber());
        if (examTimetables.isEmpty()) {
            return GetExamResponse.builder().exam(null).build();
        }

        // 시작일 순으로 시험(학기 + 종류)을 묶는다. 끝나지 않은 첫 시험, 없으면 가장 최근 시험을 고른다.
        List<List<ExamTimetable>> exams = new ArrayList<>(examTimetables.stream()
                .collect(Collectors.groupingBy(examTimetable -> examTimetable.getSemester() + "_" + examTimetable.getType(),
                        LinkedHashMap::new, Collectors.toList()))
                .values());
        List<ExamTimetable> selected = exams.stream()
                .filter(exam -> !exam.getLast().getDate().isBefore(today))
                .findFirst()
                .orElse(exams.getLast());

        Map<LocalDate, List<ExamTimetable>> examTimetablesByDate = selected.stream()
                .collect(Collectors.groupingBy(ExamTimetable::getDate, LinkedHashMap::new, Collectors.toList()));
        List<ExamDayResponse> days = examTimetablesByDate.entrySet().stream()
                .map(entry -> ExamDayResponse.builder()
                        .date(entry.getKey())
                        .subjects(entry.getValue().stream()
                                .map(examTimetable -> ExamSubjectResponse.builder()
                                        .period(examTimetable.getPeriod())
                                        .subjectName(examTimetable.getSubjectName())
                                        .build())
                                .toList())
                        .build())
                .toList();

        ExamTimetable first = selected.getFirst();
        return GetExamResponse.builder()
                .exam(ExamResponse.builder()
                        .schoolYear(schoolYear)
                        .semester(first.getSemester())
                        .type(first.getType())
                        .grade(user.getGrade())
                        .days(days)
                        .build())
                .build();
    }
}
