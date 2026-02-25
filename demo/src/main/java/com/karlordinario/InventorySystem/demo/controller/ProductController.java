package com.karlordinario.InventorySystem.demo.controller;

import com.karlordinario.InventorySystem.demo.model.AuditLog;
import com.karlordinario.InventorySystem.demo.model.Product;
import com.karlordinario.InventorySystem.demo.repository.AuditLogRepository;
import com.karlordinario.InventorySystem.demo.repository.ProductRepository;
import com.karlordinario.InventorySystem.demo.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private AuditLogRepository auditLogRepository; // <--- ADD THIS

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/audit")
    public List<AuditLog> getAuditLogs() {
        return auditLogRepository.findAll();
    }
    // ------------------------------------------

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productRepository.save(product);
    }

    @PostMapping("/{id}/sell")
    public String sellProduct(@PathVariable Long id, @RequestParam int qty) {
        try {
            inventoryService.sellProduct(id, qty);
            return "Success! Sold " + qty + " items.";
        } catch (RuntimeException e) {
            return "Error: " + e.getMessage();
        }
    }

    @Autowired
    private com.karlordinario.InventorySystem.demo.repository.BatchRepository batchRepository; // Add this import & injection

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(productDetails.getName());
        product.setCategory(productDetails.getCategory());
        product.setSellingPrice(productDetails.getSellingPrice());
        product.setSafetyStockLevel(productDetails.getSafetyStockLevel());

        return productRepository.save(product);
    }

    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return "Product deleted successfully";
    }

    @PostMapping("/{id}/restock")
    public com.karlordinario.InventorySystem.demo.model.Batch addBatch(@PathVariable Long id, @RequestBody com.karlordinario.InventorySystem.demo.model.Batch batch) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        batch.setProduct(product);
        return batchRepository.save(batch);
    }

    @PutMapping("/batches/{batchId}")
    public com.karlordinario.InventorySystem.demo.model.Batch updateBatch(@PathVariable Long batchId, @RequestBody com.karlordinario.InventorySystem.demo.model.Batch batchDetails) {
        com.karlordinario.InventorySystem.demo.model.Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new RuntimeException("Batch not found"));

        batch.setQuantityRemaining(batchDetails.getQuantityRemaining());
        batch.setExpiryDate(batchDetails.getExpiryDate());
        batch.setCostPrice(batchDetails.getCostPrice());

        return batchRepository.save(batch);
    }


    @PostMapping("/batches/{batchId}/sell")
    public String sellBatch(@PathVariable Long batchId, @RequestParam int qty) {
        inventoryService.sellSpecificBatch(batchId, qty);
        return "Transaction recorded";
    }

    @DeleteMapping("/batches/{batchId}")
    public String deleteBatch(@PathVariable Long batchId) {
        inventoryService.deleteBatchAsLoss(batchId);
        return "Batch discarded and logged as loss";
    }
}
