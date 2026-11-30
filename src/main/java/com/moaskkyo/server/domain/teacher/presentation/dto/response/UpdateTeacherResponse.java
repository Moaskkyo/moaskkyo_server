package com.moaskkyo.server.domain.teacher.presentation.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.ALWAYS)
public class UpdateTeacherResponse {

    private final Long teacherId;
    private final String name;
    private final String displayName;
    private final Long subjectId;
    private final String subjectName;
    private final Long placeId;
    private final Integer floor;
    private final String officeName;
    private final String message;

    public static UpdateTeacherResponse from(Teacher teacher) {
        Subject subject = teacher.getSubject();
        Place place = teacher.getPlace();
        return new UpdateTeacherResponse(
                teacher.getTeacherId(),
                teacher.getOriginalName(),
                teacher.getDisplayName(),
                subject == null ? null : subject.getSubjectId(),
                subject == null ? null : subject.getName(),
                place == null ? null : place.getPlaceId(),
                place == null ? null : place.getFloor(),
                place == null ? null : place.getName(),
                "선생님 정보를 수정했어요.");
    }
}
