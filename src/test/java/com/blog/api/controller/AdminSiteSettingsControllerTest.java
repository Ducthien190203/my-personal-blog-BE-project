package com.blog.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blog.api.dto.settings.SiteSettingsRequest;
import com.blog.api.dto.settings.SiteSettingsResponse;
import com.blog.api.service.interfaces.SiteSettingsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AdminSiteSettingsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SiteSettingsService siteSettingsService;

    @Test
    @WithMockUser(username = "admin@myblog.local", roles = "ADMIN")
    void updateSettingsShouldReturnUpdatedSettings() throws Exception {
        // Given
        SiteSettingsRequest request = new SiteSettingsRequest("/new-login", "new-secret");
        SiteSettingsResponse expectedResponse = new SiteSettingsResponse("/new-login", "new-secret");

        when(siteSettingsService.updateSettings(any(SiteSettingsRequest.class)))
                .thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(put("/api/admin/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.loginEndpoint").value("/new-login"))
                .andExpect(jsonPath("$.data.loginSecret").value("new-secret"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateSettingsShouldReturnForbiddenForUserRole() throws Exception {
        // Given
        SiteSettingsRequest request = new SiteSettingsRequest("/new-login", "new-secret");

        // When & Then
        mockMvc.perform(put("/api/admin/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateSettingsShouldReturnUnauthorizedForUnauthenticated() throws Exception {
        // Given
        SiteSettingsRequest request = new SiteSettingsRequest("/new-login", "new-secret");

        // When & Then
        mockMvc.perform(put("/api/admin/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
