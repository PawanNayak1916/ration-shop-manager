
package com.rationshop.ration_shop_manager.service;

import com.rationshop.ration_shop_manager.model.Supplier;
import com.rationshop.ration_shop_manager.repository.SupplierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public Supplier addSupplier(Supplier supplier) {
        if (supplier == null || supplier.getName() == null || supplier.getName().isBlank()) {
            throw new IllegalArgumentException("Supplier name is required.");
        }
        String name = supplier.getName().trim();

        Supplier existing = supplierRepository
                .findByNameIgnoreCase(name)
                .orElse(null);

        if (existing != null) {

            if (existing.isActive()) {
                throw new IllegalArgumentException(
                        "Supplier already exists."
                );
            }

            // Reactivate previously deactivated supplier
            existing.setActive(true);
            existing.setPhone(supplier.getPhone());
            existing.setAddress(supplier.getAddress());

            return supplierRepository.save(existing);
        }

        supplier.setName(name);
        supplier.setActive(true);

        return supplierRepository.save(supplier);
    }

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findByActiveTrueOrderByNameAsc();
    }

    public void deactivateSupplier(Long id) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Supplier not found."));

        supplier.setActive(false);

        supplierRepository.save(supplier);
    }
}
