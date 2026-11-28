package com.portfolio.retail.config;

import com.portfolio.retail.model.Product;
import com.portfolio.retail.repo.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;

/** Seeds demo data for the in-memory dev profile only.
 *  Under the "postgres" profile the data is seeded by Flyway (V2__seed.sql). */
@Configuration
@Profile("dev")
public class DataSeeder {
    @Bean
    CommandLineRunner seed(ProductRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(new Product("Espresso Beans 1kg", "GRO-1001", "Grocery", new BigDecimal("12.90"), 120, 30, "BeanCo"));
            repo.save(new Product("Oat Milk 1L", "GRO-1002", "Grocery", new BigDecimal("1.80"), 18, 40, "FarmFresh"));
            repo.save(new Product("Thermal Receipt Roll", "POS-2001", "POS Supplies", new BigDecimal("0.65"), 500, 100, "PaperPlus"));
            repo.save(new Product("Barcode Scanner", "POS-2002", "Hardware", new BigDecimal("89.00"), 7, 10, "ScanTech"));
            repo.save(new Product("Shopping Basket", "STO-3001", "Store", new BigDecimal("4.50"), 60, 25, "PlastiCo"));
            repo.save(new Product("Price Label Pack", "STO-3002", "Store", new BigDecimal("3.20"), 15, 50, "PaperPlus"));
            repo.save(new Product("Cola 0.5L", "GRO-1003", "Grocery", new BigDecimal("1.10"), 240, 60, "DrinkCo"));
            repo.save(new Product("Reusable Bag", "STO-3003", "Store", new BigDecimal("0.90"), 9, 30, "EcoBag"));
            repo.save(new Product("Chocolate Bar", "GRO-1004", "Grocery", new BigDecimal("1.50"), 300, 80, "SweetCo"));
            repo.save(new Product("Card Terminal", "POS-2003", "Hardware", new BigDecimal("150.00"), 4, 5, "PayTech"));
        };
    }
}
