
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Payment;
import com.rationshop.ration_shop_manager.model.Purchase;
import com.rationshop.ration_shop_manager.repository.PaymentRepository;
import com.rationshop.ration_shop_manager.repository.PurchaseRepository;
import com.rationshop.ration_shop_manager.service.DueService;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PaymentRepositoryIntegrationTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private DueService dueService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSavePaymentAndUpdateSupplierDue() {

        // Arrange: Save purchase of Rs. 6000
        Purchase purchase = new Purchase();
        purchase.setSupplierName("Payment Test Supplier");
        purchase.setPurchaseDate(LocalDate.now());
        purchase.setTotalAmount(6000);

        purchaseRepository.saveAndFlush(purchase);

        // Act: Save payment of Rs. 4000
        Payment payment = new Payment();
        payment.setSupplierName("Payment Test Supplier");
        payment.setPaymentDate(LocalDate.now());
        payment.setAmount(4000);

        Payment savedPayment = paymentRepository.saveAndFlush(payment);

        assertNotNull(savedPayment.getId());

        // Force fresh database retrieval
        entityManager.clear();

        Payment retrievedPayment =
                paymentRepository.findById(savedPayment.getId())
                        .orElseThrow();

        assertEquals("Payment Test Supplier",
                retrievedPayment.getSupplierName());

        assertEquals(4000.0,
                retrievedPayment.getAmount(), 0.001);

        // Verify supplier due after payment
        double due = dueService.calculateDue("Payment Test Supplier");

        assertEquals(2000.0, due, 0.001);
    }
}
