package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.teacher.domain.Teacher;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.List;
import java.util.Objects;

final class TeacherNameSuffix {

    private TeacherNameSuffix() {
    }

    static String assign(List<Teacher> sameNameTeachers, Boolean confirmSameName) {
        if (sameNameTeachers.isEmpty()) {
            return null;
        }
        if (!Boolean.TRUE.equals(confirmSameName)) {
            throw new BusinessException(ErrorCode.TEACHER_SAME_NAME_EXISTS);
        }

        char nextSuffix = (char) (sameNameTeachers.stream()
                .map(Teacher::getSuffix)
                .filter(Objects::nonNull)
                .mapToInt(suffix -> suffix.charAt(0))
                .max()
                .orElse('A' - 1) + 1);
        List<Teacher> teachersWithoutSuffix = sameNameTeachers.stream()
                .filter(teacher -> teacher.getSuffix() == null)
                .toList();
        if (nextSuffix + teachersWithoutSuffix.size() > 'Z') {
            throw new BusinessException(ErrorCode.TEACHER_SAME_NAME_LIMIT_REACHED);
        }
        for (Teacher teacher : teachersWithoutSuffix) {
            teacher.assignSuffix(nextSuffix++);
        }
        return String.valueOf(nextSuffix);
    }
}
