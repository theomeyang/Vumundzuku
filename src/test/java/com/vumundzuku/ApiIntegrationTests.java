package com.vumundzuku;

import com.vumundzuku.Enum.RoleType;
import com.vumundzuku.entity.User;
import com.vumundzuku.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests against the real Spring context and the configured MySQL database.
 * Every test runs inside a transaction that is rolled back, so no data is left behind.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTests {

    private static final String PASSWORD = "Password123";
    private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern APPLICATION_ID = Pattern.compile("\"applicationId\"\\s*:\\s*(\\d+)");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // ---------- helpers ----------

    private String uniqueEmail() {
        return "user" + System.nanoTime() + "@test.com";
    }

    /** Valid SA ID pattern: YYMMDD SSSS [01]8 C -> 13 digits. */
    private String uniqueIdNumber() {
        return "900101" + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)) + "087";
    }

    private String registerBody(String email, String idNumber) {
        return """
                {"firstName":"Test","lastName":"User","email":"%s","phone":"+27821234567",
                 "password":"%s","idNumber":"%s","dateOfBirth":"2000-01-01","gender":"Male"}
                """.formatted(email, PASSWORD, idNumber);
    }

    private MvcResult registerRaw(String email, String idNumber) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, idNumber)))
                .andReturn();
    }

    /** Registers a user and returns a bearer token. */
    private String register(String email, String idNumber) throws Exception {
        MvcResult result = registerRaw(email, idNumber);
        assertTrue(result.getResponse().getStatus() == 201,
                "register failed: " + result.getResponse().getContentAsString());
        return extract(TOKEN, result);
    }

    private String login(String email, String password) throws Exception {
        String body = "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return extract(TOKEN, result);
    }

    private MvcResult submitApplication(String token, String idNumber) throws Exception {
        String json = """
                {"idNumber":"%s","programme":["BSc Computer Science"],
                 "universityNames":["University of Pretoria"],
                 "guardianFullname":"Parent Name","guardianContactNumber":"+27821234568",
                 "guardianEmail":"parent@test.com","address":"1 Test Street"}
                """.formatted(idNumber);

        MockMultipartFile requestPart = new MockMultipartFile(
                "request", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes(StandardCharsets.UTF_8));

        return mockMvc.perform(multipart("/api/v1/applications")
                        .file(requestPart)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn();
    }

    /** Creates an ADMIN user (role promoted directly in the DB) and returns its token. */
    private String adminToken() throws Exception {
        String email = uniqueEmail();
        register(email, uniqueIdNumber());
        User admin = userRepository.findByEmail(email).orElseThrow();
        admin.setRole(RoleType.ADMIN);
        userRepository.saveAndFlush(admin);
        return login(email, PASSWORD);
    }

    private String extract(Pattern pattern, MvcResult result) throws Exception {
        Matcher matcher = pattern.matcher(result.getResponse().getContentAsString());
        assertTrue(matcher.find(), "pattern not found in response: " + result.getResponse().getContentAsString());
        return matcher.group(1);
    }

    // ---------- authentication ----------

    @Test
    void registerThenLoginIssuesToken() throws Exception {
        String email = uniqueEmail();
        String idNumber = uniqueIdNumber();

        register(email, idNumber);
        String token = login(email, PASSWORD);

        assertTrue(token.length() > 20, "login should return a JWT");
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        String email = uniqueEmail();
        register(email, uniqueIdNumber());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, uniqueIdNumber())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        String email = uniqueEmail();
        register(email, uniqueIdNumber());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"WrongPassword1\"}".formatted(email)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRequiresToken() throws Exception {
        mockMvc.perform(get("/api/v1/applications"))
                .andExpect(status().is4xxClientError());
    }

    // ---------- applications ----------

    @Test
    void userCanSubmitAndListOwnApplication() throws Exception {
        String token = register(uniqueEmail(), uniqueIdNumber());

        submitApplication(token, uniqueIdNumber());

        MvcResult list = mockMvc.perform(get("/api/v1/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        String body = list.getResponse().getContentAsString();
        assertTrue(body.contains("IN_PROGRESS"), "new application should be IN_PROGRESS: " + body);
    }

    @Test
    void userCannotViewAnotherUsersApplication() throws Exception {
        String ownerToken = register(uniqueEmail(), uniqueIdNumber());
        MvcResult submitted = submitApplication(ownerToken, uniqueIdNumber());
        String applicationId = extract(APPLICATION_ID, submitted);

        String otherToken = register(uniqueEmail(), uniqueIdNumber());

        mockMvc.perform(get("/api/v1/applications/" + applicationId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    // ---------- admin ----------

    @Test
    void regularUserCannotUseAdminEndpoints() throws Exception {
        String token = register(uniqueEmail(), uniqueIdNumber());

        mockMvc.perform(get("/api/v1/admin/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanUpdateApplicationStatus() throws Exception {
        String adminToken = adminToken();

        String userToken = register(uniqueEmail(), uniqueIdNumber());
        String applicationId = extract(APPLICATION_ID, submitApplication(userToken, uniqueIdNumber()));

        mockMvc.perform(put("/api/v1/admin/applications/" + applicationId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + adminToken)
                        .content("{\"status\":\"DONE\",\"remarks\":\"Approved\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void adminRejectsUnknownStatus() throws Exception {
        String adminToken = adminToken();

        String userToken = register(uniqueEmail(), uniqueIdNumber());
        String applicationId = extract(APPLICATION_ID, submitApplication(userToken, uniqueIdNumber()));

        mockMvc.perform(put("/api/v1/admin/applications/" + applicationId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + adminToken)
                        .content("{\"status\":\"BOGUS\"}"))
                .andExpect(status().isBadRequest());
    }

    // ---------- documentation ----------

    @Test
    void openApiDocsAndSwaggerUiAreAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
