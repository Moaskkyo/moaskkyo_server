package com.moaskkyo.server.domain.calendar.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.calendar.domain.Academic;
import com.moaskkyo.server.domain.calendar.domain.ScheduleType;
import com.moaskkyo.server.domain.calendar.domain.repository.AcademicRepository;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.AdminAcademicScheduleListResponse.Schedule;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.client.ExternalSchedule;
import com.moaskkyo.server.global.client.holiday.HolidayClient;
import com.moaskkyo.server.global.client.holiday.HolidayProperties;
import com.moaskkyo.server.global.client.neis.NeisScheduleClient;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GetAdminAcademicScheduleListServiceTest {

    private final AdminRepository admins = mock(AdminRepository.class);
    private final AcademicRepository academics = mock(AcademicRepository.class);
    private final NeisScheduleClient neis = mock(NeisScheduleClient.class);
    private final HolidayClient holidays = mock(HolidayClient.class);

    private final School school = School.builder().atptCode("J10").schoolCode("1234567").build();
    private final LocalDate start = LocalDate.of(2026, 3, 1);
    private final LocalDate end = LocalDate.of(2026, 3, 31);

    @Test
    void combinesSchoolSchedulesAndHolidaysWithNoDuplicateHoliday() {
        var holiday = new ExternalSchedule(start, "삼일절");
        var entranceCeremony = new ExternalSchedule(start.plusDays(2), "입학식");
        var registered = Academic.builder()
                .school(school)
                .title("학교 행사")
                .startDate(end)
                .endDate(end.plusDays(1))
                .content("강당에서 진행")
                .build();
        when(admins.findSchoolByAdminId(1L)).thenReturn(Optional.of(school));
        when(academics.findAllBySchoolAndPeriod(school, start, end)).thenReturn(List.of(registered));
        when(holidays.getHolidays(start, end)).thenReturn(List.of(holiday));
        when(neis.getSchedules("J10", "1234567", start, end)).thenReturn(List.of(holiday, entranceCeremony));
        var service = new GetAdminAcademicScheduleListService(admins, academics, neis, holidays,
                new HolidayProperties("test-key"));

        var response = service.execute(1L, start, end);

        assertEquals(List.of(ScheduleType.HOLIDAY, ScheduleType.NEIS, ScheduleType.REGISTERED),
                response.schedules().stream().map(Schedule::type).toList());
        assertEquals(end.plusDays(1), response.schedules().getLast().endDate());
        assertEquals("강당에서 진행", response.schedules().getLast().content());
    }

    @Test
    void showsAcademicSchedulesWhileHolidayKeyIsUnconfigured() {
        when(admins.findSchoolByAdminId(1L)).thenReturn(Optional.of(school));
        when(neis.getSchedules("J10", "1234567", start, end)).thenReturn(List.of(new ExternalSchedule(start, "행사")));
        var service = new GetAdminAcademicScheduleListService(admins, academics, neis, holidays,
                new HolidayProperties(""));

        var response = service.execute(1L, start, end);

        assertEquals(List.of(ScheduleType.NEIS), response.schedules().stream().map(Schedule::type).toList());
        verifyNoInteractions(holidays);
    }
}
