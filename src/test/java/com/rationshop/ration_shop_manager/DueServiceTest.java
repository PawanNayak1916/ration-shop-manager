
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Payment;
import com.rationshop.ration_shop_manager.model.Purchase;
import com.rationshop.ration_shop_manager.repository.PaymentRepository;
import com.rationshop.ration_shop_manager.repository.PurchaseRepository;
import com.rationshop.ration_shop_manager.service.DueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DueServiceTest {

    private PurchaseRepository purchaseRepository;
    private PaymentRepository paymentRepository;
    private DueService dueService;

    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        paymentRepository = mock(PaymentRepository.class);

        dueService = new DueService(
                purchaseRepository,
                paymentRepository
        );
    }

    @Test
    void shouldCalculateRemainingDueCorrectly() {

        Purchase purchase = new Purchase();
        purchase.setTotalAmount(6000);

        Payment payment = new Payment();
        payment.setAmount(4000);

        when(purchaseRepository.findBySupplierNameIgnoreCase("ABC Wholesale"))
                .thenReturn(List.of(purchase));

        when(paymentRepository.findBySupplierNameIgnoreCase("ABC Wholesale"))
                .thenReturn(List.of(payment));

        double due = dueService.calculateDue("ABC Wholesale");

        assertEquals(2000.0, due, 0.001);
    }

    @Test
    void shouldIncludeAdditionalPurchasesInDue() {

        Purchase firstPurchase = new Purchase();
        firstPurchase.setTotalAmount(6000);

        Purchase secondPurchase = new Purchase();
        secondPurchase.setTotalAmount(5000);

        Payment payment = new Payment();
        payment.setAmount(4000);

        when(purchaseRepository.findBySupplierNameIgnoreCase("ABC Wholesale"))
                .thenReturn(List.of(firstPurchase, secondPurchase));

        when(paymentRepository.findBySupplierNameIgnoreCase("ABC Wholesale"))
                .thenReturn(List.of(payment));

        double due = dueService.calculateDue("ABC Wholesale");

        assertEquals(7000.0, due, 0.001);
    }

    @Test
    void shouldReturnZeroWhenNoPurchasesOrPaymentsExist() {

        when(purchaseRepository.findBySupplierNameIgnoreCase("ABC Wholesale"))
                .thenReturn(List.of());

        when(paymentRepository.findBySupplierNameIgnoreCase("ABC Wholesale"))
                .thenReturn(List.of());

        double due = dueService.calculateDue("ABC Wholesale");

        assertEquals(0.0, due, 0.001);
    }
}
