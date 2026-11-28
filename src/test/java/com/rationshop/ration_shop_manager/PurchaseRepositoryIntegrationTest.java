
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Purchase;
import com.rationshop.ration_shop_manager.model.PurchaseItem;
import com.rationshop.ration_shop_manager.repository.PurchaseRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PurchaseRepositoryIntegrationTest {

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrievePurchaseWithItems() {

        Purchase purchase = new Purchase();
        purchase.setSupplierName("Integration Test Supplier");
        purchase.setPurchaseDate(LocalDate.now());

        PurchaseItem rice = new PurchaseItem();
        rice.setItemName("Rice");
        rice.setPricePerUnit(20);
        rice.setQuantity(5);

        PurchaseItem milk = new PurchaseItem();
        milk.setItemName("Milk");
        milk.setPricePerUnit(50);
        milk.setQuantity(50);

        purchase.setItems(List.of(rice, milk));
        purchase.calculateTotalAmount();

        Purchase saved = purchaseRepository.saveAndFlush(purchase);

        Long purchaseId = saved.getId();

        assertNotNull(purchaseId);

        // Clear first-level cache to force database retrieval
        entityManager.clear();

        Purchase retrieved = purchaseRepository.findById(purchaseId)
                .orElseThrow();

        assertEquals("Integration Test Supplier",
                retrieved.getSupplierName());

        assertEquals(2600.0,
                retrieved.getTotalAmount(), 0.001);

        assertEquals(2, retrieved.getItems().size());

        assertEquals(100.0,
                retrieved.getItems().get(0).getTotalPrice(), 0.001);

        assertEquals(2500.0,
                retrieved.getItems().get(1).getTotalPrice(), 0.001);
    }
}
