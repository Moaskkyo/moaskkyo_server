package com.moaskkyo.server.domain.exam.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import lombok.Getter;

@Getter
public class UpdateExamTimetableRequest {
    @Positive private int schoolYear;
    @Min(1) @Max(2) private int semester;
    @NotBlank private String type;
    @Positive private int grade;
    @NotEmpty private List<@NotNull @Positive Integer> classNumbers;
    @NotEmpty private List<@NotNull @Valid Slot> slots;

    @Getter
    public static class Slot {
        @NotNull private LocalDate date;
        @Positive private int period;
        @Positive private Long subjectId;
    }
}
