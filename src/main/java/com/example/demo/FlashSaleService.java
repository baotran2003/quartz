package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FlashSaleService {
    
    private final FlashSaleRepository flashSaleRepository;
    private final FlashSaleSchedulerService schedulerService;
    
    // Create
    @Transactional
    public FlashSale createFlashSale(FlashSale flashSale) {
        // Set initial active to false, will be activated by scheduled job
        flashSale.setActive(false);
        FlashSale saved = flashSaleRepository.save(flashSale);
        
        // Schedule the start and end jobs
        schedulerService.scheduleFlashSale(saved);
        
        return saved;
    }
    
    // Read - Get all
    public List<FlashSale> getAllFlashSales() {
        return flashSaleRepository.findAll();
    }
    
    // Read - Get by ID
    public Optional<FlashSale> getFlashSaleById(Long id) {
        return flashSaleRepository.findById(id);
    }
    
    // Read - Get active flash sales
    public List<FlashSale> getActiveFlashSales() {
        return flashSaleRepository.findByActiveTrue();
    }
    
    // Read - Search by product name
    public List<FlashSale> searchByProductName(String productName) {
        return flashSaleRepository.findByProductNameContainingIgnoreCase(productName);
    }
    
    // Update
    @Transactional
    public FlashSale updateFlashSale(Long id, FlashSale flashSaleDetails) {
        FlashSale flashSale = flashSaleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Flash sale not found with id: " + id));
        
        flashSale.setProductName(flashSaleDetails.getProductName());
        flashSale.setDescription(flashSaleDetails.getDescription());
        flashSale.setOriginalPrice(flashSaleDetails.getOriginalPrice());
        flashSale.setDiscountPrice(flashSaleDetails.getDiscountPrice());
        flashSale.setQuantity(flashSaleDetails.getQuantity());
        flashSale.setSoldQuantity(flashSaleDetails.getSoldQuantity());
        flashSale.setStartTime(flashSaleDetails.getStartTime());
        flashSale.setEndTime(flashSaleDetails.getEndTime());
        flashSale.setActive(flashSaleDetails.getActive());
        
        FlashSale updated = flashSaleRepository.save(flashSale);
        
        // Reschedule jobs with new times
        schedulerService.rescheduleFlashSale(updated);
        
        return updated;
    }
    
    // Delete
    @Transactional
    public void deleteFlashSale(Long id) {
        FlashSale flashSale = flashSaleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Flash sale not found with id: " + id));
        
        // Unschedule jobs before deleting
        schedulerService.unscheduleFlashSale(id);
        
        flashSaleRepository.delete(flashSale);
    }
    
    // Soft delete - deactivate
    @Transactional
    public FlashSale deactivateFlashSale(Long id) {
        FlashSale flashSale = flashSaleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Flash sale not found with id: " + id));
        flashSale.setActive(false);
        return flashSaleRepository.save(flashSale);
    }
}
