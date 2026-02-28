package com.internship.e_waste.controller;

import com.internship.e_waste.model.InventoryItem;
import com.internship.e_waste.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class AdminInventoryController {

    private final InventoryService inventoryService;

    // Add new inventory entry (manual or from admin)
    @PostMapping("/add")
    public ResponseEntity<InventoryItem> add(@RequestBody InventoryItem item) {
        return ResponseEntity.ok(inventoryService.addItem(item));
    }

    // View all inventory items
    @GetMapping
    public ResponseEntity<List<InventoryItem>> getAll() {
        return ResponseEntity.ok(inventoryService.getAll());
    }

    // Update entry
    @PutMapping("/update/{id}")
    public ResponseEntity<InventoryItem> update(@PathVariable Long id, @RequestBody InventoryItem item) {
        return ResponseEntity.ok(inventoryService.updateItem(id, item));
    }

    // Delete entry
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        inventoryService.deleteItem(id);
        return ResponseEntity.ok("Deleted");
    }

    // Total weight summary
    @GetMapping("/total-weight")
    public ResponseEntity<Double> totalWeight() {
        return ResponseEntity.ok(inventoryService.getTotalWeight());
    }

    // Category summary (counts)
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> summary() {
        return ResponseEntity.ok(inventoryService.getCountByCategory());
    }

    // Latest items
    @GetMapping("/latest")
    public ResponseEntity<List<InventoryItem>> latest() {
        return ResponseEntity.ok(inventoryService.getLatestFive());
    }

    // By type
    @GetMapping("/type")
    public ResponseEntity<List<InventoryItem>> byType(@RequestParam String wasteType) {
        return ResponseEntity.ok(inventoryService.getByType(wasteType));
    }

    // By date range (pass ISO date-times, e.g. 2025-12-01T00:00:00)
    @GetMapping("/range")
    public ResponseEntity<List<InventoryItem>> byRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        return ResponseEntity.ok(inventoryService.getByDateRange(start, end));
    }
}
