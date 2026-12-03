package com.moaskkyo.server.domain.supervisor.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.supervisor.domain.Supervisor;
import com.moaskkyo.server.domain.supervisor.domain.repository.SupervisorRepository;
import com.moaskkyo.server.domain.supervisor.presentation.dto.response.AdminSupervisorSummaryResponse;
import com.moaskkyo.server.domain.supervisor.presentation.dto.response.GetAdminSupervisorListResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAdminSupervisorListService {

    // 요구사항에 명시된 층만 보여준다.
    private static final List<Integer> FLOORS = List.of(2, 3, 4);

    private final AdminRepository adminRepository;
    private final SupervisorRepository supervisorRepository;

    @Transactional(readOnly = true)
    public GetAdminSupervisorListResponse execute(Long adminId, LocalDate date) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        Map<Integer, Supervisor> supervisorsByFloor = new LinkedHashMap<>();
        for (Supervisor supervisor : supervisorRepository.findAllWithTeacherBySchoolIdAndDate(schoolId, date)) {
            // 학생 조회와 같이 같은 층에 여러 명이 있으면 먼저 등록된 한 명만 쓴다.
            supervisorsByFloor.putIfAbsent(supervisor.getFloor(), supervisor);
        }

        return GetAdminSupervisorListResponse.builder()
                .date(date)
                .supervisors(FLOORS.stream()
                        .map(floor -> {
                            Supervisor supervisor = supervisorsByFloor.get(floor);
                            return AdminSupervisorSummaryResponse.builder()
                                    .floor(floor)
                                    .teacherId(supervisor == null ? null : supervisor.getTeacher().getTeacherId())
                                    .teacherName(supervisor == null ? null : supervisor.getTeacher().getDisplayName())
                                    .build();
                        })
                        .toList())
                .build();
    }
}
