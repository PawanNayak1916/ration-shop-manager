
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Payment;
import com.rationshop.ration_shop_manager.repository.PaymentRepository;
import com.rationshop.ration_shop_manager.service.PaymentService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private PaymentRepository paymentRepository;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        paymentService = new PaymentService(paymentRepository);
    }

    @Test
    void shouldSavePaymentSuccessfully() {

        Payment payment = new Payment();
        payment.setSupplierName("ABC Wholesale");
        payment.setAmount(4000);
        payment.setPaymentDate(LocalDate.now());

        when(paymentRepository.save(payment)).thenReturn(payment);

        Payment savedPayment = paymentService.addPayment(payment);

        assertNotNull(savedPayment);
        assertEquals("ABC Wholesale", savedPayment.getSupplierName());
        assertEquals(4000.0, savedPayment.getAmount(), 0.001);

        verify(paymentRepository, times(1)).save(payment);
    }

    @Test
    void shouldSetCurrentDateWhenPaymentDateIsNull() {

        Payment payment = new Payment();
        payment.setSupplierName("ABC Wholesale");
        payment.setAmount(2000);

        when(paymentRepository.save(payment)).thenReturn(payment);

        Payment savedPayment = paymentService.addPayment(payment);

        assertEquals(LocalDate.now(), savedPayment.getPaymentDate());

        verify(paymentRepository, times(1)).save(payment);
    }

    @Test
    void shouldReturnAllPayments() {

        Payment first = new Payment();
        first.setAmount(2000);

        Payment second = new Payment();
        second.setAmount(3000);

        when(paymentRepository.findAll())
                .thenReturn(java.util.List.of(first, second));

        var payments = paymentService.getAllPayments();

        assertEquals(2, payments.size());
        verify(paymentRepository, times(1)).findAll();
    }
}
