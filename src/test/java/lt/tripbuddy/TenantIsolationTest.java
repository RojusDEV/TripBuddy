package lt.tripbuddy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class TenantIsolationTest {

    private static final long RIGA_TRIP_OF_TENANT_1 = 1L;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Izoliacija: klientas 2 negali perskaityti ar pakeisti kliento 1 kelionės")
    void otherTenantCannotReadOrModifyTrip() throws Exception {
        String klubas = TestLogin.bearer(mockMvc, "klubas.narys");
        String draugija = TestLogin.bearer(mockMvc, "draugija.admin");

        mockMvc.perform(get("/api/trips/{id}", RIGA_TRIP_OF_TENANT_1).header("Authorization", draugija))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/trips/{id}/expenses", RIGA_TRIP_OF_TENANT_1)
                        .header("Authorization", draugija)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"payerId\": 1, \"amount\": 50.00, \"description\": \"Svetima išlaida\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/trips/{id}/debts", RIGA_TRIP_OF_TENANT_1).header("Authorization", klubas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].paid").value(300.00))
                .andExpect(jsonPath("$.members[1].paid").value(0.00));
    }
}
