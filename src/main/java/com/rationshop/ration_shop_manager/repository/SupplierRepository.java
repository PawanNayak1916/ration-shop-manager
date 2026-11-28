package com.rationshop.ration_shop_manager.repository;

import com.rationshop.ration_shop_manager.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findByNameIgnoreCase(String name);

    List<Supplier> findByActiveTrueOrderByNameAsc();
}
