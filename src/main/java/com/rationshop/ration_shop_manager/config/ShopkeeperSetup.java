package com.rationshop.ration_shop_manager.config;

import com.rationshop.ration_shop_manager.model.Shopkeeper;
import com.rationshop.ration_shop_manager.repository.ShopkeeperRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ShopkeeperSetup {

    @Bean
    CommandLineRunner createShopkeeper(
            ShopkeeperRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.shopkeeper.initial-password:}") String initialPassword) {

        return args -> {
            Shopkeeper shopkeeper = repository.findByUsername("shopkeeper")
                    .orElseGet(() -> {
                        Shopkeeper newShopkeeper = new Shopkeeper();
                        newShopkeeper.setUsername("shopkeeper");
                        return newShopkeeper;
                    });

            if (shopkeeper.isInitialPasswordMigrated()) {
                return;
            }

            if (initialPassword == null || initialPassword.isBlank()) {
                throw new IllegalStateException(
                        "Set APP_SHOPKEEPER_INITIAL_PASSWORD to initialize the shopkeeper account."
                );
            }

            shopkeeper.setPasswordHash(passwordEncoder.encode(initialPassword));
            shopkeeper.setInitialPasswordMigrated(true);
            repository.save(shopkeeper);
        };
    }
}
