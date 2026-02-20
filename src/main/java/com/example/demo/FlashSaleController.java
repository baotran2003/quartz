package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flash-sales")
@RequiredArgsConstructor
public class FlashSaleController {
    
    private final FlashSaleService flashSaleService;
    
    // Create
    @PostMapping
    public ResponseEntity<FlashSale> createFlashSale(@RequestBody FlashSale flashSale) {
        FlashSale created = flashSaleService.createFlashSale(flashSale);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    // Read - Get all
    @GetMapping
    public ResponseEntity<List<FlashSale>> getAllFlashSales() {
        List<FlashSale> flashSales = flashSaleService.getAllFlashSales();
        return ResponseEntity.ok(flashSales);
    }
    
    // Read - Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<FlashSale> getFlashSaleById(@PathVariable Long id) {
        return flashSaleService.getFlashSaleById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    // Read - Get active flash sales
    @GetMapping("/active")
    public ResponseEntity<List<FlashSale>> getActiveFlashSales() {
        List<FlashSale> activeFlashSales = flashSaleService.getActiveFlashSales();
        return ResponseEntity.ok(activeFlashSales);
    }
    
    // Read - Search by product name
    @GetMapping("/search")
    public ResponseEntity<List<FlashSale>> searchFlashSales(@RequestParam String productName) {
        List<FlashSale> flashSales = flashSaleService.searchByProductName(productName);
        return ResponseEntity.ok(flashSales);
    }
    
    // Update
    @PutMapping("/{id}")
    public ResponseEntity<FlashSale> updateFlashSale(
            @PathVariable Long id, 
            @RequestBody FlashSale flashSaleDetails) {
        try {
            FlashSale updated = flashSaleService.updateFlashSale(id, flashSaleDetails);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlashSale(@PathVariable Long id) {
        try {
            flashSaleService.deleteFlashSale(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Soft delete - Deactivate
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<FlashSale> deactivateFlashSale(@PathVariable Long id) {
        try {
            FlashSale deactivated = flashSaleService.deactivateFlashSale(id);
            return ResponseEntity.ok(deactivated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
