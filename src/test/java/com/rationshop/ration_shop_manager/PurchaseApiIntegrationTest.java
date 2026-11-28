
package com.rationshop.ration_shop_manager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "shopkeeper", roles = "SHOPKEEPER")
class PurchaseApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateAndRetrievePurchaseThroughAPI() throws Exception {

        String purchaseJson = """
                {
                    "supplierName": "API Test Supplier",
                    "items": [
                        {
                            "itemName": "Rice",
                            "pricePerUnit": 20,
                            "quantity": 5
                        },
                        {
                            "itemName": "Milk",
                            "pricePerUnit": 50,
                            "quantity": 50
                        }
                    ]
                }
                """;

        // POST: Create purchase
        mockMvc.perform(post("/api/purchase")
                        .contentType(APPLICATION_JSON)
                        .content(purchaseJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.supplierName")
                        .value("API Test Supplier"))
                .andExpect(jsonPath("$.totalAmount")
                        .value(2600.0))
                .andExpect(jsonPath("$.items.length()")
                        .value(2))
                .andExpect(jsonPath("$.items[0].totalPrice")
                        .value(100.0))
                .andExpect(jsonPath("$.items[1].totalPrice")
                        .value(2500.0));

        // GET: Retrieve purchases
        mockMvc.perform(get("/api/purchase"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].supplierName")
                        .value("API Test Supplier"))
                .andExpect(jsonPath("$[0].totalAmount")
                        .value(2600.0));
    }
}
