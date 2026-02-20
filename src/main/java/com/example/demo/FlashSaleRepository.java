package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlashSaleRepository extends JpaRepository<FlashSale, Long> {
    
    List<FlashSale> findByActiveTrue();
    
    List<FlashSale> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
    
    List<FlashSale> findByProductNameContainingIgnoreCase(String productName);
}
