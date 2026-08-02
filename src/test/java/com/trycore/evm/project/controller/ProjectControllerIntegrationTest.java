package com.trycore.evm.project.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.trycore.evm.project.entity.Project;
import com.trycore.evm.project.repository.ProjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectControllerIntegrationTest {

    private static final LocalDate CUT_OFF = LocalDate.of(2026, 6, 30);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjectRepository projectRepository;

    @BeforeEach
    void resetDatabase() {
        projectRepository.deleteAll();
    }

    @Test
    void createReturns201WithLocationHeaderAndBody() throws Exception {
        String body = json("  New Project  ", "  a description  ", CUT_OFF.toString());

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern("/api/projects/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("New Project"))
                .andExpect(jsonPath("$.description").value("a description"))
                .andExpect(jsonPath("$.cutOffDate").value(CUT_OFF.toString()))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        assertThat(projectRepository.count()).isEqualTo(1);
    }

    @Test
    void getAllReturns200WithProjects() throws Exception {
        persist("Alpha", "alpha desc", CUT_OFF);
        persist("Beta", null, CUT_OFF);

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Alpha"))
                .andExpect(jsonPath("$[1].name").value("Beta"));
    }

    @Test
    void getAllReturns200WithEmptyListWhenNoProjects() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void getByIdReturns200WhenProjectExists() throws Exception {
        Project saved = persist("Gamma", "gamma desc", CUT_OFF);

        mockMvc.perform(get("/api/projects/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.name").value("Gamma"))
                .andExpect(jsonPath("$.description").value("gamma desc"))
                .andExpect(jsonPath("$.cutOffDate").value(CUT_OFF.toString()));
    }

    @Test
    void getByIdReturns404WhenProjectDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/projects/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("PROJECT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Project with id 9999 was not found"))
                .andExpect(jsonPath("$.path").value("/api/projects/9999"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());
    }

    @Test
    void updateReturns200AndModifiesProject() throws Exception {
        Project saved = persist("Old", "old desc", LocalDate.of(2025, 1, 1));
        String body = json("  Updated  ", "  updated desc  ", CUT_OFF.toString());

        mockMvc.perform(put("/api/projects/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.name").value("Updated"))
                .andExpect(jsonPath("$.description").value("updated desc"))
                .andExpect(jsonPath("$.cutOffDate").value(CUT_OFF.toString()));
    }

    @Test
    void updatePreservesIdAndCreatedAtAndChangesUpdatedAt() throws Exception {
        Long id = persist("Original", "original desc", LocalDate.of(2025, 1, 1)).getId();
        Project beforeUpdate = projectRepository.findById(id).orElseThrow();
        Instant createdAtBefore = beforeUpdate.getCreatedAt();
        Instant updatedAtBefore = beforeUpdate.getUpdatedAt();
        String body = json("Changed", "changed desc", CUT_OFF.toString());

        MvcResult result = mockMvc.perform(put("/api/projects/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.intValue()))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Instant createdAtReturned = Instant.parse(JsonPath.read(responseBody, "$.createdAt"));
        Instant updatedAtReturned = Instant.parse(JsonPath.read(responseBody, "$.updatedAt"));
        assertThat(createdAtReturned).isEqualTo(createdAtBefore);
        assertThat(updatedAtReturned).isAfter(updatedAtBefore);

        Project afterUpdate = projectRepository.findById(id).orElseThrow();
        assertThat(afterUpdate.getId()).isEqualTo(id);
        assertThat(afterUpdate.getCreatedAt()).isEqualTo(createdAtBefore);
        assertThat(afterUpdate.getUpdatedAt()).isAfter(updatedAtBefore);
        assertThat(afterUpdate.getName()).isEqualTo("Changed");
    }

    @Test
    void updateReturns404WhenProjectDoesNotExist() throws Exception {
        String body = json("Any", "any desc", CUT_OFF.toString());

        mockMvc.perform(put("/api/projects/{id}", 9999)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("PROJECT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Project with id 9999 was not found"));
    }

    @Test
    void deleteReturns204AndRemovesProject() throws Exception {
        Project saved = persist("ToDelete", "delete desc", CUT_OFF);

        mockMvc.perform(delete("/api/projects/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        assertThat(projectRepository.findById(saved.getId())).isEmpty();
        assertThat(projectRepository.count()).isZero();
    }

    @Test
    void deleteReturns404WhenProjectDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/projects/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("PROJECT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Project with id 9999 was not found"));
    }

    @Test
    void createReturns400WhenNameIsBlank() throws Exception {
        String body = json("", "some desc", CUT_OFF.toString());

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name").value("Project name is required"));
    }

    @Test
    void createReturns400WhenNameIsWhitespaceOnly() throws Exception {
        String body = json("     ", "some desc", CUT_OFF.toString());

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").value("Project name is required"));
    }

    @Test
    void createReturns400WhenCutOffDateIsMissing() throws Exception {
        String body = "{\"name\":\"Valid name\",\"description\":\"desc\"}";

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.cutOffDate").value("Cut-off date is required"));
    }

    @Test
    void createReturns400WhenNameExceedsMaxLength() throws Exception {
        String body = json("a".repeat(121), "desc", CUT_OFF.toString());

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").value("Project name must not exceed 120 characters"));
    }

    @Test
    void createReturns400WhenDescriptionExceedsMaxLength() throws Exception {
        String body = json("Valid name", "d".repeat(1001), CUT_OFF.toString());

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.description")
                        .value("Project description must not exceed 1000 characters"));
    }

    @Test
    void createReturns400ExposingErrorContract() throws Exception {
        String body = json("", "desc", CUT_OFF.toString());

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/projects"))
                .andExpect(jsonPath("$.validationErrors").isMap());
    }

    @Test
    void updateReturns400WhenDataIsInvalid() throws Exception {
        Project saved = persist("Original", "original desc", CUT_OFF);
        String body = json("", "desc", CUT_OFF.toString());

        mockMvc.perform(put("/api/projects/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").value("Project name is required"));
    }

    @Test
    void responseExposesOnlyDtoFieldsNotJpaEntity() throws Exception {
        Project saved = persist("Contract", "contract desc", CUT_OFF);

        mockMvc.perform(get("/api/projects/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.description").exists())
                .andExpect(jsonPath("$.cutOffDate").exists())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists())
                .andExpect(jsonPath("$.length()").value(6));
    }

    private Project persist(String name, String description, LocalDate cutOffDate) {
        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setCutOffDate(cutOffDate);
        return projectRepository.save(project);
    }

    private String json(String name, String description, String cutOffDate) {
        return "{\"name\":" + quote(name)
                + ",\"description\":" + quote(description)
                + ",\"cutOffDate\":" + quote(cutOffDate) + "}";
    }

    private String quote(String value) {
        if (value == null) {
            return "null";
        }
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + escaped + "\"";
    }
}
