package com.example.grocerylist.controller;

import com.example.grocerylist.model.GroceryItem;
import com.example.grocerylist.service.GroceryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller for managing grocery items.
 * This controller provides the HTTP endpoints that will be exposed through MCP tools.
 */
@RestController
@RequestMapping("/api/groceries")
@CrossOrigin(origins = "*") // For development purposes
public class GroceryController {
    
    private final GroceryService groceryService;
    
    @Autowired
    public GroceryController(GroceryService groceryService) {
        this.groceryService = groceryService;
    }
    
    /**
     * Get all grocery items or filter by category/status.
     * 
     * @param category Optional category filter
     * @param completed Optional completion status filter
     * @param search Optional search term
     * @return List of grocery items
     */
    @GetMapping
    public ResponseEntity<List<GroceryItem>> getAllGroceries(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String search) {
        
        List<GroceryItem> groceries;
        
        if (search != null && !search.trim().isEmpty()) {
            groceries = groceryService.searchGroceries(search);
        } else if (category != null) {
            groceries = groceryService.getGroceriesByCategory(category);
        } else if (completed != null) {
            groceries = groceryService.getGroceriesByStatus(completed);
        } else {
            groceries = groceryService.getAllGroceries();
        }
        
        return ResponseEntity.ok(groceries);
    }
    
    /**
     * Get a specific grocery item by ID.
     * 
     * @param id The ID of the grocery item
     * @return The grocery item if found
     */
    @GetMapping("/{id}")
    public ResponseEntity<GroceryItem> getGroceryById(@PathVariable Long id) {
        Optional<GroceryItem> grocery = groceryService.getGroceryById(id);
        return grocery.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Add a new grocery item to the list.
     * 
     * @param groceryItem The grocery item to add
     * @return The created grocery item with assigned ID
     */
    @PostMapping
    public ResponseEntity<GroceryItem> addGroceryItem(@Valid @RequestBody GroceryItem groceryItem) {
        GroceryItem createdItem = groceryService.addGroceryItem(groceryItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }
    
    /**
     * Update an existing grocery item.
     * 
     * @param id The ID of the grocery item to update
     * @param groceryItem The updated grocery item data
     * @return The updated grocery item
     */
    @PutMapping("/{id}")
    public ResponseEntity<GroceryItem> updateGroceryItem(@PathVariable Long id, 
                                                        @Valid @RequestBody GroceryItem groceryItem) {
        Optional<GroceryItem> updatedItem = groceryService.updateGroceryItem(id, groceryItem);
        return updatedItem.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Mark a grocery item as completed or uncompleted.
     * 
     * @param id The ID of the grocery item
     * @param completed The completion status to set
     * @return The updated grocery item
     */
    @PatchMapping("/{id}/completed")
    public ResponseEntity<GroceryItem> markGroceryCompleted(@PathVariable Long id, 
                                                           @RequestParam boolean completed) {
        Optional<GroceryItem> updatedItem = groceryService.markGroceryCompleted(id, completed);
        return updatedItem.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Delete a grocery item by ID.
     * 
     * @param id The ID of the grocery item to delete
     * @return Success status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroceryItem(@PathVariable Long id) {
        boolean deleted = groceryService.deleteGroceryItem(id);
        return deleted ? ResponseEntity.noContent().build() 
                      : ResponseEntity.notFound().build();
    }
    
    /**
     * Clear all grocery items from the list.
     * 
     * @return Success status
     */
    @DeleteMapping
    public ResponseEntity<Void> clearAllGroceries() {
        groceryService.clearAllGroceries();
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Get basic statistics about the grocery list.
     * 
     * @return Statistics object
     */
    @GetMapping("/stats")
    public ResponseEntity<GroceryStats> getGroceryStats() {
        List<GroceryItem> allItems = groceryService.getAllGroceries();
        long completedCount = allItems.stream().mapToLong(item -> item.isCompleted() ? 1 : 0).sum();
        long pendingCount = allItems.size() - completedCount;
        
        GroceryStats stats = new GroceryStats(allItems.size(), completedCount, pendingCount);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Simple statistics response class.
     */
    public static class GroceryStats {
        private final long totalItems;
        private final long completedItems;
        private final long pendingItems;
        
        public GroceryStats(long totalItems, long completedItems, long pendingItems) {
            this.totalItems = totalItems;
            this.completedItems = completedItems;
            this.pendingItems = pendingItems;
        }
        
        public long getTotalItems() { return totalItems; }
        public long getCompletedItems() { return completedItems; }
        public long getPendingItems() { return pendingItems; }
    }
}