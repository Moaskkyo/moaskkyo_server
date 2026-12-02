package com.moaskkyo.server.domain.subject.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.subject.domain.repository.SubjectRepository;
import com.moaskkyo.server.global.client.neis.NeisSubjectClient;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GetSubjectListServiceTest {

    @Test
    void repeatedFebruaryLookupReusesSubjectIdFromSameSchool() {
        var admins = mock(AdminRepository.class);
        var schools = mock(SchoolRepository.class);
        var subjects = mock(SubjectRepository.class);
        var client = mock(NeisSubjectClient.class);
        var transactions = new TransactionTemplate(mock(PlatformTransactionManager.class));
        var clock = Clock.fixed(Instant.parse("2026-02-28T14:59:59Z"), ZoneId.of("Asia/Seoul"));
        var service = new GetSubjectListService(admins, schools, subjects, client, transactions, clock);
        School school = School.builder().atptCode("J10").schoolCode("1234567").build();
        Subject saved = mock(Subject.class);
        when(saved.getSubjectId()).thenReturn(17L);
        when(saved.getName()).thenReturn("수학");
        when(admins.findSchoolIdByAdminId(1L)).thenReturn(Optional.of(2L));
        when(schools.findById(2L)).thenReturn(Optional.of(school));
        when(schools.findByIdForUpdate(2L)).thenReturn(Optional.of(school));
        when(client.getNames("J10", "1234567", 2025)).thenReturn(Set.of("수학"));
        when(subjects.findBySchoolSchoolIdOrderBySubjectIdAsc(2L))
                .thenReturn(List.of()).thenReturn(List.of(saved));
        when(subjects.save(any(Subject.class))).thenReturn(saved);

        assertEquals(17L, service.execute(1L).getItems().getFirst().getSubjectId());
        assertEquals(17L, service.execute(1L).getItems().getFirst().getSubjectId());
        verify(subjects, times(1)).save(any(Subject.class));
    }
}
