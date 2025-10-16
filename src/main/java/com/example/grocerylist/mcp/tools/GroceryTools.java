package com.example.grocerylist.mcp.tools;

import com.example.grocerylist.model.GroceryItem;
import com.example.grocerylist.service.GroceryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * MCP Tools for grocery list operations.
 * 
 * Tools in MCP are functions that allow external systems (like AI models) to 
 * perform actions on your data. Each tool has:
 * - A name (identifier)
 * - A description (what it does)
 * - Parameters (input schema)
 * - Implementation (the actual functionality)
 * 
 * This class demonstrates how to create tools for:
 * 1. Reading data (list_groceries)
 * 2. Writing data (add_grocery)
 * 3. Modifying data (update_grocery, mark_completed)
 * 4. Deleting data (delete_grocery)
 */
@Component
public class GroceryTools {
    
    private final GroceryService groceryService;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public GroceryTools(GroceryService groceryService, ObjectMapper objectMapper) {
        this.groceryService = groceryService;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Tool: list_groceries
     * Purpose: Retrieve grocery items, optionally filtered by category or completion status
     * 
     * @param category Optional category filter
     * @param completed Optional completion status filter
     * @param search Optional search term
     * @return JSON string of grocery items
     */
    public String listGroceries(String category, Boolean completed, String search) {
        try {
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
            
            return objectMapper.writeValueAsString(groceries);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to process grocery list: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Tool: add_grocery
     * Purpose: Add a new grocery item to the list
     * 
     * @param name Required item name
     * @param quantity Required quantity
     * @param category Optional category
     * @param unit Optional unit of measurement
     * @param notes Optional notes
     * @return JSON string of the created grocery item
     */
    public String addGrocery(String name, Integer quantity, String category, String unit, String notes) {
        try {
            if (name == null || name.trim().isEmpty()) {
                return "{\"error\": \"Item name is required\"}";
            }
            if (quantity == null || quantity <= 0) {
                return "{\"error\": \"Quantity must be a positive number\"}";
            }
            
            GroceryItem newItem = new GroceryItem(name.trim(), category, quantity, unit, notes);
            GroceryItem createdItem = groceryService.addGroceryItem(newItem);
            
            return objectMapper.writeValueAsString(createdItem);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to add grocery item: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Tool: get_grocery
     * Purpose: Retrieve a specific grocery item by ID
     * 
     * @param id The grocery item ID
     * @return JSON string of the grocery item or error message
     */
    public String getGrocery(Long id) {
        try {
            if (id == null) {
                return "{\"error\": \"Grocery ID is required\"}";
            }
            
            Optional<GroceryItem> grocery = groceryService.getGroceryById(id);
            if (grocery.isPresent()) {
                return objectMapper.writeValueAsString(grocery.get());
            } else {
                return "{\"error\": \"Grocery item not found with ID: " + id + "\"}";
            }
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to retrieve grocery item: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Tool: update_grocery
     * Purpose: Update an existing grocery item
     * 
     * @param id Required grocery item ID
     * @param name New name (optional)
     * @param quantity New quantity (optional)
     * @param category New category (optional)
     * @param unit New unit (optional)
     * @param notes New notes (optional)
     * @return JSON string of the updated grocery item
     */
    public String updateGrocery(Long id, String name, Integer quantity, String category, String unit, String notes) {
        try {
            if (id == null) {
                return "{\"error\": \"Grocery ID is required\"}";
            }
            
            Optional<GroceryItem> existingItem = groceryService.getGroceryById(id);
            if (existingItem.isEmpty()) {
                return "{\"error\": \"Grocery item not found with ID: " + id + "\"}";
            }
            
            GroceryItem itemToUpdate = existingItem.get();
            
            // Update fields if provided
            if (name != null && !name.trim().isEmpty()) {
                itemToUpdate.setName(name.trim());
            }
            if (quantity != null && quantity > 0) {
                itemToUpdate.setQuantity(quantity);
            }
            if (category != null) {
                itemToUpdate.setCategory(category.trim().isEmpty() ? null : category.trim());
            }
            if (unit != null) {
                itemToUpdate.setUnit(unit.trim().isEmpty() ? null : unit.trim());
            }
            if (notes != null) {
                itemToUpdate.setNotes(notes.trim().isEmpty() ? null : notes.trim());
            }
            
            Optional<GroceryItem> updatedItem = groceryService.updateGroceryItem(id, itemToUpdate);
            return objectMapper.writeValueAsString(updatedItem.get());
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to update grocery item: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Tool: mark_grocery_completed
     * Purpose: Mark a grocery item as completed or not completed
     * 
     * @param id Required grocery item ID
     * @param completed Completion status to set
     * @return JSON string of the updated grocery item
     */
    public String markGroceryCompleted(Long id, Boolean completed) {
        try {
            if (id == null) {
                return "{\"error\": \"Grocery ID is required\"}";
            }
            if (completed == null) {
                return "{\"error\": \"Completion status is required\"}";
            }
            
            Optional<GroceryItem> updatedItem = groceryService.markGroceryCompleted(id, completed);
            if (updatedItem.isPresent()) {
                return objectMapper.writeValueAsString(updatedItem.get());
            } else {
                return "{\"error\": \"Grocery item not found with ID: " + id + "\"}";
            }
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to update grocery completion status: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Tool: delete_grocery
     * Purpose: Delete a grocery item from the list
     * 
     * @param id Required grocery item ID
     * @return JSON string with success/error message
     */
    public String deleteGrocery(Long id) {
        try {
            if (id == null) {
                return "{\"error\": \"Grocery ID is required\"}";
            }
            
            boolean deleted = groceryService.deleteGroceryItem(id);
            if (deleted) {
                return "{\"success\": true, \"message\": \"Grocery item deleted successfully\", \"deletedId\": " + id + "}";
            } else {
                return "{\"error\": \"Grocery item not found with ID: " + id + "\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"Failed to delete grocery item: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Tool: clear_grocery_list
     * Purpose: Clear all grocery items from the list
     * 
     * @return JSON string with success message
     */
    public String clearGroceryList() {
        try {
            int count = groceryService.getGroceryCount();
            groceryService.clearAllGroceries();
            return "{\"success\": true, \"message\": \"All grocery items cleared\", \"deletedCount\": " + count + "}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to clear grocery list: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Tool: get_grocery_stats
     * Purpose: Get statistics about the grocery list
     * 
     * @return JSON string with grocery list statistics
     */
    public String getGroceryStats() {
        try {
            List<GroceryItem> allItems = groceryService.getAllGroceries();
            long completedCount = allItems.stream().mapToLong(item -> item.isCompleted() ? 1 : 0).sum();
            long pendingCount = allItems.size() - completedCount;
            
            return "{" +
                    "\"totalItems\": " + allItems.size() + "," +
                    "\"completedItems\": " + completedCount + "," +
                    "\"pendingItems\": " + pendingCount +
                    "}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to get grocery statistics: " + e.getMessage() + "\"}";
        }
    }
}