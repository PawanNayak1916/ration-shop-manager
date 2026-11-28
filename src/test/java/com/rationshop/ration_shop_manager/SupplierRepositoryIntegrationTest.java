
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Supplier;
import com.rationshop.ration_shop_manager.repository.SupplierRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SupplierRepositoryIntegrationTest {

    @Autowired
    private SupplierRepository supplierRepository;

    @Test
    void shouldSaveAndRetrieveSupplierFromMySQL() {

        Supplier supplier = new Supplier();
        supplier.setName("Integration Test Supplier");
        supplier.setPhone("9876543210");

        // Save supplier into test database
        Supplier savedSupplier = supplierRepository.saveAndFlush(supplier);

        assertTrue(savedSupplier.getId() > 0);

        // Retrieve supplier from database
        Optional<Supplier> result =
                supplierRepository.findById(savedSupplier.getId());

        assertTrue(result.isPresent());

        Supplier retrievedSupplier = result.get();

        assertEquals("Integration Test Supplier",
                retrievedSupplier.getName());

        assertEquals("9876543210",
                retrievedSupplier.getPhone());
    }
}
