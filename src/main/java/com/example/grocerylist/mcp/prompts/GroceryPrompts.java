package com.example.grocerylist.mcp.prompts;

import com.example.grocerylist.model.GroceryItem;
import com.example.grocerylist.service.GroceryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MCP Prompts for grocery list interactions.
 * 
 * Prompts in MCP are pre-defined templates that help users interact with your system
 * more effectively. They provide context, instructions, and examples to guide
 * conversations with AI models or other systems.
 * 
 * Prompts can be:
 * 1. Static templates with placeholders
 * 2. Dynamic prompts that change based on current state
 * 3. Context-aware prompts that include relevant data
 * 4. Instructional prompts that teach users how to use tools
 * 
 * This class demonstrates different types of prompts for:
 * - Getting started with the grocery system
 * - Adding items efficiently  
 * - Managing shopping workflows
 * - Analyzing grocery data
 */
@Component
public class GroceryPrompts {
    
    private final GroceryService groceryService;
    
    @Autowired
    public GroceryPrompts(GroceryService groceryService) {
        this.groceryService = groceryService;
    }
    
    /**
     * Prompt: getting-started
     * Purpose: Helps new users understand how to interact with the grocery system
     * 
     * @return A getting started prompt with examples
     */
    public String getGettingStartedPrompt() {
        int currentItemCount = groceryService.getGroceryCount();
        
        return "# Getting Started with Grocery List Management\n\n" +
               "Welcome to the Grocery List MCP Demo! This system helps you manage your grocery shopping list.\n\n" +
               "## Current Status\n" +
               "You currently have **" + currentItemCount + "** items in your grocery list.\n\n" +
               "## Available Actions\n\n" +
               "### Adding Items\n" +
               "- `add_grocery(\"Milk\", 1, \"Dairy\", \"gallon\", \"Whole milk\")` - Add milk to your list\n" +
               "- `add_grocery(\"Apples\", 6, \"Produce\", \"pieces\", \"Honeycrisp\")` - Add apples\n\n" +
               "### Viewing Items\n" +
               "- `list_groceries()` - See all items\n" +
               "- `list_groceries(category=\"Produce\")` - Filter by category\n" +
               "- `list_groceries(completed=false)` - See pending items\n" +
               "- `list_groceries(search=\"milk\")` - Search for specific items\n\n" +
               "### Managing Items\n" +
               "- `mark_grocery_completed(1, true)` - Mark item as completed\n" +
               "- `update_grocery(1, name=\"Organic Milk\")` - Update item details\n" +
               "- `delete_grocery(1)` - Remove item from list\n\n" +
               "### Getting Information\n" +
               "- `get_grocery_stats()` - View statistics\n" +
               "- Access resources like `grocery://shopping-list` for a formatted shopping list\n\n" +
               "Try starting with `list_groceries()` to see what's already in your list!";
    }
    
    /**
     * Prompt: add-items-efficiently
     * Purpose: Guides users on how to add multiple items efficiently
     * 
     * @return A prompt with tips for batch adding items
     */
    public String getAddItemsEfficientlyPrompt() {
        return "# Adding Items Efficiently to Your Grocery List\n\n" +
               "Here are some tips and examples for quickly adding items to your grocery list:\n\n" +
               "## Quick Add Examples\n\n" +
               "### Basic Items (name and quantity only)\n" +
               "```\n" +
               "add_grocery(\"Bread\", 2)\n" +
               "add_grocery(\"Eggs\", 1)\n" +
               "add_grocery(\"Bananas\", 6)\n" +
               "```\n\n" +
               "### Detailed Items (with category, unit, and notes)\n" +
               "```\n" +
               "add_grocery(\"Ground Beef\", 2, \"Meat\", \"pounds\", \"80/20 lean\")\n" +
               "add_grocery(\"Olive Oil\", 1, \"Pantry\", \"bottle\", \"Extra virgin\")\n" +
               "add_grocery(\"Yogurt\", 4, \"Dairy\", \"containers\", \"Greek, plain\")\n" +
               "```\n\n" +
               "## Common Categories\n" +
               "- **Produce**: Fruits, vegetables, herbs\n" +
               "- **Dairy**: Milk, cheese, yogurt, butter\n" +
               "- **Meat**: Beef, chicken, pork, fish\n" +
               "- **Pantry**: Canned goods, spices, oils, grains\n" +
               "- **Bakery**: Bread, pastries, rolls\n" +
               "- **Frozen**: Frozen vegetables, ice cream, frozen meals\n" +
               "- **Household**: Cleaning supplies, paper products\n\n" +
               "## Pro Tips\n" +
               "1. Use consistent category names to keep your list organized\n" +
               "2. Include units (pounds, gallons, packages) for clarity\n" +
               "3. Add notes for specific brands or preferences\n" +
               "4. Use `list_groceries()` to check your list before shopping";
    }
    
