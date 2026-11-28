package com.rationshop.ration_shop_manager.service;

import com.rationshop.ration_shop_manager.model.Purchase;
import com.rationshop.ration_shop_manager.repository.PurchaseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;

    public PurchaseService(PurchaseRepository purchaseRepository){
        this.purchaseRepository = purchaseRepository;
    }

    public Purchase addPurchase(Purchase purchase){
        if (purchase == null || purchase.getSupplierName() == null
                || purchase.getSupplierName().isBlank()) {
            throw new IllegalArgumentException("Supplier name is required.");
        }
        if (purchase.getItems() == null || purchase.getItems().isEmpty()) {
            throw new IllegalArgumentException("At least one purchase item is required.");
        }
        purchase.getItems().forEach(item -> {
            if (item.getItemName() == null || item.getItemName().isBlank()
                    || item.getPricePerUnit() <= 0 || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Each item needs a name, positive price and positive quantity.");
            }
        });
        purchase.setSupplierName(purchase.getSupplierName().trim());

        // Default to today's date when the client does not provide one.
        if(purchase.getPurchaseDate() == null){
            purchase.setPurchaseDate(LocalDate.now());
        }
        // Items ka total + grand total calculate karo
        purchase.calculateTotalAmount();

        // Database me save karo
        return purchaseRepository.save(purchase);
    }

    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    public void deletePurchase(Long id) {
        purchaseRepository.deleteById(id);
    }
}
