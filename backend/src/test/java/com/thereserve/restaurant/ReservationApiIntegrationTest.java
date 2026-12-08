package com.thereserve.restaurant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thereserve.restaurant.model.DiningTable;
import com.thereserve.restaurant.repository.AppUserRepository;
import com.thereserve.restaurant.repository.DiningTableRepository;
import com.thereserve.restaurant.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:reservations;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.admin.email=admin@thereserve.test",
        "app.admin.password=admin-test-password"
})
@AutoConfigureMockMvc
class ReservationApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private DiningTableRepository tableRepository;

    @Autowired
    private AppUserRepository userRepository;

    @BeforeEach
    void clearMutableData() {
        reservationRepository.deleteAll();
        tableRepository.findAll().forEach(table -> {
            if (table.getName().matches("Table [1-5]")) {
                table.setOccupied(false);
                tableRepository.save(table);
            } else {
                tableRepository.delete(table);
            }
        });
        userRepository.findAll().stream()
                .filter(user -> !user.getRole().equals("admin"))
                .forEach(userRepository::delete);
    }

    @Test
    void reservationCanBeCreatedReadUpdatedAndCancelled() throws Exception {
        String createRequest = """
                {
                  "name": "Ada Lovelace",
                  "contact": "ada@example.com",
                  "partySize": 2,
                  "date": "2031-04-15",
                  "time": "12:00",
                  "restaurantId": "the-reserve",
                  "preorder": [{"name": "Soup", "quantity": 2}],
                  "specialRequests": "Window seat"
                }
                """;

        String response = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("pending")))
                .andExpect(jsonPath("$.time", is("12:00")))
                .andExpect(jsonPath("$.preorder[0].name", is("Soup")))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String id = objectMapper.readTree(response).get("id").asText();

        mockMvc.perform(get("/api/reservations/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Ada Lovelace")))
                .andExpect(jsonPath("$.tableName", is("Table 1")));

        mockMvc.perform(put("/api/admin/reservations/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password": "admin-test-password", "status": "approved"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("approved")));

        mockMvc.perform(put("/api/reservations/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "contact": "ada@example.com",
                                  "partySize": 2,
                                  "date": "2031-04-15",
                                  "time": "12:30",
                                  "specialRequests": ""
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.time", is("12:30")));

        mockMvc.perform(put("/api/reservations/{id}/cancel", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("cancelled")));
    }

    @Test
    void invalidReservationIsRejectedWithReadableFeedback() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada",
                                  "contact": "ada@example.com",
                                  "partySize": 0,
                                  "date": "2031-04-15",
                                  "time": "12:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void registrationStoresOnlyHashedPasswordsAndLoginWorks() throws Exception {
        String registration = """
                {
                  "name": "Grace Hopper",
                  "email": "grace@example.com",
                  "phone": "+1 555 0100",
                  "password": "secure-pass"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email", is("grace@example.com")))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "GRACE@example.com", "password": "secure-pass"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("user")));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isConflict());
    }

    @Test
    void administratorPasswordIsRequiredForManagementActions() throws Exception {
        String invalidPassword = """
                {"password": "incorrect", "name": "Table 6", "capacity": 4}
                """;
        mockMvc.perform(post("/api/admin/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPassword))
                .andExpect(status().isUnauthorized());

        String validPassword = """
                {"password": "admin-test-password", "name": "Table 6", "capacity": 4}
                """;
        mockMvc.perform(post("/api/admin/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPassword))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Table 6")));
    }

    @Test
    void appDataIncludesPersistedTablesAndReservations() throws Exception {
        mockMvc.perform(get("/api/data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurant.openTime", is("11:00")))
                .andExpect(jsonPath("$.tables.length()", is(5)))
                .andExpect(jsonPath("$.reservations").isArray())
                .andExpect(jsonPath("$.users").doesNotExist());

        mockMvc.perform(get("/api/admin/data"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/data").header("X-Admin-Password", "admin-test-password"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users").isArray());
    }
}
