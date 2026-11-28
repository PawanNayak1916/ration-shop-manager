
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Purchase;
import com.rationshop.ration_shop_manager.model.PurchaseItem;
import com.rationshop.ration_shop_manager.repository.PurchaseRepository;
import com.rationshop.ration_shop_manager.service.PurchaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PurchaseServiceTest {

    private PurchaseRepository purchaseRepository;
    private PurchaseService purchaseService;

    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        purchaseService = new PurchaseService(purchaseRepository);
    }

    @Test
    void shouldCalculatePurchaseTotalAndSavePurchase() {

        Purchase purchase = new Purchase();
        purchase.setSupplierName("ABC Wholesale");

        PurchaseItem rice = new PurchaseItem();
        rice.setItemName("Rice");
        rice.setPricePerUnit(20);
        rice.setQuantity(5);

        PurchaseItem milk = new PurchaseItem();
        milk.setItemName("Milk");
        milk.setPricePerUnit(50);
        milk.setQuantity(50);

        purchase.setItems(List.of(rice, milk));

        when(purchaseRepository.save(purchase))
                .thenReturn(purchase);

        Purchase savedPurchase =
                purchaseService.addPurchase(purchase);

        assertEquals(2600.0, savedPurchase.getTotalAmount(), 0.001);
        assertEquals(100.0, rice.getTotalPrice(), 0.001);
        assertEquals(2500.0, milk.getTotalPrice(), 0.001);

        assertNotNull(savedPurchase.getPurchaseDate());
        assertEquals(LocalDate.now(), savedPurchase.getPurchaseDate());

        verify(purchaseRepository, times(1)).save(purchase);
    }
}
