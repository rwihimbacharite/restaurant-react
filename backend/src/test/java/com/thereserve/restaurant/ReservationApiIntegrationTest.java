package com.thereserve.restaurant;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
    private com.thereserve.restaurant.repository.ReservationRepository reservationRepository;

    @Autowired
    private com.thereserve.restaurant.repository.DiningTableRepository tableRepository;

    @Autowired
    private com.thereserve.restaurant.repository.AppUserRepository userRepository;

    @Autowired
    private com.thereserve.restaurant.repository.ReservationHoldRepository holdRepository;

    @Autowired
    private com.thereserve.restaurant.repository.RestaurantReviewRepository reviewRepository;

    @BeforeEach
    void clearMutableData() {
        holdRepository.deleteAll();
        reviewRepository.deleteAll();
        reservationRepository.deleteAll();
        tableRepository.findAll().forEach(table -> {
            if (table.getName().matches("Table [1-5]|.* - Table [1-5]")) {
                table.setOccupied(false);
                table.setOperationalStatus("available");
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
    void guestReservationCanBeCreatedReadUpdatedAndCancelledByAdministrator() throws Exception {
        MockHttpSession adminSession = login("admin@thereserve.test", "admin-test-password");
        LocalDate bookingDate = LocalDate.now(ZoneId.of("Africa/Kigali")).plusDays(7);
        String createRequest = """
                {
                  "name": "Ada Lovelace",
                  "contact": "ada@example.com",
                  "partySize": 2,
                  "date": "%s",
                  "time": "12:00",
                  "restaurantId": "the-reserve",
                  "preorder": [{"name": "Soup", "quantity": 2}],
                  "specialRequests": "Window seat"
                }
                """.formatted(bookingDate);

        String response = mockMvc.perform(post("/api/reservations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("pending")))
                .andExpect(jsonPath("$.time", is("12:00")))
                .andExpect(jsonPath("$.preorder[0].name", is("Soup")))
                .andReturn()
                .getResponse()
                .getContentAsString();
        var reservation = objectMapper.readTree(response);
        String id = reservation.get("id").asText();
        String confirmationCode = reservation.get("confirmationCode").asText();

        mockMvc.perform(get("/api/reservations/{id}", id))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/reservations/{id}", id)
                        .header("X-Confirmation-Code", confirmationCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Ada Lovelace")))
                .andExpect(jsonPath("$.tableName", is("Table 1")));

        mockMvc.perform(put("/api/admin/reservations/{id}/status", id)
                        .session(adminSession)
                        .with(csrf(adminSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"approved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("approved")));

        mockMvc.perform(put("/api/reservations/{id}", id)
                        .session(adminSession)
                        .with(csrf(adminSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "contact": "ada@example.com",
                                  "partySize": 2,
                                  "date": "%s",
                                  "time": "12:30",
                                  "specialRequests": ""
                                }
                                """.formatted(bookingDate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.time", is("12:30")));

        mockMvc.perform(put("/api/reservations/{id}/cancel", id)
                        .session(adminSession)
                        .with(csrf(adminSession)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("cancelled")));
    }

    @Test
    void invalidReservationIsRejectedWithReadableFeedback() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .with(csrf())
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

        String tooFarAhead = """
                {
                  "name":"Ada",
                  "contact":"ada@example.com",
                  "partySize":2,
                  "date":"%s",
                  "time":"12:00"
                }
                """.formatted(LocalDate.now(ZoneId.of("Africa/Kigali")).plusDays(61));
        mockMvc.perform(post("/api/reservations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooFarAhead))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("up to 60 days")));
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
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email", is("grace@example.com")))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "GRACE@example.com", "password": "secure-pass"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("user")));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "grace@example.com", "password": "wrong"}
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isConflict());
    }

    @Test
    void administratorRoleIsRequiredForManagementActions() throws Exception {
        mockMvc.perform(post("/api/admin/tables")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Table 6\",\"capacity\":4}"))
                .andExpect(status().isUnauthorized());

        MockHttpSession adminSession = login("admin@thereserve.test", "admin-test-password");
        mockMvc.perform(post("/api/admin/tables")
                        .session(adminSession)
                        .with(csrf(adminSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Table 6\",\"capacity\":4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Table 6")));

        MockHttpSession customerSession = registerAndLogin();
        mockMvc.perform(get("/api/admin/data").session(customerSession))
                .andExpect(status().isForbidden());
    }

    @Test
    void availabilityDataIsPublicButPersonalAdministrationDataRequiresLogin() throws Exception {
        mockMvc.perform(get("/api/data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurant.openTime", is("11:00")))
                .andExpect(jsonPath("$.tables.length()", is(30)))
                .andExpect(jsonPath("$.reservations").isArray())
                .andExpect(jsonPath("$.users").doesNotExist());

        mockMvc.perform(get("/api/admin/data"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/data")
                        .session(login("admin@thereserve.test", "admin-test-password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users").isArray());
    }

    @Test
    void reservationHoldIsConsumedAndAvailabilityIsServerChecked() throws Exception {
        LocalDate date = LocalDate.now(ZoneId.of("Africa/Kigali")).plusDays(7);
        String holdJson = mockMvc.perform(post("/api/reservations/hold")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"restaurantId":"the-reserve","date":"%s","time":"12:00","partySize":2,"seatingPreference":"indoor"}
                                """.formatted(date)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tableName").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(holdJson).get("token").asText();
        mockMvc.perform(get("/api/data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations[0].status", is("held")))
                .andExpect(jsonPath("$.reservations[0].durationMinutes", is(90)));

        mockMvc.perform(post("/api/reservations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Hold Guest","contact":"hold@example.com","partySize":2,"date":"%s",
                                 "time":"12:00","restaurantId":"the-reserve","holdToken":"%s","seatingPreference":"indoor"}
                                """.formatted(date, token)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.seatingPreference", is("indoor")))
                .andExpect(jsonPath("$.durationMinutes", is(90)));

        mockMvc.perform(post("/api/reservations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Expired Hold","contact":"other@example.com","partySize":2,"date":"%s",
                                 "time":"12:00","restaurantId":"the-reserve","holdToken":"%s"}
                                """.formatted(date, token)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/availability")
                        .param("restaurantId", "the-reserve")
                        .param("date", date.toString())
                        .param("partySize", "2")
                        .param("time", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available", is(true)))
                .andExpect(jsonPath("$.alternativeTimes").isArray());
    }

    @Test
    void availabilitySlotsAndReviewsAreOperational() throws Exception {
        LocalDate date = LocalDate.now(ZoneId.of("Africa/Kigali")).plusDays(7);
        mockMvc.perform(get("/api/availability/slots")
                        .param("restaurantId", "the-reserve")
                        .param("date", date.toString())
                        .param("partySize", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.time == '19:00')].available", contains(true)));
        mockMvc.perform(get("/api/availability/slots")
                        .param("restaurantId", "the-reserve")
                        .param("date", date.toString())
                        .param("partySize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.time == '19:00')].available", contains(false)));

        for (int i = 0; i < 4; i++) {
            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name":"Booked Guest %d","contact":"booked-%d@example.com","partySize":3,
                                     "date":"%s","time":"19:00","restaurantId":"the-reserve"}
                                    """.formatted(i, i, date)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/availability/slots")
                        .param("restaurantId", "the-reserve")
                        .param("date", date.toString())
                        .param("partySize", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.time == '19:00')].available", contains(false)));

        MockHttpSession customerSession = registerAndLogin();
        mockMvc.perform(post("/api/account/reviews")
                        .session(customerSession)
                        .with(csrf(customerSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"restaurantId":"the-reserve","rating":5,"comment":"Great service"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName", is("Customer")));
        mockMvc.perform(get("/api/restaurants/the-reserve/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rating", is(5)));
    }

    @Test
    void staffRolesClosuresAndSandboxEventsAreOperationalAndScoped() throws Exception {
        MockHttpSession adminSession = login("admin@thereserve.test", "admin-test-password");
        mockMvc.perform(post("/api/admin/staff")
                        .session(adminSession)
                        .with(csrf(adminSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Front Desk","email":"host@example.com","phone":"+250700000000",
                                 "password":"secure-pass","role":"host"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role", is("host")));

        MockHttpSession hostSession = login("host@example.com", "secure-pass");
        LocalDate date = LocalDate.now(ZoneId.of("Africa/Kigali")).plusDays(9);
        String phoneBookingJson = mockMvc.perform(post("/api/staff/reservations")
                        .session(hostSession)
                        .with(csrf(hostSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Phone Guest","contact":"phone@example.com","partySize":2,"date":"%s",
                                 "time":"12:00","restaurantId":"the-reserve"}
                                """.formatted(date)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingSource", is("phone")))
                .andReturn().getResponse().getContentAsString();
        String phoneReservationId = objectMapper.readTree(phoneBookingJson).get("id").asText();
        mockMvc.perform(get("/api/admin/data").session(hostSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/staff/data").session(hostSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations[0].bookingSource", is("phone")))
                .andExpect(jsonPath("$.reservations[0].confirmationCode").doesNotExist());
        mockMvc.perform(get("/api/staff/reports/reservations")
                        .param("start", date.toString())
                        .param("end", date.toString())
                        .session(hostSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/staff/tables/1/status")
                        .session(hostSession)
                        .with(csrf(hostSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"cleaning\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/staff")
                        .session(adminSession)
                        .with(csrf(adminSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Floor Manager","email":"manager@example.com","phone":"+250700000001",
                                 "password":"secure-pass","role":"manager","restaurantId":"ember-oak"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role", is("manager")))
                .andExpect(jsonPath("$.restaurantId", is("ember-oak")));
        MockHttpSession managerSession = login("manager@example.com", "secure-pass");
        mockMvc.perform(get("/api/staff/data").session(managerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurantId", is("ember-oak")))
                .andExpect(jsonPath("$.tables.length()", is(5)))
                .andExpect(jsonPath("$.reservations.length()", is(0)));
        mockMvc.perform(get("/api/staff/reports/reservations")
                        .param("start", date.toString())
                        .param("end", date.toString())
                        .session(managerSession))
                .andExpect(status().isOk())
                        .andExpect(jsonPath("$.totalReservations", is(0)));
        mockMvc.perform(post("/api/staff/reservations")
                                .session(managerSession)
                                .with(csrf(managerSession))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"name":"Wrong Branch","contact":"wrong@example.com","partySize":2,"date":"%s",
                                         "time":"12:00","restaurantId":"the-reserve"}
                                        """.formatted(date)))
                        .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/staff/reservations")
                                .session(managerSession)
                                .with(csrf(managerSession))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"name":"Walk-in Guest","contact":"walkin@example.com","partySize":2,"date":"%s",
                                         "time":"12:00","restaurantId":"ember-oak"}
                                        """.formatted(date)))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.restaurantId", is("ember-oak")))
                        .andExpect(jsonPath("$.bookingSource", is("walk_in")));
        mockMvc.perform(get("/api/staff/reports/reservations")
                                .param("start", date.toString())
                                .param("end", date.toString())
                                .session(managerSession))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.totalReservations", is(1)));
        long managerTableId = tableRepository.findByRestaurantIdOrderByIdAsc("ember-oak").get(0).getId();
        long otherRestaurantTableId = tableRepository.findByRestaurantIdOrderByIdAsc("the-reserve").get(0).getId();
        mockMvc.perform(put("/api/staff/tables/{id}/status", managerTableId)
                        .session(managerSession)
                        .with(csrf(managerSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"cleaning\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operationalStatus", is("cleaning")));
        mockMvc.perform(put("/api/staff/tables/{id}/status", otherRestaurantTableId)
                        .session(managerSession)
                        .with(csrf(managerSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"cleaning\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/staff/reservations/{id}/status", phoneReservationId)
                        .session(managerSession)
                        .with(csrf(managerSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"approved\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/admin/closures")
                        .session(adminSession)
                        .with(csrf(adminSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"restaurantId":"the-reserve","startsAt":"%sT11:00:00",
                                 "endsAt":"%sT15:00:00","reason":"Private event"}
                                """.formatted(date, date)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/reservations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Closed Guest","contact":"closed@example.com","partySize":2,"date":"%s",
                                 "time":"12:00","restaurantId":"the-reserve"}
                                """.formatted(date)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("closed")));

        mockMvc.perform(post("/api/admin/sandbox/payment")
                        .session(adminSession)
                        .with(csrf(adminSession))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"recipient":"reservation-123","paymentMethod":"mobile_money","amount":25.00,
                                 "externalReference":"deposit-123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.simulated", is(true)))
                .andExpect(jsonPath("$.provider").value(org.hamcrest.Matchers.containsString("Local demo")));
        mockMvc.perform(get("/api/admin/sandbox/events").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].channel", is("payment")));
    }

    private MockHttpSession registerAndLogin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Customer","email":"customer@example.com","phone":"","password":"secure-pass"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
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
