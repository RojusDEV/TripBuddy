package lt.tripbuddy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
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

    private static final long TALLINN_TRIP_OF_TENANT_1 = 3L;
    private static final long TALLINN_TRIP_OF_TENANT_2 = 4L;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Nustatymas: kliento 2 cento taisyklė keičia tik kliento 2 skolas")
    void remainderPolicyAffectsOnlyItsTenant() throws Exception {
        changePolicyToPayer("draugija.admin").andExpect(status().isOk());

        expectShares(TALLINN_TRIP_OF_TENANT_1, "klubas.narys", 33.34, 33.33, 33.33);
        expectShares(TALLINN_TRIP_OF_TENANT_2, "draugija.narys", 33.33, 33.34, 33.33);
    }

    @Test
    @DisplayName("Rolė: USER negali keisti kliento nustatymo")
    void userRoleCannotChangeSettings() throws Exception {
        changePolicyToPayer("draugija.narys").andExpect(status().isForbidden());
    }

    private ResultActions changePolicyToPayer(String username) throws Exception {
        return mockMvc.perform(put("/api/settings")
                .header("Authorization", TestLogin.bearer(mockMvc, username))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"remainderPolicy\": \"PAYER\"}"));
    }

    private void expectShares(long tripId, String username, double ugnius, double saulius, double karolis) throws Exception {
        mockMvc.perform(get("/api/trips/{id}/debts", tripId)
                        .header("Authorization", TestLogin.bearer(mockMvc, username)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].share").value(ugnius))
                .andExpect(jsonPath("$.members[1].share").value(saulius))
                .andExpect(jsonPath("$.members[2].share").value(karolis));
    }
}