package com.moaskkyo.server.domain.calendar.presentation;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.calendar.domain.Academic;
import com.moaskkyo.server.domain.calendar.domain.repository.AcademicRepository;
import com.moaskkyo.server.domain.calendar.service.CreateAcademicScheduleService;
import com.moaskkyo.server.domain.calendar.service.DeleteAcademicScheduleService;
import com.moaskkyo.server.domain.calendar.service.GetAdminAcademicScheduleListService;
import com.moaskkyo.server.domain.calendar.service.UpdateAcademicScheduleService;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.security.RestAccessDeniedHandler;
import com.moaskkyo.server.global.security.RestAuthenticationEntryPoint;
import com.moaskkyo.server.global.security.SecurityConfig;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminAcademicScheduleController.class)
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class,
        UpdateAcademicScheduleService.class})
class AdminAcademicScheduleUpdateTest {

    private static final String PATH = "/api/admin/academics/{academicId}";
    private static final String UPDATE = """
            {"title":"  수정한 일정  ","content":null}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AdminRepository admins;

    @MockitoBean
    private AcademicRepository academics;

    @MockitoBean
    private CreateAcademicScheduleService createService;

    @MockitoBean
    private GetAdminAcademicScheduleListService listService;

    @MockitoBean
    private DeleteAcademicScheduleService deleteService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void updatesRegisteredScheduleAndClearsMemoWithoutChangingDates() throws Exception {
        School school = School.builder().build();
        LocalDate start = LocalDate.of(2026, 12, 3);
        LocalDate end = start.plusDays(1);
        Academic academic = Academic.builder()
                .school(school).title("기존 일정").startDate(start).endDate(end).content("기존 메모").build();
        when(admins.findSchoolByAdminId(1L)).thenReturn(Optional.of(school));
        when(academics.findByAcademicIdAndSchool(2L, school)).thenReturn(Optional.of(academic));

        mvc.perform(patch(PATH, 2).with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(UPDATE))
                .andExpect(status().isNoContent());

        assertEquals("수정한 일정", academic.getTitle());
        assertNull(academic.getContent());
        assertEquals(start, academic.getStartDate());
        assertEquals(end, academic.getEndDate());
    }

    @Test
    void returnsNotFoundWhenScheduleIsOutsideAdministratorsSchool() throws Exception {
        School school = School.builder().build();
        when(admins.findSchoolByAdminId(1L)).thenReturn(Optional.of(school));

        mvc.perform(patch(PATH, 2).with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(UPDATE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CALENDAR_SCHEDULE_NOT_FOUND"));

        verify(academics).findByAcademicIdAndSchool(2L, school);
    }

    @Test
    void rejectsExternalScheduleWithoutAnAcademicId() throws Exception {
        mvc.perform(patch(PATH, "null").with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(UPDATE))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(admins, academics);
    }

    @Test
    void rejectsStudentBeforeLookingUpSchedule() throws Exception {
        mvc.perform(patch(PATH, 2).with(role("STUDENT")).contentType(MediaType.APPLICATION_JSON).content(UPDATE))
                .andExpect(status().isForbidden());

        verifyNoInteractions(admins, academics);
    }

    @Test
    void rejectsBlankTitleBeforeLookingUpSchedule() throws Exception {
        mvc.perform(patch(PATH, 2).with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));

        verifyNoInteractions(admins, academics);
    }

    private RequestPostProcessor role(String role) {
        return jwt().jwt(token -> token.subject("1"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
