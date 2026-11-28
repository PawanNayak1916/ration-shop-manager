
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Payment;
import com.rationshop.ration_shop_manager.repository.PaymentRepository;
import com.rationshop.ration_shop_manager.service.DueService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
class PaymentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private DueService dueService;

    @Test
    void shouldSaveAndRetrievePaymentThroughAPI() throws Exception {

        String paymentJson = """
        {
            "supplierName": "API Payment Supplier",
            "paymentDate": "2026-10-30",
            "amount": 4000,
            "method": "UPI",
            "note": "Paid through PhonePe"
        }
        """;

        // POST: Save payment
        mockMvc.perform(post("/api/payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.supplierName")
                        .value("API Payment Supplier"))
                .andExpect(jsonPath("$.amount").value(4000.0))
                .andExpect(jsonPath("$.method").value("UPI"))
                .andExpect(jsonPath("$.note").value("Paid through PhonePe"));

        // GET: Retrieve payments
        mockMvc.perform(get("/api/payment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].supplierName")
                        .value("API Payment Supplier"))
                .andExpect(jsonPath("$[0].amount").value(4000.0))
                .andExpect(jsonPath("$[0].method").value("UPI"))
                .andExpect(jsonPath("$[0].note").value("Paid through PhonePe"));

        // Verify payment persisted in database
        Payment savedPayment = paymentRepository
                .findBySupplierName("API Payment Supplier")
                .get(0);

        org.junit.jupiter.api.Assertions.assertEquals(
                4000.0, savedPayment.getAmount(), 0.001);

        // No purchase exists for this supplier, so due = -4000
        org.junit.jupiter.api.Assertions.assertEquals(
                -4000.0,
                dueService.calculateDue("API Payment Supplier"),
                0.001);
    }
}
