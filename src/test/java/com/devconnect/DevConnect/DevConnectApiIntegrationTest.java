package com.devconnect.DevConnect;

import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class DevConnectApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private SkillRepository skillRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        developerRepository.deleteAll();
        skillRepository.deleteAll();
    }

    @Test
    void developerCrudSearchAndConflictFlow() throws Exception {
        // Empty list returns 204
        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isNoContent());

        // Create developer 1
        String createBody = """
                {
                  "name": "Alice Verma",
                  "email": "alice@devconnect.io",
                  "phoneNumber": "9999000011",
                  "bio": "Backend engineer working with Spring Boot",
                  "city": "Bengaluru",
                  "linkedInURL": "https://linkedin.com/in/alice-verma",
                  "githubInURL": "https://github.com/alice-verma",
                  "yearsOfExperience": 3.5,
                  "skills": [
                    {"name": "Java", "category": "Language"},
                    {"name": "Spring Boot", "category": "Framework"}
                  ]
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").isNumber())
                .andExpect(jsonPath("$.name").value("Alice Verma"))
                .andExpect(jsonPath("$.skills", hasSize(2)))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andReturn();

        Long aliceId = extractId(createResult.getResponse().getContentAsString(), "developerId");

        // Duplicate email -> 409 Conflict
        String duplicateEmailBody = """
                {
                  "name": "Alice Clone",
                  "email": "alice@devconnect.io",
                  "phoneNumber": "9999000022",
                  "bio": "Duplicate email check"
                }
                """;
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEmailBody))
                .andExpect(status().isConflict());

        // Get by ID -> 200 OK
        mockMvc.perform(get("/api/v1/developers/{id}", aliceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@devconnect.io"))
                .andExpect(jsonPath("$.city").value("Bengaluru"));

        // Unknown ID -> 404 Not Found
        mockMvc.perform(get("/api/v1/developers/{id}", 99999L))
                .andExpect(status().isNotFound());

        // List all -> 200 OK
        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Skill search (matching & case-insensitive) -> 200 OK
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].developerId").value(aliceId));

        // Skill search (nonmatching) -> 204 No Content
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Rust"))
                .andExpect(status().isNoContent());

        // PUT full update -> replaces all fields, clears omitted optional fields, preserves developerId
        String putBody = """
                {
                  "name": "Alice V.",
                  "email": "alice.v@devconnect.io",
                  "phoneNumber": "9999000011",
                  "bio": "Updated full bio",
                  "skills": [
                    {"name": "PostgreSQL", "category": "Database"}
                  ]
                }
                """;
        mockMvc.perform(put("/api/v1/developers/{id}", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId").value(aliceId))
                .andExpect(jsonPath("$.name").value("Alice V."))
                .andExpect(jsonPath("$.city").value(nullValue()))
                .andExpect(jsonPath("$.linkedInURL").value(nullValue()))
                .andExpect(jsonPath("$.skills", hasSize(1)))
                .andExpect(jsonPath("$.skills[0].name").value("PostgreSQL"));

        // PATCH partial update -> omitted fields stay unchanged; explicit null clears nullable field
        String patchBody = """
                {
                  "city": "Pune",
                  "yearsOfExperience": 4.0
                }
                """;
        mockMvc.perform(patch("/api/v1/developers/{id}", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice V."))
                .andExpect(jsonPath("$.bio").value("Updated full bio"))
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.yearsOfExperience").value(4.0))
                .andExpect(jsonPath("$.skills", hasSize(1)));

        // PATCH explicit null on nullable field clears it; omitted field remains unchanged
        mockMvc.perform(patch("/api/v1/developers/{id}", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\": null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value(nullValue()))
                .andExpect(jsonPath("$.yearsOfExperience").value(4.0));

        // PATCH explicit null on required non-nullable field -> 400 Bad Request
        mockMvc.perform(patch("/api/v1/developers/{id}", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void projectCrudSkillSearchByDeveloperAndConflictsFlow() throws Exception {
        // Create two developers
        MvcResult dev1Res = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Owner Dev",
                                  "email": "owner@devconnect.io",
                                  "phoneNumber": "8888000011",
                                  "bio": "Java Architect",
                                  "skills": [{"name": "Java", "category": "Language"}]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Long ownerId = extractId(dev1Res.getResponse().getContentAsString(), "developerId");

        MvcResult dev2Res = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Member Dev",
                                  "email": "member@devconnect.io",
                                  "phoneNumber": "8888000022",
                                  "bio": "React Developer",
                                  "skills": [
                                    {"name": "React", "category": "Frontend"},
                                    {"name": "Java", "category": "Language"}
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Long memberId = extractId(dev2Res.getResponse().getContentAsString(), "developerId");

        // Unknown owner -> 404 Not Found
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Ghost Project",
                                  "description": "Missing owner",
                                  "ownerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Duplicate member in same project -> 409 Conflict
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Duplicate Member Project",
                                  "description": "Should fail",
                                  "ownerId": %d,
                                  "members": [
                                    {"developerId": %d, "memberRole": "CONTRIBUTOR"},
                                    {"developerId": %d, "memberRole": "ADMIN"}
                                  ]
                                }
                                """.formatted(ownerId, memberId, memberId)))
                .andExpect(status().isConflict());

        // Create project with owner + member
        MvcResult projRes = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "DevConnect API",
                                  "description": "Spring Boot API platform",
                                  "status": "OPEN",
                                  "ownerId": %d,
                                  "members": [
                                    {"developerId": %d, "memberRole": "CONTRIBUTOR"}
                                  ]
                                }
                                """.formatted(ownerId, memberId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").isNumber())
                .andExpect(jsonPath("$.owner.developerId").value(ownerId))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andExpect(jsonPath("$.members[0].developerId").value(memberId))
                .andExpect(jsonPath("$.members[0].memberRole").value("CONTRIBUTOR"))
                .andReturn();

        Long projectId = extractId(projRes.getResponse().getContentAsString(), "projectId");

        // Retrieve by ID -> 200 OK
        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DevConnect API"));

        // Unknown project ID -> 404 Not Found
        mockMvc.perform(get("/api/v1/projects/{id}", 99999L))
                .andExpect(status().isNotFound());

        // List all -> 200 OK
        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Search by skill shared by BOTH owner and member -> returns DISTINCT 1 project
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));

        // Search by member-only skill -> returns 1 project
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "React"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Nonmatching skill -> 204 No Content
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Elixir"))
                .andExpect(status().isNoContent());

        // Projects by developer ID (both owner and enrolled member)
        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));

        // Unknown developer ID for projects-by-developer -> 404 Not Found
        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", 99999L))
                .andExpect(status().isNotFound());

        // PUT full update (replaces title, description, status, and re-adds same member with ADMIN role)
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "DevConnect API v2",
                                  "description": "Updated Spring Boot platform",
                                  "status": "IN_PROGRESS",
                                  "ownerId": %d,
                                  "members": [
                                    {"developerId": %d, "memberRole": "ADMIN"}
                                  ]
                                }
                                """.formatted(ownerId, memberId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DevConnect API v2"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andExpect(jsonPath("$.members[0].memberRole").value("ADMIN"));

        // PATCH partial update -> omitted title/description/members stay unchanged
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DevConnect API v2"))
                .andExpect(jsonPath("$.description").value("Updated Spring Boot platform"))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.members", hasSize(1)));

        // PATCH explicit null on members clears member list
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"members\": null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members", hasSize(0)))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // PATCH explicit null on required title -> 400 Bad Request
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": null}"))
                .andExpect(status().isBadRequest());
    }

    private Long extractId(String json, String fieldName) {
        String marker = "\"" + fieldName + "\":";
        int idx = json.indexOf(marker);
        if (idx < 0) {
            throw new IllegalStateException("Field " + fieldName + " not found in JSON: " + json);
        }
        int start = idx + marker.length();
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }
}
