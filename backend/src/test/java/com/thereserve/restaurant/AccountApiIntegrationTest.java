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

import java.time.LocalDate;
import java.time.ZoneId;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:account;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.admin.email=admin@thereserve.test",
        "app.admin.password=admin-test-password"
})
@AutoConfigureMockMvc
class AccountApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private com.thereserve.restaurant.repository.AppUserRepository userRepository;

    @Autowired
    private com.thereserve.restaurant.repository.ReservationRepository reservationRepository;

    @BeforeEach
    void clearMutableData() {
        reservationRepository.deleteAll();
        userRepository.findAll().stream()
                .filter(user -> !user.getRole().equals("admin"))
                .forEach(userRepository::delete);
    }

    @Test
    void customerCanMaintainProfileFavoritesHistoryPasswordAndDeletePersonalData() throws Exception {
        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Test Customer",
                                  "email":"mvp-customer@example.test",
                                  "phone":"+250780000001",
                                  "password":"secure-pass"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        MockHttpSession session = (MockHttpSession) registration.getRequest().getSession(false);

        mockMvc.perform(put("/api/account/profile")
                        .session(session)
                        .with(csrf(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Updated Customer",
                                  "phone":"+250780000002",
                                  "dietaryPreferences":"Vegetarian",
                                  "allergies":"Peanuts"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.name", is("Updated Customer")))
                .andExpect(jsonPath("$.dietaryPreferences", is("Vegetarian")))
                .andExpect(jsonPath("$.allergies", is("Peanuts")));

        mockMvc.perform(put("/api/account/favorites")
                        .session(session)
                        .with(csrf(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"restaurantIds\":[\"the-reserve\",\"sakura-table\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favoriteRestaurantIds.length()", is(2)));

        String reservationRequest = """
                {
                  "name":"Updated Customer",
                  "contact":"mvp-customer@example.test",
                  "partySize":2,
                  "date":"%s",
                  "time":"12:00",
                  "restaurantId":"the-reserve",
                  "preorder":[],
                  "specialRequests":"No peanuts"
                }
                """.formatted(LocalDate.now(ZoneId.of("Africa/Kigali")).plusDays(7));
        mockMvc.perform(post("/api/reservations")
                        .session(session)
                        .with(csrf(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationRequest))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/account/reservations").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(1)))
                .andExpect(jsonPath("$[0].specialRequests", is("No peanuts")));

        mockMvc.perform(put("/api/account/password")
                        .session(session)
                        .with(csrf(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"secure-pass","newPassword":"new-secure-pass"}
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"mvp-customer@example.test","password":"secure-pass"}
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"mvp-customer@example.test","password":"new-secure-pass"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/account")
                        .session(session)
                        .with(csrf(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"new-secure-pass\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/account/profile").session(session))
                .andExpect(status().isUnauthorized());

        org.assertj.core.api.Assertions.assertThat(userRepository.findByEmailIgnoreCase("mvp-customer@example.test")).isEmpty();
        org.assertj.core.api.Assertions.assertThat(reservationRepository.findAll())
                .allSatisfy(reservation -> {
                    org.assertj.core.api.Assertions.assertThat(reservation.getUser()).isNull();
                    org.assertj.core.api.Assertions.assertThat(reservation.getName()).isEqualTo("Deleted account");
                    org.assertj.core.api.Assertions.assertThat(reservation.getContact()).isEmpty();
                });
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
