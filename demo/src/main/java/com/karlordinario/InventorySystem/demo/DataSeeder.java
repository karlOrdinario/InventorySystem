//ONLY FOR LAZY TESTING TO BE DELETED LATER

package com.karlordinario.InventorySystem.demo; // CHECK PACKAGE NAME

import com.karlordinario.InventorySystem.demo.model.Batch;
import com.karlordinario.InventorySystem.demo.model.Product;
import com.karlordinario.InventorySystem.demo.repository.BatchRepository;
import com.karlordinario.InventorySystem.demo.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(ProductRepository productRepo, BatchRepository batchRepo) {
        return args -> {
            // Only load data if the DB is empty
            // this is just sample data for testing

            if (productRepo.count() == 0) {
                Product milk = new Product();
                milk.setName("Nestle Fresh Milk");
                milk.setCategory("Dairy");
                milk.setSafetyStockLevel(10);
                milk.setSellingPrice(BigDecimal.valueOf(100.00));
                productRepo.save(milk);

                Batch milkBatch = new Batch();
                milkBatch.setProduct(milk);
                milkBatch.setQuantityRemaining(20);
                milkBatch.setExpiryDate(LocalDate.now().plusDays(5));
                milkBatch.setCostPrice(BigDecimal.valueOf(50.00));
                batchRepo.save(milkBatch);

                Product shampoo = new Product();
                shampoo.setName("Head & Shoulders");
                shampoo.setCategory("Toiletries");
                shampoo.setSafetyStockLevel(5);
                shampoo.setSellingPrice(BigDecimal.valueOf(350.00));
                productRepo.save(shampoo);

                Batch shampooBatch = new Batch();
                shampooBatch.setProduct(shampoo);
                shampooBatch.setQuantityRemaining(10);
                shampooBatch.setExpiryDate(LocalDate.now().plusMonths(6));
                shampooBatch.setCostPrice(BigDecimal.valueOf(200.00));
                batchRepo.save(shampooBatch);

                System.out.println("--- NEW DATA LOADED ---");
            }
        };
    }
}
