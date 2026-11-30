package com.moaskkyo.server.domain.supervisor.service;

import com.moaskkyo.server.domain.admin.domain.Admin;
import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.supervisor.domain.Supervisor;
import com.moaskkyo.server.domain.supervisor.domain.repository.SupervisorRepository;
import com.moaskkyo.server.domain.supervisor.presentation.dto.response.GetSupervisorListResponse;
import com.moaskkyo.server.domain.supervisor.presentation.dto.response.SupervisorSummaryResponse;
import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetSupervisorListService {

    // 요구사항에 명시된 층만 보여준다.
    private static final List<Integer> FLOORS = List.of(2, 3, 4);

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final SupervisorRepository supervisorRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public GetSupervisorListResponse execute(Long userId, Role role) {
        School school = resolveSchool(userId, role);
        LocalDate today = LocalDate.now(clock);

        Map<Integer, String> namesByFloor = new LinkedHashMap<>();
        for (Supervisor supervisor : supervisorRepository
                .findAllWithTeacherBySchoolIdAndDate(school.getSchoolId(), today)) {
            // 같은 층에 여러 명이 등록돼 있으면 먼저 등록된 한 명만 쓴다.
            namesByFloor.putIfAbsent(supervisor.getFloor(), supervisor.getTeacher().getDisplayName());
        }

        return GetSupervisorListResponse.builder()
                .date(today)
                .supervisors(FLOORS.stream()
                        .map(floor -> SupervisorSummaryResponse.builder()
                                .floor(floor)
                                .teacherName(namesByFloor.get(floor))
                                .build())
                        .toList())
                .build();
    }

    private School resolveSchool(Long userId, Role role) {
        if (role == Role.ADMIN) {
            return adminRepository.findById(userId)
                    .map(Admin::getSchool)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        }
        return userRepository.findWithSchoolByUserId(userId)
                .map(User::getSchool)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
