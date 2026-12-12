package com.thereserve.restaurant;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:admin-sessions;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.admin.email=admin@thereserve.test",
        "app.admin.password=admin-test-password"
})
@AutoConfigureMockMvc
class AdminSessionIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private com.thereserve.restaurant.repository.DiningTableRepository tableRepository;

    @BeforeEach
    void resetTables() {
        tableRepository.findAll().stream()
                .filter(table -> table.getName().equals("Session Test Table"))
                .forEach(tableRepository::delete);
    }

    @Test
    void adminCanManageTablesAndLogoutRevokesTheSession() throws Exception {
        MockHttpSession session = login("admin@thereserve.test", "admin-test-password");

        mockMvc.perform(post("/api/admin/tables")
                        .session(session)
                        .with(csrf(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Session Test Table\",\"capacity\":4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Session Test Table")));

        mockMvc.perform(get("/api/admin/data").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tables.length()", is(31)));

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .with(csrf(session)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/admin/data").session(session))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@thereserve.test","password":"incorrect"}
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/data"))
                .andExpect(status().isUnauthorized());
    }

    private MockHttpSession login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private RequestPostProcessor csrf() {
        return csrf(null);
    }

    private RequestPostProcessor csrf(MockHttpSession session) {
        try {
            MockHttpServletRequestBuilder tokenRequest = get("/api/auth/csrf");
            if (session != null) {
                tokenRequest.session(session);
            }
            MvcResult tokenResponse = mockMvc.perform(tokenRequest).andReturn();
            Cookie cookie = tokenResponse.getResponse().getCookie("XSRF-TOKEN");
            String token = objectMapper.readTree(tokenResponse.getResponse().getContentAsString()).get("token").asText();
            return request -> {
                request.setCookies(cookie);
                request.addHeader("X-XSRF-TOKEN", token);
                return request;
            };
        } catch (Exception exception) {
            throw new IllegalStateException("Could not request a CSRF token for the integration test", exception);
        }
    }
}
