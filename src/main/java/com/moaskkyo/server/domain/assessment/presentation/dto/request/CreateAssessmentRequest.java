package com.moaskkyo.server.domain.assessment.presentation.dto.request;

import com.moaskkyo.server.domain.assessment.domain.Assessment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateAssessmentRequest {

    @NotNull(message = "과목을 선택해 주세요.")
    @Positive(message = "과목을 확인해 주세요.")
    private Long subjectId;

    @NotBlank(message = "수행평가 이름을 입력해 주세요.")
    @Size(max = Assessment.TITLE_MAX_LENGTH, message = "수행평가 이름은 {max}자 이하로 입력해 주세요.")
    private String title;

    @Positive(message = "학년을 확인해 주세요.")
    private int grade;

    // 학년 전체가 대상이면 그 학년의 반을 모두 보낸다.
    @NotEmpty(message = "반을 선택해 주세요.")
    private List<@NotNull(message = "반을 확인해 주세요.") @Positive(message = "반을 확인해 주세요.") Integer> classNumbers;

    // 마감일만 있으면 시작일과 종료일에 같은 날짜를 보낸다.
    @NotNull(message = "시작일을 입력해 주세요.")
    private LocalDate startDate;

    @NotNull(message = "종료일을 입력해 주세요.")
    private LocalDate endDate;

    @Size(max = Assessment.CONTENT_MAX_LENGTH, message = "상세 내용은 {max}자 이하로 입력해 주세요.")
    private String content;
}