    /**
     * Prompt: shopping-workflow
     * Purpose: Guides users through an efficient shopping workflow
     * 
     * @return A prompt describing the optimal shopping workflow
     */
    public String getShoppingWorkflowPrompt() {
        List<GroceryItem> pendingItems = groceryService.getGroceriesByStatus(false);
        Map<String, Long> categoryBreakdown = pendingItems.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getCategory() != null ? item.getCategory() : "Other",
                        Collectors.counting()
                ));
        
        StringBuilder workflow = new StringBuilder();
        workflow.append("# Efficient Shopping Workflow\n\n");
        workflow.append("Follow this workflow for an organized shopping experience:\n\n");
        
        if (pendingItems.isEmpty()) {
            workflow.append("## 🎉 Your list is complete!\n");
            workflow.append("All items have been marked as completed. Add new items when needed.\n\n");
        } else {
            workflow.append("## Current Shopping Status\n");
            workflow.append("You have **").append(pendingItems.size()).append("** items to buy:\n\n");
            
            for (Map.Entry<String, Long> entry : categoryBreakdown.entrySet()) {
                workflow.append("- **").append(entry.getKey()).append("**: ")
                        .append(entry.getValue()).append(" items\n");
            }
            workflow.append("\n");
        }
        
        workflow.append("## Recommended Shopping Steps\n\n");
        workflow.append("### 1. Review Your List\n");
        workflow.append("```\nlist_groceries(completed=false)\n```\n");
        workflow.append("Get your formatted shopping list:\n");
        workflow.append("```\n# Access resource: grocery://shopping-list\n```\n\n");
        
        workflow.append("### 2. Shop by Category\n");
        workflow.append("Navigate through the store efficiently by category:\n");
        for (String category : categoryBreakdown.keySet()) {
            workflow.append("- Check off **").append(category).append("** items as you collect them\n");
        }
        workflow.append("\n");
        
        workflow.append("### 3. Mark Items as Complete\n");
        workflow.append("As you collect items, mark them as completed:\n");
        workflow.append("```\nmark_grocery_completed(ITEM_ID, true)\n```\n\n");
        
        workflow.append("### 4. Track Progress\n");
        workflow.append("Check your progress:\n");
        workflow.append("```\nget_grocery_stats()\n```\n\n");
        
        workflow.append("### 5. Final Review\n");
        workflow.append("Before leaving the store:\n");
        workflow.append("```\nlist_groceries(completed=false)\n```\n");
        workflow.append("This shows any items you might have missed.\n\n");
        
        workflow.append("## Quick Actions\n");
        workflow.append("- **Forgot an item?** `add_grocery(\"Item Name\", quantity)`\n");
        workflow.append("- **Item not available?** `delete_grocery(ITEM_ID)`\n");
        workflow.append("- **Need different quantity?** `update_grocery(ITEM_ID, quantity=NEW_AMOUNT)`\n");
        
        return workflow.toString();
    }
    
    /**
     * Prompt: analyze-shopping-patterns
     * Purpose: Helps users analyze their shopping patterns and optimize their lists
     * 
     * @return A prompt for analyzing shopping data
     */
    public String getAnalyzeShoppingPatternsPrompt() {
        List<GroceryItem> allItems = groceryService.getAllGroceries();
        
        Map<String, Long> categoryFrequency = allItems.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getCategory() != null ? item.getCategory() : "Uncategorized",
                        Collectors.counting()
                ));
        
        long totalItems = allItems.size();
        long completedItems = allItems.stream().mapToLong(item -> item.isCompleted() ? 1 : 0).sum();
        double completionRate = totalItems > 0 ? (double) completedItems / totalItems * 100 : 0;
        
        return "# Shopping Pattern Analysis\n\n" +
               "Analyze your grocery shopping patterns to optimize your shopping experience.\n\n" +
               "## Current Statistics\n" +
               "- **Total items ever added**: " + totalItems + "\n" +
               "- **Completion rate**: " + String.format("%.1f%%", completionRate) + "\n" +
               "- **Categories used**: " + categoryFrequency.size() + "\n\n" +
               "## Category Distribution\n" +
               categoryFrequency.entrySet().stream()
                       .map(entry -> "- **" + entry.getKey() + "**: " + entry.getValue() + " items")
                       .collect(Collectors.joining("\n")) + "\n\n" +
               "## Analysis Commands\n\n" +
               "### Get Detailed Statistics\n" +
               "```\nget_grocery_stats()\n```\n" +
               "View comprehensive statistics about your grocery list.\n\n" +
               "### View by Category\n" +
               "```\nlist_groceries(category=\"CATEGORY_NAME\")\n```\n" +
               "Analyze items in specific categories.\n\n" +
               "### Export Data for Analysis\n" +
               "```\n# Access resource: grocery://csv-export\n```\n" +
               "Get your data in CSV format for external analysis.\n\n" +
               "### Category Breakdown\n" +
               "```\n# Access resource: grocery://items-by-category\n```\n" +
               "See all items grouped by category.\n\n" +
               "## Optimization Tips\n\n" +
               "1. **Standardize Categories**: Use consistent category names\n" +
               "2. **Track Completion**: Monitor which items you frequently miss\n" +
               "3. **Plan Routes**: Organize shopping by store layout\n" +
               "4. **Batch Similar Items**: Group related purchases\n\n" +
               "## Pattern Questions to Consider\n" +
               "- Which categories do you shop for most frequently?\n" +
               "- Are there items you consistently forget to buy?\n" +
               "- How can you optimize your store route based on categories?\n" +
               "- Which items might benefit from bulk purchasing?";
    }
    
    /**
     * Prompt: troubleshooting
     * Purpose: Helps users troubleshoot common issues
     * 
     * @return A troubleshooting guide prompt
     */
    public String getTroubleshootingPrompt() {
        return "# Troubleshooting Guide\n\n" +
               "Having issues with the grocery list system? Here are solutions to common problems:\n\n" +
               "## Common Issues and Solutions\n\n" +
               "### \"Item not found\" errors\n" +
               "**Problem**: Getting errors when trying to update or delete items\n" +
               "**Solution**: \n" +
               "1. First, list all items to see current IDs: `list_groceries()`\n" +
               "2. Use the correct ID from the list\n" +
               "3. Remember that deleted items cannot be accessed\n\n" +
               "### Cannot add items\n" +
               "**Problem**: add_grocery() is not working\n" +
               "**Solution**: \n" +
               "- Ensure name is not empty: `add_grocery(\"Item Name\", 1)`\n" +
               "- Quantity must be positive: `add_grocery(\"Milk\", 1)` not `add_grocery(\"Milk\", 0)`\n" +
               "- Use proper syntax: `add_grocery(name, quantity, category, unit, notes)`\n\n" +
               "### List appears empty\n" +
               "**Problem**: list_groceries() returns no items\n" +
               "**Solution**: \n" +
               "1. Check if items were accidentally deleted: `get_grocery_stats()`\n" +
               "2. Try adding a test item: `add_grocery(\"Test Item\", 1)`\n" +
               "3. Verify filters - remove category/status filters: `list_groceries()`\n\n" +
               "### Updates not working\n" +
               "**Problem**: update_grocery() not changing items\n" +
               "**Solution**: \n" +
               "- Use correct ID: `update_grocery(1, name=\"New Name\")`\n" +
               "- Provide at least one field to update\n" +
               "- Check that the item exists first: `get_grocery(1)`\n\n" +
               "## Diagnostic Commands\n\n" +
               "### Check System Status\n" +
               "```\nget_grocery_stats()\n```\n" +
               "Shows if the system is working and has data.\n\n" +
               "### List All Items\n" +
               "```\nlist_groceries()\n```\n" +
               "Shows all items with their current IDs.\n\n" +
               "### Test Basic Functionality\n" +
               "```\nadd_grocery(\"Test\", 1)\nlist_groceries()\n```\n" +
               "Verifies that adding and listing works.\n\n" +
               "### Clear and Restart\n" +
               "```\nclear_grocery_list()\nadd_grocery(\"Fresh Start\", 1)\n```\n" +
               "Resets the system if data becomes corrupted.\n\n" +
               "## Getting Help\n\n" +
               "If problems persist:\n" +
               "1. Try the getting started prompt for basic usage\n" +
               "2. Check that all required parameters are provided\n" +
               "3. Verify data types (strings in quotes, numbers without quotes)\n" +
               "4. Review the tool documentation for correct usage patterns\n\n" +
               "## Emergency Reset\n" +
               "If the system is completely unresponsive:\n" +
               "```\nclear_grocery_list()\n```\n" +
               "This will remove all data and allow you to start fresh.";
    }
}