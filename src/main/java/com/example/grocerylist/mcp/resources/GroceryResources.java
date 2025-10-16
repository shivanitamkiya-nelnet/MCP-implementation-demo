package com.example.grocerylist.mcp.resources;

import com.example.grocerylist.model.GroceryItem;
import com.example.grocerylist.service.GroceryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MCP Resources for grocery list data access.
 * 
 * Resources in MCP represent data that can be read by external systems.
 * Unlike tools (which perform actions), resources are primarily for data consumption.
 * They provide structured access to your application's data in various formats.
 * 
 * Each resource has:
 * - A URI (unique identifier)
 * - A name (human-readable identifier)  
 * - A description (what data it provides)
 * - A mime type (format of the data)
 * - Content (the actual data)
 * 
 * This class demonstrates different types of resources:
 * 1. Complete data dumps (all grocery items)
 * 2. Categorized data views (items by category)
 * 3. Status-based views (completed vs pending)
 * 4. Aggregated data (statistics and summaries)
 */
@Component
public class GroceryResources {
    
    private final GroceryService groceryService;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public GroceryResources(GroceryService groceryService, ObjectMapper objectMapper) {
        this.groceryService = groceryService;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Resource: grocery://all-items
     * Purpose: Provides access to all grocery items in JSON format
     * 
     * @return JSON string containing all grocery items
     */
    public String getAllItemsResource() {
        try {
            List<GroceryItem> allItems = groceryService.getAllGroceries();
            return objectMapper.writeValueAsString(allItems);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to serialize grocery items: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Resource: grocery://items-by-category
     * Purpose: Provides grocery items grouped by category
     * 
     * @return JSON string with items grouped by category
     */
    public String getItemsByCategoryResource() {
        try {
            List<GroceryItem> allItems = groceryService.getAllGroceries();
            Map<String, List<GroceryItem>> itemsByCategory = allItems.stream()
                    .collect(Collectors.groupingBy(
                            item -> item.getCategory() != null ? item.getCategory() : "Uncategorized"
                    ));
            
            return objectMapper.writeValueAsString(itemsByCategory);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to group items by category: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Resource: grocery://completed-items
     * Purpose: Provides access to only completed grocery items
     * 
     * @return JSON string containing completed grocery items
     */
    public String getCompletedItemsResource() {
        try {
            List<GroceryItem> completedItems = groceryService.getGroceriesByStatus(true);
            return objectMapper.writeValueAsString(completedItems);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to serialize completed items: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Resource: grocery://pending-items  
     * Purpose: Provides access to only pending (not completed) grocery items
     * 
     * @return JSON string containing pending grocery items
     */
    public String getPendingItemsResource() {
        try {
            List<GroceryItem> pendingItems = groceryService.getGroceriesByStatus(false);
            return objectMapper.writeValueAsString(pendingItems);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to serialize pending items: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Resource: grocery://shopping-list
     * Purpose: Provides a formatted shopping list view (simplified format)
     * 
     * @return Plain text shopping list format
     */
    public String getShoppingListResource() {
        try {
            List<GroceryItem> pendingItems = groceryService.getGroceriesByStatus(false);
            
            if (pendingItems.isEmpty()) {
                return "Shopping List\n==============\n\nNo items to buy! 🎉";
            }
            
            StringBuilder shoppingList = new StringBuilder();
            shoppingList.append("Shopping List\n");
            shoppingList.append("=============\n\n");
            
            // Group by category for better organization
            Map<String, List<GroceryItem>> itemsByCategory = pendingItems.stream()
                    .collect(Collectors.groupingBy(
                            item -> item.getCategory() != null ? item.getCategory() : "Other"
                    ));
            
            for (Map.Entry<String, List<GroceryItem>> entry : itemsByCategory.entrySet()) {
                shoppingList.append(entry.getKey()).append(":\n");
                for (GroceryItem item : entry.getValue()) {
                    shoppingList.append("  - ")
                               .append(item.getName())
                               .append(" (")
                               .append(item.getQuantity());
                    if (item.getUnit() != null) {
                        shoppingList.append(" ").append(item.getUnit());
                    }
                    shoppingList.append(")");
                    if (item.getNotes() != null && !item.getNotes().trim().isEmpty()) {
                        shoppingList.append(" - ").append(item.getNotes());
                    }
                    shoppingList.append("\n");
                }
                shoppingList.append("\n");
            }
            
            return shoppingList.toString();
        } catch (Exception e) {
            return "Shopping List\n=============\n\nError generating shopping list: " + e.getMessage();
        }
    }
    
    /**
     * Resource: grocery://statistics
     * Purpose: Provides statistical information about the grocery list
     * 
     * @return JSON string with detailed statistics
     */
    public String getStatisticsResource() {
        try {
            List<GroceryItem> allItems = groceryService.getAllGroceries();
            
            // Basic counts
            int totalItems = allItems.size();
            long completedCount = allItems.stream().mapToLong(item -> item.isCompleted() ? 1 : 0).sum();
            long pendingCount = totalItems - completedCount;
            
            // Category breakdown
            Map<String, Long> categoryBreakdown = allItems.stream()
                    .collect(Collectors.groupingBy(
                            item -> item.getCategory() != null ? item.getCategory() : "Uncategorized",
                            Collectors.counting()
                    ));
            
            // Completion percentage
            double completionPercentage = totalItems > 0 ? (double) completedCount / totalItems * 100 : 0;
            
            Map<String, Object> statistics = Map.of(
                    "totalItems", totalItems,
                    "completedItems", completedCount,
                    "pendingItems", pendingCount,
                    "completionPercentage", Math.round(completionPercentage * 100.0) / 100.0,
                    "categoryBreakdown", categoryBreakdown,
                    "lastUpdated", java.time.LocalDateTime.now().toString()
            );
            
            return objectMapper.writeValueAsString(statistics);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to generate statistics: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Resource: grocery://categories
     * Purpose: Provides a list of all unique categories in use
     * 
     * @return JSON array of category names
     */
    public String getCategoriesResource() {
        try {
            List<GroceryItem> allItems = groceryService.getAllGroceries();
            List<String> categories = allItems.stream()
                    .map(item -> item.getCategory() != null ? item.getCategory() : "Uncategorized")
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());
            
            return objectMapper.writeValueAsString(categories);
        } catch (JsonProcessingException e) {
            return "{\"error\": \"Failed to get categories: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * Resource: grocery://csv-export
     * Purpose: Provides grocery data in CSV format for export
     * 
     * @return CSV formatted string of all grocery items
     */
    public String getCsvExportResource() {
        try {
            List<GroceryItem> allItems = groceryService.getAllGroceries();
            
            StringBuilder csv = new StringBuilder();
            csv.append("ID,Name,Category,Quantity,Unit,Notes,Completed,Created At,Updated At\n");
            
            for (GroceryItem item : allItems) {
                csv.append(csvEscape(item.getId().toString())).append(",")
                   .append(csvEscape(item.getName())).append(",")
                   .append(csvEscape(item.getCategory())).append(",")
                   .append(csvEscape(item.getQuantity().toString())).append(",")
                   .append(csvEscape(item.getUnit())).append(",")
                   .append(csvEscape(item.getNotes())).append(",")
                   .append(item.isCompleted()).append(",")
                   .append(csvEscape(item.getCreatedAt().toString())).append(",")
                   .append(csvEscape(item.getUpdatedAt().toString())).append("\n");
            }
            
            return csv.toString();
        } catch (Exception e) {
            return "Error,Error,Error,Error,Error,Error,Error,Error,Error\n" +
                   "\"Failed to export CSV: " + e.getMessage() + "\",,,,,,,\n";
        }
    }
    
    /**
     * Helper method to escape CSV values
     */
    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        
        // If the value contains comma, quote, or newline, wrap it in quotes and escape internal quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        
        return value;
    }
}