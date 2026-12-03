package com.moaskkyo.server.domain.exam.presentation.dto.request;

import com.moaskkyo.server.domain.exam.domain.ExamType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UpdateExamTimetableRequest {

    @Positive(message = "학년도를 확인해 주세요.")
    private int schoolYear;

    @Min(value = 1, message = "학기를 확인해 주세요.")
    @Max(value = 2, message = "학기를 확인해 주세요.")
    private int semester;

    @NotNull(message = "시험 종류를 선택해 주세요.")
    private ExamType type;

    @Positive(message = "학년을 확인해 주세요.")
    private int grade;

    @NotEmpty(message = "반을 선택해 주세요.")
    private List<@NotNull(message = "반을 확인해 주세요.") @Positive(message = "반을 확인해 주세요.") Integer> classNumbers;

    @NotEmpty(message = "시험 시간표를 입력해 주세요.")
    private List<@NotNull(message = "시험 시간표를 확인해 주세요.") @Valid Slot> slots;

    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    public static class Slot {

        @NotNull(message = "시험 날짜를 입력해 주세요.")
        private LocalDate date;

        @Positive(message = "교시를 확인해 주세요.")
        private int period;

        // 비우면 자습
        @Positive(message = "과목을 확인해 주세요.")
        private Long subjectId;
    }
}
