package com.moaskkyo.server.domain.subject.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.subject.domain.repository.SubjectRepository;
import com.moaskkyo.server.domain.subject.presentation.dto.response.GetSubjectListResponse;
import com.moaskkyo.server.global.client.neis.NeisSubjectClient;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class GetSubjectListService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final SubjectRepository subjectRepository;
    private final NeisSubjectClient client;
    private final TransactionTemplate transactions;
    private final Clock clock;

    public GetSubjectListResponse execute(Long adminId) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
        LocalDate today = LocalDate.now(clock);
        int year = today.getMonthValue() < 3 ? today.getYear() - 1 : today.getYear();
        Set<String> names = client.getNames(school.getAtptCode(), school.getSchoolCode(), year);
        if (names.isEmpty()) {
            return new GetSubjectListResponse(List.of());
        }

        return transactions.execute(status -> {
            School lockedSchool = schoolRepository.findByIdForUpdate(schoolId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
            Map<String, Subject> existing = new HashMap<>();
            for (Subject subject : subjectRepository.findBySchoolSchoolIdOrderBySubjectIdAsc(schoolId)) {
                existing.putIfAbsent(subject.getName(), subject);
            }
            List<GetSubjectListResponse.Item> items = new ArrayList<>();
            for (String name : names) {
                Subject subject = existing.get(name);
                if (subject == null) {
                    subject = subjectRepository.save(Subject.builder().school(lockedSchool).name(name).build());
                }
                items.add(new GetSubjectListResponse.Item(subject.getSubjectId(), name));
            }
            return new GetSubjectListResponse(items);
        });
    }
}
