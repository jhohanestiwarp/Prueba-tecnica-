package com.trycore.evm.activity.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;
import com.trycore.evm.activity.entity.Activity;
import com.trycore.evm.activity.repository.ActivityRepository;
import com.trycore.evm.project.entity.Project;
import com.trycore.evm.project.repository.ProjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ActivityControllerIntegrationTest {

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

    // ---------- POST ----------

    @Test
    void createReturns201WithLocationHeaderAndBody() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("  Foundations  ", "1000.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        org.hamcrest.Matchers.matchesPattern("/api/projects/" + projectId + "/activities/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.projectId").value(projectId.intValue()))
                .andExpect(jsonPath("$.name").value("Foundations"))
                .andExpect(jsonPath("$.bac").value(1000.00))
                .andExpect(jsonPath("$.plannedProgressPercentage").value(40.00))
                .andExpect(jsonPath("$.actualProgressPercentage").value(25.00))
                .andExpect(jsonPath("$.actualCost").value(300.00))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        assertThat(activityRepository.count()).isEqualTo(1);
    }

    @Test
    void createReturns404WhenProjectDoesNotExist() throws Exception {
        String body = activityJson("Task", "1000.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", 9999)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("PROJECT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Project with id 9999 was not found"));

        assertThat(activityRepository.count()).isZero();
    }

    @Test
    void createReturns400WhenNameIsBlank() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("", "1000.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").value("Activity name is required"));
    }

    @Test
    void createReturns400WhenNameIsWhitespaceOnly() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("     ", "1000.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").value("Activity name is required"));
    }

    @Test
    void createReturns400WhenNameExceedsMaxLength() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("a".repeat(121), "1000.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name")
                        .value("Activity name must not exceed 120 characters"));
    }

    @Test
    void createReturns400WhenBacIsNull() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", null, "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.bac").value("BAC is required"));
    }

    @Test
    void createReturns400WhenBacIsZero() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "0.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.bac").value("BAC must be greater than zero"));
    }

    @Test
    void createReturns400WhenBacIsNegative() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "-10.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.bac").value("BAC must be greater than zero"));
    }

    @Test
    void createReturns400WhenBacHasMoreThanTwoDecimals() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "1000.123", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.bac")
                        .value("BAC must have at most 17 integer digits and 2 decimals"));
    }

    @Test
    void createReturns400WhenPlannedProgressIsNegative() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "1000.00", "-1.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.plannedProgressPercentage")
                        .value("Planned progress percentage must be at least 0.00"));
    }

    @Test
    void createReturns400WhenPlannedProgressAbove100() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "1000.00", "100.01", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.plannedProgressPercentage")
                        .value("Planned progress percentage must not exceed 100.00"));
    }

    @Test
    void createReturns400WhenActualProgressIsNegative() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "1000.00", "40.00", "-5.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.actualProgressPercentage")
                        .value("Actual progress percentage must be at least 0.00"));
    }

    @Test
    void createReturns400WhenActualProgressAbove100() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "1000.00", "40.00", "150.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.actualProgressPercentage")
                        .value("Actual progress percentage must not exceed 100.00"));
    }

    @Test
    void createReturns400WhenActualCostIsNull() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "1000.00", "40.00", "25.00", null);

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.actualCost").value("Actual cost is required"));
    }

    @Test
    void createReturns400WhenActualCostIsNegative() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Task", "1000.00", "40.00", "25.00", "-1.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.actualCost").value("Actual cost must be zero or greater"));
    }

    @Test
    void createReturns400ExposingErrorContract() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("", "1000.00", "40.00", "25.00", "300.00");

        mockMvc.perform(post("/api/projects/{projectId}/activities", projectId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/" + projectId + "/activities"))
                .andExpect(jsonPath("$.validationErrors").isMap());
    }

    // ---------- GET list ----------

    @Test
    void getAllReturns200WithActivitiesOrderedById() throws Exception {
        Project project = persistProject("Alpha");
        persistActivity(project, "First", "100.00", "10.00", "5.00", "10.00");
        persistActivity(project, "Second", "200.00", "20.00", "15.00", "20.00");

        mockMvc.perform(get("/api/projects/{projectId}/activities", project.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("First"))
                .andExpect(jsonPath("$[1].name").value("Second"))
                .andExpect(jsonPath("$[0].projectId").value(project.getId().intValue()));
    }

    @Test
    void getAllReturns200WithEmptyListWhenProjectHasNoActivities() throws Exception {
        Long projectId = persistProject("Alpha").getId();

        mockMvc.perform(get("/api/projects/{projectId}/activities", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void getAllReturns404WhenProjectDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/projects/{projectId}/activities", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("PROJECT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Project with id 9999 was not found"));
    }

    // ---------- GET single ----------

    @Test
    void getByIdReturns200WhenActivityExists() throws Exception {
        Project project = persistProject("Alpha");
        Activity activity = persistActivity(project, "Task", "800.00", "30.00", "20.00", "150.00");

        mockMvc.perform(get("/api/projects/{projectId}/activities/{activityId}",
                project.getId(), activity.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(activity.getId()))
                .andExpect(jsonPath("$.projectId").value(project.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Task"))
                .andExpect(jsonPath("$.bac").value(800.00));
    }

    @Test
    void getByIdReturns404WithContractWhenActivityDoesNotExist() throws Exception {
        Long projectId = persistProject("Alpha").getId();

        mockMvc.perform(get("/api/projects/{projectId}/activities/{activityId}", projectId, 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("ACTIVITY_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Activity with id 9999 was not found in project " + projectId))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/" + projectId + "/activities/9999"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());
    }

    @Test
    void getByIdReturns404WhenActivityBelongsToAnotherProject() throws Exception {
        Project owner = persistProject("Owner");
        Project other = persistProject("Other");
        Activity activity = persistActivity(owner, "Task", "800.00", "30.00", "20.00", "150.00");

        mockMvc.perform(get("/api/projects/{projectId}/activities/{activityId}",
                other.getId(), activity.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ACTIVITY_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Activity with id " + activity.getId()
                                + " was not found in project " + other.getId()));
    }

    // ---------- PUT ----------

    @Test
    void updateReturns200AndModifiesActivity() throws Exception {
        Project project = persistProject("Alpha");
        Activity activity = persistActivity(project, "Old", "100.00", "10.00", "5.00", "10.00");
        String body = activityJson("  Updated  ", "2000.00", "60.00", "45.00", "900.00");

        mockMvc.perform(put("/api/projects/{projectId}/activities/{activityId}",
                project.getId(), activity.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(activity.getId()))
                .andExpect(jsonPath("$.projectId").value(project.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Updated"))
                .andExpect(jsonPath("$.bac").value(2000.00))
                .andExpect(jsonPath("$.plannedProgressPercentage").value(60.00))
                .andExpect(jsonPath("$.actualProgressPercentage").value(45.00))
                .andExpect(jsonPath("$.actualCost").value(900.00));
    }

    @Test
    void updatePreservesIdProjectAndCreatedAtAndChangesUpdatedAt() throws Exception {
        Project project = persistProject("Alpha");
        Long activityId = persistActivity(project, "Original", "100.00", "10.00", "5.00", "10.00").getId();
        Activity beforeUpdate = activityRepository.findById(activityId).orElseThrow();
        Instant createdAtBefore = beforeUpdate.getCreatedAt();
        Instant updatedAtBefore = beforeUpdate.getUpdatedAt();
        String body = activityJson("Changed", "300.00", "40.00", "35.00", "120.00");

        MvcResult result = mockMvc.perform(put("/api/projects/{projectId}/activities/{activityId}",
                project.getId(), activityId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(activityId.intValue()))
                .andExpect(jsonPath("$.projectId").value(project.getId().intValue()))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Instant createdAtReturned = Instant.parse(JsonPath.read(responseBody, "$.createdAt"));
        Instant updatedAtReturned = Instant.parse(JsonPath.read(responseBody, "$.updatedAt"));
        assertThat(createdAtReturned).isEqualTo(createdAtBefore);
        assertThat(updatedAtReturned).isAfter(updatedAtBefore);

        Activity afterUpdate = activityRepository.findById(activityId).orElseThrow();
        assertThat(afterUpdate.getId()).isEqualTo(activityId);
        assertThat(afterUpdate.getProject().getId()).isEqualTo(project.getId());
        assertThat(afterUpdate.getCreatedAt()).isEqualTo(createdAtBefore);
        assertThat(afterUpdate.getUpdatedAt()).isAfter(updatedAtBefore);
        assertThat(afterUpdate.getName()).isEqualTo("Changed");
        assertThat(afterUpdate.getBac()).isEqualByComparingTo("300.00");
    }

    @Test
    void updateReturns404WhenActivityDoesNotExist() throws Exception {
        Long projectId = persistProject("Alpha").getId();
        String body = activityJson("Any", "100.00", "10.00", "5.00", "10.00");

        mockMvc.perform(put("/api/projects/{projectId}/activities/{activityId}", projectId, 9999)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ACTIVITY_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Activity with id 9999 was not found in project " + projectId));
    }

    @Test
    void updateReturns404WhenActivityBelongsToAnotherProject() throws Exception {
        Project owner = persistProject("Owner");
        Project other = persistProject("Other");
        Activity activity = persistActivity(owner, "Task", "100.00", "10.00", "5.00", "10.00");
        String body = activityJson("Changed", "200.00", "20.00", "15.00", "20.00");

        mockMvc.perform(put("/api/projects/{projectId}/activities/{activityId}",
                other.getId(), activity.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ACTIVITY_NOT_FOUND"));

        Activity unchanged = activityRepository.findById(activity.getId()).orElseThrow();
        assertThat(unchanged.getName()).isEqualTo("Task");
    }

    @Test
    void updateReturns400WhenDataIsInvalid() throws Exception {
        Project project = persistProject("Alpha");
        Activity activity = persistActivity(project, "Original", "100.00", "10.00", "5.00", "10.00");
        String body = activityJson("", "100.00", "10.00", "5.00", "10.00");

        mockMvc.perform(put("/api/projects/{projectId}/activities/{activityId}",
                project.getId(), activity.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").value("Activity name is required"));
    }

    // ---------- DELETE ----------

    @Test
    void deleteReturns204AndRemovesActivity() throws Exception {
        Project project = persistProject("Alpha");
        Activity activity = persistActivity(project, "ToDelete", "100.00", "10.00", "5.00", "10.00");

        mockMvc.perform(delete("/api/projects/{projectId}/activities/{activityId}",
                project.getId(), activity.getId()))
                .andExpect(status().isNoContent());

        assertThat(activityRepository.findById(activity.getId())).isEmpty();
        assertThat(activityRepository.count()).isZero();
    }

    @Test
    void deleteReturns404WhenActivityDoesNotExist() throws Exception {
        Long projectId = persistProject("Alpha").getId();

        mockMvc.perform(delete("/api/projects/{projectId}/activities/{activityId}", projectId, 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ACTIVITY_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Activity with id 9999 was not found in project " + projectId));
    }

    @Test
    void deleteReturns404WhenActivityBelongsToAnotherProject() throws Exception {
        Project owner = persistProject("Owner");
        Project other = persistProject("Other");
        Activity activity = persistActivity(owner, "Task", "100.00", "10.00", "5.00", "10.00");

        mockMvc.perform(delete("/api/projects/{projectId}/activities/{activityId}",
                other.getId(), activity.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ACTIVITY_NOT_FOUND"));

        assertThat(activityRepository.findById(activity.getId())).isPresent();
    }

    // ---------- Contract & cascade ----------

    @Test
    void responseExposesOnlyDtoFieldsNotJpaEntity() throws Exception {
        Project project = persistProject("Alpha");
        Activity activity = persistActivity(project, "Task", "100.00", "10.00", "5.00", "10.00");

        mockMvc.perform(get("/api/projects/{projectId}/activities/{activityId}",
                project.getId(), activity.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.projectId").exists())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.bac").exists())
                .andExpect(jsonPath("$.plannedProgressPercentage").exists())
                .andExpect(jsonPath("$.actualProgressPercentage").exists())
                .andExpect(jsonPath("$.actualCost").exists())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists())
                .andExpect(jsonPath("$.project").doesNotExist())
                .andExpect(jsonPath("$.length()").value(9));
    }

    @Test
    void deletingProjectCascadesToActivities() throws Exception {
        Project project = persistProject("Alpha");
        persistActivity(project, "First", "100.00", "10.00", "5.00", "10.00");
        persistActivity(project, "Second", "200.00", "20.00", "15.00", "20.00");
        assertThat(activityRepository.count()).isEqualTo(2);

        mockMvc.perform(delete("/api/projects/{id}", project.getId()))
                .andExpect(status().isNoContent());

        assertThat(activityRepository.count()).isZero();
        assertThat(projectRepository.findById(project.getId())).isEmpty();
    }

    // ---------- helpers ----------

    private Project persistProject(String name) {
        Project project = new Project();
        project.setName(name);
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

    private String activityJson(String name, String bac, String plannedProgress, String actualProgress,
            String actualCost) {
        return "{\"name\":" + quote(name)
                + ",\"bac\":" + raw(bac)
                + ",\"plannedProgressPercentage\":" + raw(plannedProgress)
                + ",\"actualProgressPercentage\":" + raw(actualProgress)
                + ",\"actualCost\":" + raw(actualCost) + "}";
    }

    private String raw(String value) {
        return value == null ? "null" : value;
    }

    private String quote(String value) {
        if (value == null) {
            return "null";
        }
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + escaped + "\"";
    }
}
