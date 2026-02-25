package com.karlordinario.InventorySystem.demo.repository;

import com.karlordinario.InventorySystem.demo.model.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {

    List<Batch> findByProductIdOrderByExpiryDateAsc(Long productId);
}
