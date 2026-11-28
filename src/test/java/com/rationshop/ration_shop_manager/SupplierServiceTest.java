
package com.rationshop.ration_shop_manager;

import com.rationshop.ration_shop_manager.model.Supplier;
import com.rationshop.ration_shop_manager.repository.SupplierRepository;
import com.rationshop.ration_shop_manager.service.SupplierService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SupplierServiceTest {

    private SupplierRepository supplierRepository;
    private SupplierService supplierService;

    @BeforeEach
    void setUp() {
        supplierRepository = mock(SupplierRepository.class);
        supplierService = new SupplierService(supplierRepository);
    }

    @Test
    void shouldSaveSupplierSuccessfully() {

        Supplier supplier = new Supplier();
        supplier.setName("ABC Wholesale");
        supplier.setPhone("9876543210");

        when(supplierRepository.save(supplier))
                .thenReturn(supplier);

        Supplier savedSupplier = supplierService.addSupplier(supplier);

        assertNotNull(savedSupplier);
        assertEquals("ABC Wholesale", savedSupplier.getName());
        assertEquals("9876543210", savedSupplier.getPhone());

        verify(supplierRepository, times(1)).save(supplier);
    }

    @Test
    void shouldReturnAllSuppliers() {

        Supplier first = new Supplier();
        first.setName("ABC Wholesale");

        Supplier second = new Supplier();
        second.setName("XYZ Traders");

        when(supplierRepository.findAll())
                .thenReturn(List.of(first, second));

        List<Supplier> suppliers = supplierService.getAllSuppliers();

        assertEquals(2, suppliers.size());
        assertEquals("ABC Wholesale", suppliers.get(0).getName());
        assertEquals("XYZ Traders", suppliers.get(1).getName());

        verify(supplierRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoSuppliersExist() {

        when(supplierRepository.findAll())
                .thenReturn(List.of());

        List<Supplier> suppliers = supplierService.getAllSuppliers();

        assertTrue(suppliers.isEmpty());

        verify(supplierRepository, times(1)).findAll();
    }
}
