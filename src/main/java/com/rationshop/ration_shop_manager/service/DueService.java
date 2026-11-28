package com.rationshop.ration_shop_manager.service;

import com.rationshop.ration_shop_manager.model.Payment;
import com.rationshop.ration_shop_manager.model.Purchase;
import com.rationshop.ration_shop_manager.repository.PaymentRepository;
import com.rationshop.ration_shop_manager.repository.PurchaseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DueService {

    private final PurchaseRepository purchaseRepository;
    private final PaymentRepository paymentRepository;

    public DueService(PurchaseRepository purchaseRepository, PaymentRepository paymentRepository){
        this.purchaseRepository = purchaseRepository;
        this.paymentRepository = paymentRepository;
    }

    public double calculateDue(String supplierName){
        List<Purchase> purchases = purchaseRepository.findBySupplierNameIgnoreCase(supplierName);
        List<Payment> payments = paymentRepository.findBySupplierNameIgnoreCase(supplierName);

        double totalPurchase = purchases.stream()
                .mapToDouble(Purchase::getTotalAmount)
                .sum();
        double totalPayment = payments.stream()
                .mapToDouble(Payment::getAmount)
                .sum();

        return totalPurchase - totalPayment;
    }
}
