package com.moaskkyo.server.domain.calendar.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.calendar.domain.ScheduleType;
import com.moaskkyo.server.domain.calendar.domain.repository.AcademicRepository;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.AdminAcademicScheduleListResponse;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.AdminAcademicScheduleListResponse.Schedule;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.client.ExternalSchedule;
import com.moaskkyo.server.global.client.holiday.HolidayClient;
import com.moaskkyo.server.global.client.holiday.HolidayProperties;
import com.moaskkyo.server.global.client.neis.NeisScheduleClient;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetAdminAcademicScheduleListService {

    private static final int MAX_RANGE_DAYS = 42;

    private final AdminRepository adminRepository;
    private final AcademicRepository academicRepository;
    private final NeisScheduleClient neisScheduleClient;
    private final HolidayClient holidayClient;
    private final HolidayProperties holidayProperties;

    public AdminAcademicScheduleListResponse execute(Long adminId, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate) || ChronoUnit.DAYS.between(startDate, endDate) >= MAX_RANGE_DAYS) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }

        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        List<Schedule> schedules = new ArrayList<>();
        academicRepository.findAllBySchoolAndPeriod(school, startDate, endDate).forEach(academic ->
                schedules.add(new Schedule(ScheduleType.REGISTERED, academic.getAcademicId(), academic.getTitle(),
                        academic.getStartDate(), academic.getEndDate(), academic.getContent())));

        String holidayKey = holidayProperties.serviceKey();
        Set<ExternalSchedule> holidays = holidayKey == null || holidayKey.isBlank()
                ? Set.of()
                : new HashSet<>(holidayClient.getHolidays(startDate, endDate));
        holidays.forEach(holiday -> schedules.add(toSchedule(ScheduleType.HOLIDAY, holiday)));

        neisScheduleClient.getSchedules(school.getAtptCode(), school.getSchoolCode(), startDate, endDate).stream()
                .distinct()
                .filter(schedule -> !holidays.contains(schedule))
                .forEach(schedule -> schedules.add(toSchedule(ScheduleType.NEIS, schedule)));

        List<Schedule> inRange = schedules.stream()
                .filter(schedule -> !schedule.startDate().isAfter(endDate) && !schedule.endDate().isBefore(startDate))
                .sorted(Comparator.comparing(Schedule::startDate)
                        .thenComparing(Schedule::type)
                        .thenComparing(Schedule::title)
                        .thenComparing(Schedule::academicId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        return new AdminAcademicScheduleListResponse(startDate, endDate, inRange);
    }

    private Schedule toSchedule(ScheduleType type, ExternalSchedule schedule) {
        return new Schedule(type, null, schedule.title(), schedule.date(), schedule.date(), null);
    }
}
