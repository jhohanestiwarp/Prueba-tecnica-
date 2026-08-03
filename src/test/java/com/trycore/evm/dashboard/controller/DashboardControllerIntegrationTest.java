package com.trycore.evm.dashboard.controller;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.trycore.evm.activity.entity.Activity;
import com.trycore.evm.activity.repository.ActivityRepository;
import com.trycore.evm.project.entity.Project;
import com.trycore.evm.project.repository.ProjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DashboardControllerIntegrationTest {

    private static final LocalDate CUT_OFF = LocalDate.of(2026, 6, 30);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @BeforeEach
    void resetDatabase() {
        activityRepository.deleteAll();
        projectRepository.deleteAll();
    }

    @Test
    void dashboardReturnsProjectSummaryConsolidatedMetricsAndActivities() throws Exception {
        Project project = persistProject("Alpha", "Main project");
        persistActivity(project, "Design", "1000.00", "50.00", "50.00", "400.00");
        persistActivity(project, "Build", "2000.00", "25.00", "20.00", "500.00");
        persistActivity(project, "Test", "500.00", "100.00", "80.00", "300.00");

        mockMvc.perform(get("/api/projects/{projectId}/dashboard", project.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.project.id").value(project.getId().intValue()))
                .andExpect(jsonPath("$.project.name").value("Alpha"))
                .andExpect(jsonPath("$.project.description").value("Main project"))
                .andExpect(jsonPath("$.project.cutOffDate").value("2026-06-30"))
                .andExpect(jsonPath("$.summary.bac").value(3500.00))
                .andExpect(jsonPath("$.summary.pv").value(1500.00))
                .andExpect(jsonPath("$.summary.ev").value(1300.00))
                .andExpect(jsonPath("$.summary.ac").value(1200.00))
                .andExpect(jsonPath("$.summary.cv").value(100.00))
                .andExpect(jsonPath("$.summary.sv").value(-200.00))
                .andExpect(jsonPath("$.summary.cpi").value(1.0833))
                .andExpect(jsonPath("$.summary.spi").value(0.8667))
                .andExpect(jsonPath("$.summary.costStatus").value("UNDER_BUDGET"))
                .andExpect(jsonPath("$.summary.scheduleStatus").value("BEHIND_SCHEDULE"))
                .andExpect(jsonPath("$.activities.length()").value(3));
    }

    @Test
    void dashboardExposesPerActivityMetrics() throws Exception {
        Project project = persistProject("Alpha", null);
        persistActivity(project, "Design", "1000.00", "50.00", "50.00", "400.00");

        mockMvc.perform(get("/api/projects/{projectId}/dashboard", project.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activities[0].name").value("Design"))
                .andExpect(jsonPath("$.activities[0].projectId").value(project.getId().intValue()))
                .andExpect(jsonPath("$.activities[0].bac").value(1000.00))
                .andExpect(jsonPath("$.activities[0].pv").value(500.00))
                .andExpect(jsonPath("$.activities[0].ev").value(500.00))
                .andExpect(jsonPath("$.activities[0].cv").value(100.00))
                .andExpect(jsonPath("$.activities[0].sv").value(0.00))
                .andExpect(jsonPath("$.activities[0].cpi").value(1.2500))
                .andExpect(jsonPath("$.activities[0].spi").value(1.0000))
                .andExpect(jsonPath("$.activities[0].eac").value(800.00))
                .andExpect(jsonPath("$.activities[0].vac").value(200.00))
                .andExpect(jsonPath("$.activities[0].costStatus").value("UNDER_BUDGET"))
                .andExpect(jsonPath("$.activities[0].scheduleStatus").value("ON_SCHEDULE"));
    }

    @Test
    void dashboardWithNoActivitiesReturnsNoDataSummaryAndEmptyList() throws Exception {
        Project project = persistProject("Empty", "No activities yet");

        mockMvc.perform(get("/api/projects/{projectId}/dashboard", project.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.bac").value(0.00))
                .andExpect(jsonPath("$.summary.pv").value(0.00))
                .andExpect(jsonPath("$.summary.ev").value(0.00))
                .andExpect(jsonPath("$.summary.ac").value(0.00))
                .andExpect(jsonPath("$.summary.cpi").value(nullValue()))
                .andExpect(jsonPath("$.summary.spi").value(nullValue()))
                .andExpect(jsonPath("$.summary.eac").value(nullValue()))
                .andExpect(jsonPath("$.summary.vac").value(nullValue()))
                .andExpect(jsonPath("$.summary.costStatus").value("NO_DATA"))
                .andExpect(jsonPath("$.summary.scheduleStatus").value("NO_DATA"))
                .andExpect(jsonPath("$.activities.length()").value(0));
    }

    @Test
    void dashboardReturns404WhenProjectDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/projects/{projectId}/dashboard", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("PROJECT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Project with id 9999 was not found"))
                .andExpect(jsonPath("$.path").value("/api/projects/9999/dashboard"));
    }

    @Test
    void dashboardRendersNullCpiWhenActualCostIsZero() throws Exception {
        Project project = persistProject("Alpha", null);
        persistActivity(project, "Design", "1000.00", "50.00", "30.00", "0.00");

        mockMvc.perform(get("/api/projects/{projectId}/dashboard", project.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.cpi").value(nullValue()))
                .andExpect(jsonPath("$.summary.eac").value(nullValue()))
                .andExpect(jsonPath("$.summary.vac").value(nullValue()))
                .andExpect(jsonPath("$.summary.costStatus").value("NOT_EVALUABLE"))
                .andExpect(jsonPath("$.activities[0].cpi").value(nullValue()))
                .andExpect(jsonPath("$.activities[0].costStatus").value("NOT_EVALUABLE"));
    }

    @Test
    void dashboardRendersNullSpiWhenPlannedValueIsZero() throws Exception {
        Project project = persistProject("Alpha", null);
        persistActivity(project, "Design", "1000.00", "0.00", "20.00", "100.00");

        mockMvc.perform(get("/api/projects/{projectId}/dashboard", project.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.spi").value(nullValue()))
                .andExpect(jsonPath("$.summary.scheduleStatus").value("NOT_EVALUABLE"))
                .andExpect(jsonPath("$.activities[0].spi").value(nullValue()))
                .andExpect(jsonPath("$.activities[0].scheduleStatus").value("NOT_EVALUABLE"));
    }

    private Project persistProject(String name, String description) {
        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setCutOffDate(CUT_OFF);
        return projectRepository.save(project);
    }

    private Activity persistActivity(Project project, String name, String bac, String plannedProgress,
            String actualProgress, String actualCost) {
        Activity activity = new Activity();
        activity.setProject(project);
        activity.setName(name);
        activity.setBac(new BigDecimal(bac));
        activity.setPlannedProgressPercentage(new BigDecimal(plannedProgress));
        activity.setActualProgressPercentage(new BigDecimal(actualProgress));
        activity.setActualCost(new BigDecimal(actualCost));
        return activityRepository.save(activity);
    }
}
