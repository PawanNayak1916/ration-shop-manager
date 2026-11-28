
package com.rationshop.ration_shop_manager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "shopkeeper", roles = "SHOPKEEPER")
class CompleteWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCompleteSupplierPurchasePaymentAndDueWorkflow()
            throws Exception {

        String supplierName = "E2E Test Supplier";

        // 1. Create supplier
        String supplierJson = """
                {
                    "name": "E2E Test Supplier",
                    "phone": "9876543210"
                }
                """;

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(supplierJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(supplierName));

        // 2. Create purchase worth Rs. 6000
        String purchaseJson = """
                {
                    "supplierName": "E2E Test Supplier",
                    "items": [
                        {
                            "itemName": "Rice",
                            "pricePerUnit": 20,
                            "quantity": 50
                        },
                        {
                            "itemName": "Milk",
                            "pricePerUnit": 50,
                            "quantity": 100
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(purchaseJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(6000.0));

        // 3. Make payment of Rs. 4000
        String paymentJson = """
                {
                    "supplierName": "E2E Test Supplier",
                    "amount": 4000
                }
                """;

        mockMvc.perform(post("/api/payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(4000.0));

        // 4. Verify remaining due through Due API
        mockMvc.perform(get("/api/due/{supplierName}", supplierName))
                .andExpect(status().isOk())
                .andExpect(content().string("2000.0"));
    }
}
