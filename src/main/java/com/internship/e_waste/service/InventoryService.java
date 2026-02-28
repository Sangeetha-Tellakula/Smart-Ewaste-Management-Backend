package com.internship.e_waste.service;

import com.internship.e_waste.model.InventoryItem;
import com.internship.e_waste.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository repo;

    public InventoryItem addItem(InventoryItem item) {
        // basic validation/normalize
        if (item.getQuantity() <= 0) item.setQuantity(1);
        return repo.save(item);
    }

    public List<InventoryItem> getAll() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(InventoryItem::getAddedAt).reversed())
                .collect(Collectors.toList());
    }

    public InventoryItem updateItem(Long id, InventoryItem updated) {
        InventoryItem i = repo.findById(id).orElseThrow(() -> new RuntimeException("Inventory item not found"));
        i.setWasteType(updated.getWasteType());
        i.setWeight(updated.getWeight());
        i.setQuantity(updated.getQuantity());
        i.setNotes(updated.getNotes());
        return repo.save(i);
    }

    public void deleteItem(Long id) {
        repo.deleteById(id);
    }

    public Double getTotalWeight() {
        Double w = repo.totalWeight();
        return w == null ? 0.0 : w;
    }

    public List<InventoryItem> getByType(String type) {
        return repo.findByWasteType(type);
    }

    public List<InventoryItem> getByDateRange(LocalDateTime start, LocalDateTime end) {
        return repo.findByDateRange(start, end);
    }

    public Map<String, Long> getCountByCategory() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(InventoryItem::getWasteType, Collectors.counting()));
    }

    public List<InventoryItem> getLatestFive() {
        return repo.findTop5ByOrderByAddedAtDesc();
    }
}
