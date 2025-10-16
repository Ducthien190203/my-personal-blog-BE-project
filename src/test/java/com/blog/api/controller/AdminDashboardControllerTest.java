package com.blog.api.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blog.api.dto.dashboard.DashboardSummaryResponse;
import com.blog.api.dto.dashboard.DashboardSummaryResponse.RecentActivity;
import com.blog.api.dto.dashboard.DashboardSummaryResponse.Stats;
import com.blog.api.dto.dashboard.DashboardSummaryResponse.TopPost;
import com.blog.api.service.interfaces.AdminDashboardService;
import java.time.Instant;
import java.util.List;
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
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminDashboardService adminDashboardService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getSummaryShouldReturnDashboardData() throws Exception {
        DashboardSummaryResponse response = new DashboardSummaryResponse(
                new Stats(5, 3, 1, 1, 2000),
                List.of(new RecentActivity(1L, "Sample Post", "PUBLISHED", "Published", Instant.now())),
                List.of(new TopPost(1L, "Sample Post", 500, Instant.now())));

        when(adminDashboardService.getSummary()).thenReturn(response);

        mockMvc.perform(get("/api/admin/dashboard/summary").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.stats.totalPosts").value(5))
                .andExpect(jsonPath("$.data.topPosts[0].title").value("Sample Post"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getSummaryShouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard/summary").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void getSummaryShouldRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard/summary").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
