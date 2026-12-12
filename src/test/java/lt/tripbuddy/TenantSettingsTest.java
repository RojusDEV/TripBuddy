package lt.tripbuddy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@Transactional
class TenantSettingsTest {

    private static final String TENANT_HEADER = "X-Tenant-Id";
    private static final long TALLINN_TRIP_OF_TENANT_1 = 3L;
    private static final long TALLINN_TRIP_OF_TENANT_2 = 4L;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Nustatymas: kliento 2 cento taisyklė keičia tik kliento 2 skolas")
    void remainderPolicyAffectsOnlyItsTenant() throws Exception {
        mockMvc.perform(put("/api/settings")
                        .header(TENANT_HEADER, "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"remainderPolicy\": \"PAYER\"}"))
                .andExpect(status().isOk());

        expectShares(TALLINN_TRIP_OF_TENANT_1, "1", 33.34, 33.33, 33.33);
        expectShares(TALLINN_TRIP_OF_TENANT_2, "2", 33.33, 33.34, 33.33);
    }

    private void expectShares(long tripId, String tenantId, double ugnius, double saulius, double karolis) throws Exception {
        mockMvc.perform(get("/api/trips/{id}/debts", tripId).header(TENANT_HEADER, tenantId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].share").value(ugnius))
                .andExpect(jsonPath("$.members[1].share").value(saulius))
                .andExpect(jsonPath("$.members[2].share").value(karolis));
    }
}
