package com.karlordinario.InventorySystem.demo.service;

import com.karlordinario.InventorySystem.demo.model.AuditLog;
import com.karlordinario.InventorySystem.demo.model.Batch;
import com.karlordinario.InventorySystem.demo.model.Product;
import com.karlordinario.InventorySystem.demo.repository.AuditLogRepository;
import com.karlordinario.InventorySystem.demo.repository.BatchRepository;
import com.karlordinario.InventorySystem.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class InventoryService {

    @Autowired
    private BatchRepository batchRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional
    public void sellProduct(Long productId, int quantityNeeded) {
        Product product = productRepository.findById(productId).orElseThrow();
        List<Batch> batches = batchRepository.findByProductIdOrderByExpiryDateAsc(productId);

        int quantityToFulfil = quantityNeeded;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (Batch batch : batches) {
            if (quantityToFulfil <= 0) break;

            // Skip expired batches for automatic sale (Optional rule, but safe)
            if (batch.getExpiryDate().isBefore(LocalDate.now())) continue;

            int available = batch.getQuantityRemaining();
            int take = Math.min(available, quantityToFulfil);

            if (take > 0) {
                totalCost = totalCost.add(batch.getCostPrice().multiply(BigDecimal.valueOf(take)));
                batch.setQuantityRemaining(available - take);
                quantityToFulfil -= take;

                if (batch.getQuantityRemaining() == 0) batchRepository.delete(batch);
                else batchRepository.save(batch);
            }
        }

        if (quantityToFulfil > 0) throw new RuntimeException("Insufficient fresh stock!");

        logTransaction("AUTO_SALE", product.getName(), quantityNeeded,
                product.getSellingPrice().multiply(BigDecimal.valueOf(quantityNeeded)), totalCost);
    }

    @Transactional
    public void sellSpecificBatch(Long batchId, int qty) {
        Batch batch = batchRepository.findById(batchId).orElseThrow();
        Product product = batch.getProduct();

        if (batch.getQuantityRemaining() < qty) throw new RuntimeException("Not enough stock in batch");

        boolean isExpired = batch.getExpiryDate().isBefore(LocalDate.now());
        BigDecimal cost = batch.getCostPrice().multiply(BigDecimal.valueOf(qty));
        BigDecimal revenue = isExpired ? BigDecimal.ZERO : product.getSellingPrice().multiply(BigDecimal.valueOf(qty));
        String action = isExpired ? "EXPIRY_LOSS" : "BATCH_SALE";

        batch.setQuantityRemaining(batch.getQuantityRemaining() - qty);
        if (batch.getQuantityRemaining() == 0) batchRepository.delete(batch);
        else batchRepository.save(batch);

        logTransaction(action, product.getName() + " (Batch #" + batchId + ")", qty, revenue, cost);
    }

    @Transactional
    public void deleteBatchAsLoss(Long batchId) {
        Batch batch = batchRepository.findById(batchId).orElseThrow();

        BigDecimal costOfLoss = batch.getCostPrice().multiply(BigDecimal.valueOf(batch.getQuantityRemaining()));

        logTransaction("DEFECTIVE/LOST", batch.getProduct().getName() + " (Batch #" + batchId + ")",
                batch.getQuantityRemaining(), BigDecimal.ZERO, costOfLoss);

        batchRepository.delete(batch);
    }

    private void logTransaction(String action, String pName, int qty, BigDecimal rev, BigDecimal cogs) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setProductName(pName);
        log.setQuantityChanged(qty);
        log.setRevenue(rev);
        log.setCostOfGoodsSold(cogs);
        log.setProfit(rev.subtract(cogs));
        auditLogRepository.save(log);
    }
}