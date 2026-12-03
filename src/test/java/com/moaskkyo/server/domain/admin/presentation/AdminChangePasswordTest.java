package com.moaskkyo.server.domain.admin.presentation;

import com.moaskkyo.server.domain.admin.domain.Admin;
import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.admin.service.AdminChangePasswordService;
import com.moaskkyo.server.domain.admin.service.AdminLoginService;
import com.moaskkyo.server.domain.admin.service.AdminRefreshTokenService;
import com.moaskkyo.server.global.config.AppConfig;
import com.moaskkyo.server.global.security.RestAccessDeniedHandler;
import com.moaskkyo.server.global.security.RestAuthenticationEntryPoint;
import com.moaskkyo.server.global.security.SecurityConfig;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class,
        AppConfig.class, AdminChangePasswordService.class})
class AdminChangePasswordTest {

    private static final String PATH = "/api/admin/password";
    private static final String CHANGE = """
            {"currentPassword":"old-password","newPassword":"new-password"}
            """;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @MockitoBean
    private AdminRepository admins;
    @MockitoBean
    private AdminLoginService loginService;
    @MockitoBean
    private AdminRefreshTokenService refreshService;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void replacesHashForAuthenticatedAdminWhenCurrentPasswordMatches() throws Exception {
        Admin admin = Admin.builder().password(passwordEncoder.encode("old-password")).build();
        when(admins.findByIdForUpdate(1L)).thenReturn(Optional.of(admin));

        mvc.perform(patch(PATH).with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(CHANGE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("비밀번호를 변경했습니다."));

        assertTrue(passwordEncoder.matches("new-password", admin.getPassword()));
        assertFalse(passwordEncoder.matches("old-password", admin.getPassword()));
    }

    @Test
    void leavesHashIntactWhenCurrentPasswordIsWrong() throws Exception {
        String originalHash = passwordEncoder.encode("different-password");
        Admin admin = Admin.builder().password(originalHash).build();
        when(admins.findByIdForUpdate(1L)).thenReturn(Optional.of(admin));

        mvc.perform(patch(PATH).with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(CHANGE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_CURRENT_PASSWORD"));

        assertEquals(originalHash, admin.getPassword());
    }

    @Test
    void rejectsUnauthenticatedRequestsAndStudents() throws Exception {
        mvc.perform(patch(PATH).contentType(MediaType.APPLICATION_JSON).content(CHANGE))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch(PATH).with(role("STUDENT")).contentType(MediaType.APPLICATION_JSON).content(CHANGE))
                .andExpect(status().isForbidden());

        verifyNoInteractions(admins);
    }

    @Test
    void rejectsShortPasswordsAndPasswordsThatExceedTheBcryptByteLimit() throws Exception {
        mvc.perform(patch(PATH).with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON)
                        .content(CHANGE.replace("new-password", "short")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("newPassword"));
        mvc.perform(patch(PATH).with(role("ADMIN")).contentType(MediaType.APPLICATION_JSON)
                        .content(CHANGE.replace("new-password", "가".repeat(25))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        verifyNoInteractions(admins);
    }

    private RequestPostProcessor role(String role) {
        return jwt().jwt(token -> token.subject("1"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
