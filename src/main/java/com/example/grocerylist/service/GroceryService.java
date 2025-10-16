package com.example.grocerylist.service;

import com.example.grocerylist.model.GroceryItem;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Service class for managing grocery items.
 * This demonstrates in-memory data management for MCP resource handling.
 * In a real application, this would typically interact with a database.
 */
@Service
public class GroceryService {
    
    private final Map<Long, GroceryItem> groceryStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    /**
     * Constructor that initializes with some sample data for demonstration purposes.
     */
    public GroceryService() {
        // Add some initial sample data
        addGroceryItem(new GroceryItem("Milk", "Dairy", 1, "gallon", "Whole milk"));
        addGroceryItem(new GroceryItem("Bread", "Bakery", 2, "loaf", "Whole wheat"));
        addGroceryItem(new GroceryItem("Apples", "Produce", 6, "pieces", "Honeycrisp"));
    }
    
    /**
     * Retrieve all grocery items.
     * 
     * @return List of all grocery items
     */
    public List<GroceryItem> getAllGroceries() {
        return new ArrayList<>(groceryStore.values());
    }
    
    /**
     * Retrieve grocery items filtered by category.
     * 
     * @param category The category to filter by
     * @return List of grocery items in the specified category
     */
    public List<GroceryItem> getGroceriesByCategory(String category) {
        return groceryStore.values().stream()
                .filter(item -> category == null || category.equalsIgnoreCase(item.getCategory()))
                .collect(Collectors.toList());
    }
    
    /**
     * Retrieve grocery items filtered by completion status.
     * 
     * @param completed The completion status to filter by
     * @return List of grocery items with the specified completion status
     */
    public List<GroceryItem> getGroceriesByStatus(boolean completed) {
        return groceryStore.values().stream()
                .filter(item -> item.isCompleted() == completed)
                .collect(Collectors.toList());
    }
    
    /**
     * Retrieve a specific grocery item by ID.
     * 
     * @param id The ID of the grocery item
     * @return Optional containing the grocery item if found, empty otherwise
     */
    public Optional<GroceryItem> getGroceryById(Long id) {
        return Optional.ofNullable(groceryStore.get(id));
    }
    
    /**
     * Add a new grocery item to the list.
     * 
     * @param groceryItem The grocery item to add
     * @return The added grocery item with assigned ID
     */
    public GroceryItem addGroceryItem(GroceryItem groceryItem) {
        Long id = idGenerator.getAndIncrement();
        groceryItem.setId(id);
        groceryStore.put(id, groceryItem);
        return groceryItem;
    }
    
    /**
     * Update an existing grocery item.
     * 
     * @param id The ID of the grocery item to update
     * @param updatedItem The updated grocery item data
     * @return Optional containing the updated grocery item if found, empty otherwise
     */
    public Optional<GroceryItem> updateGroceryItem(Long id, GroceryItem updatedItem) {
        if (groceryStore.containsKey(id)) {
            updatedItem.setId(id);
            GroceryItem existingItem = groceryStore.get(id);
            updatedItem.setCreatedAt(existingItem.getCreatedAt()); // Preserve creation time
            groceryStore.put(id, updatedItem);
            return Optional.of(updatedItem);
        }
        return Optional.empty();
    }
    
    /**
     * Mark a grocery item as completed or uncompleted.
     * 
     * @param id The ID of the grocery item
     * @param completed The completion status to set
     * @return Optional containing the updated grocery item if found, empty otherwise
     */
    public Optional<GroceryItem> markGroceryCompleted(Long id, boolean completed) {
        GroceryItem item = groceryStore.get(id);
        if (item != null) {
            item.setCompleted(completed);
            return Optional.of(item);
        }
        return Optional.empty();
    }
    
    /**
     * Delete a grocery item by ID.
     * 
     * @param id The ID of the grocery item to delete
     * @return true if the item was deleted, false if not found
     */
    public boolean deleteGroceryItem(Long id) {
        return groceryStore.remove(id) != null;
    }
    
    /**
     * Clear all grocery items from the list.
     */
    public void clearAllGroceries() {
        groceryStore.clear();
    }
    
    /**
     * Get the count of grocery items.
     * 
     * @return The total number of grocery items
     */
    public int getGroceryCount() {
        return groceryStore.size();
    }
    
    /**
     * Search for grocery items by name (case-insensitive).
     * 
     * @param searchTerm The search term to match against item names
     * @return List of grocery items with names containing the search term
     */
    public List<GroceryItem> searchGroceries(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllGroceries();
        }
        
        String lowerSearchTerm = searchTerm.toLowerCase().trim();
        return groceryStore.values().stream()
                .filter(item -> item.getName().toLowerCase().contains(lowerSearchTerm) ||
                               (item.getCategory() != null && item.getCategory().toLowerCase().contains(lowerSearchTerm)) ||
                               (item.getNotes() != null && item.getNotes().toLowerCase().contains(lowerSearchTerm)))
                .collect(Collectors.toList());
    }
}