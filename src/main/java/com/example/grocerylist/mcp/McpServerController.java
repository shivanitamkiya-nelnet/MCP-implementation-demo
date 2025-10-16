package com.example.grocerylist.mcp;

import com.example.grocerylist.mcp.prompts.GroceryPrompts;
import com.example.grocerylist.mcp.resources.GroceryResources;
import com.example.grocerylist.mcp.tools.GroceryTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP Server Controller that exposes Model Context Protocol endpoints.
 * 
 * This controller demonstrates how to structure an MCP server by providing
 * three main categories of endpoints:
 * 
 * 1. **Tools** (/mcp/tools/*) - For executing actions
 * 2. **Resources** (/mcp/resources/*) - For accessing data
 * 3. **Prompts** (/mcp/prompts/*) - For getting interaction guidance
 * 
 * This structure allows external systems (like AI models, CLI tools, or other
 * applications) to discover and interact with your application's capabilities
 * in a standardized way.
 */
@RestController
@RequestMapping("/mcp")
@CrossOrigin(origins = "*")
public class McpServerController {
    
    private final GroceryTools groceryTools;
    private final GroceryResources groceryResources;
    private final GroceryPrompts groceryPrompts;
    
    @Autowired
    public McpServerController(GroceryTools groceryTools, 
                              GroceryResources groceryResources,
                              GroceryPrompts groceryPrompts) {
        this.groceryTools = groceryTools;
        this.groceryResources = groceryResources;
        this.groceryPrompts = groceryPrompts;
    }
    
    // =============================================================================
    // MCP SERVER DISCOVERY AND METADATA
    // =============================================================================
    
    /**
     * MCP Server capabilities and metadata endpoint.
     * This endpoint helps clients discover what this MCP server can do.
     */
    @GetMapping("/server/info")
    public ResponseEntity<Map<String, Object>> getServerInfo() {
        Map<String, Object> serverInfo = new HashMap<>();
        serverInfo.put("name", "Grocery List MCP Server");
        serverInfo.put("version", "1.0.0");
        serverInfo.put("description", "Model Context Protocol server for grocery list management");
        serverInfo.put("protocol_version", "2024-11-05");
        
        // Capabilities
        Map<String, Object> capabilities = new HashMap<>();
        capabilities.put("tools", true);
        capabilities.put("resources", true);
        capabilities.put("prompts", true);
        serverInfo.put("capabilities", capabilities);
        
        // Available endpoints
        Map<String, Object> endpoints = new HashMap<>();
        endpoints.put("tools", "/mcp/tools");
        endpoints.put("resources", "/mcp/resources");
        endpoints.put("prompts", "/mcp/prompts");
        serverInfo.put("endpoints", endpoints);
        
        return ResponseEntity.ok(serverInfo);
    }
    
    // =============================================================================
    // TOOLS ENDPOINTS - For performing actions
    // =============================================================================
    
    /**
     * List all available MCP tools with their descriptions and parameters.
     */
    @GetMapping("/tools")
    public ResponseEntity<Map<String, Object>> listTools() {
        Map<String, Object> toolsInfo = new HashMap<>();
        
        // Tool definitions with their schemas
        Map<String, Object> tools = new HashMap<>();
        
        tools.put("list_groceries", Map.of(
            "description", "List grocery items, optionally filtered by category, completion status, or search term",
            "parameters", Map.of(
                "category", "Optional string - filter by category",
                "completed", "Optional boolean - filter by completion status", 
                "search", "Optional string - search term for item names/notes"
            )
        ));
        
        tools.put("add_grocery", Map.of(
            "description", "Add a new grocery item to the list",
            "parameters", Map.of(
                "name", "Required string - name of the grocery item",
                "quantity", "Required integer - quantity needed",
                "category", "Optional string - item category",
                "unit", "Optional string - unit of measurement",
                "notes", "Optional string - additional notes"
            )
        ));
        
        tools.put("get_grocery", Map.of(
            "description", "Get a specific grocery item by ID",
            "parameters", Map.of(
                "id", "Required long - grocery item ID"
            )
        ));
        
        tools.put("update_grocery", Map.of(
            "description", "Update an existing grocery item",
            "parameters", Map.of(
                "id", "Required long - grocery item ID",
                "name", "Optional string - new name",
                "quantity", "Optional integer - new quantity",
                "category", "Optional string - new category",
                "unit", "Optional string - new unit",
                "notes", "Optional string - new notes"
            )
        ));
        
        tools.put("mark_grocery_completed", Map.of(
            "description", "Mark a grocery item as completed or not completed",
            "parameters", Map.of(
                "id", "Required long - grocery item ID",
                "completed", "Required boolean - completion status"
            )
        ));
        
        tools.put("delete_grocery", Map.of(
            "description", "Delete a grocery item from the list",
            "parameters", Map.of(
                "id", "Required long - grocery item ID"
            )
        ));
        
        tools.put("clear_grocery_list", Map.of(
            "description", "Clear all grocery items from the list",
            "parameters", Map.of()
        ));
        
        tools.put("get_grocery_stats", Map.of(
            "description", "Get statistics about the grocery list",
            "parameters", Map.of()
        ));
        
        toolsInfo.put("tools", tools);
        toolsInfo.put("count", tools.size());
        
        return ResponseEntity.ok(toolsInfo);
    }
    
    /**
     * Execute MCP tools through HTTP POST requests.
     */
    @PostMapping("/tools/execute")
    public ResponseEntity<Map<String, Object>> executeTool(@RequestBody Map<String, Object> request) {
        String toolName = (String) request.get("name");
        Map<String, Object> parameters = (Map<String, Object>) request.get("parameters");
        
        if (parameters == null) {
            parameters = new HashMap<>();
        }
        
        String result;
        
        try {
            switch (toolName) {
                case "list_groceries":
                    result = groceryTools.listGroceries(
                        (String) parameters.get("category"),
                        (Boolean) parameters.get("completed"),
                        (String) parameters.get("search")
                    );
                    break;
                    
                case "add_grocery":
                    result = groceryTools.addGrocery(
                        (String) parameters.get("name"),
                        (Integer) parameters.get("quantity"),
                        (String) parameters.get("category"),
                        (String) parameters.get("unit"),
                        (String) parameters.get("notes")
                    );
                    break;
                    
                case "get_grocery":
                    Object idObj = parameters.get("id");
                    Long id = idObj instanceof Integer ? ((Integer) idObj).longValue() : (Long) idObj;
                    result = groceryTools.getGrocery(id);
                    break;
                    
                case "update_grocery":
                    Object updateIdObj = parameters.get("id");
                    Long updateId = updateIdObj instanceof Integer ? ((Integer) updateIdObj).longValue() : (Long) updateIdObj;
                    result = groceryTools.updateGrocery(
                        updateId,
                        (String) parameters.get("name"),
                        (Integer) parameters.get("quantity"),
                        (String) parameters.get("category"),
                        (String) parameters.get("unit"),
                        (String) parameters.get("notes")
                    );
                    break;
                    
                case "mark_grocery_completed":
                    Object markIdObj = parameters.get("id");
                    Long markId = markIdObj instanceof Integer ? ((Integer) markIdObj).longValue() : (Long) markIdObj;
                    result = groceryTools.markGroceryCompleted(
                        markId,
                        (Boolean) parameters.get("completed")
                    );
                    break;
                    
                case "delete_grocery":
                    Object deleteIdObj = parameters.get("id");
                    Long deleteId = deleteIdObj instanceof Integer ? ((Integer) deleteIdObj).longValue() : (Long) deleteIdObj;
                    result = groceryTools.deleteGrocery(deleteId);
                    break;
                    
                case "clear_grocery_list":
                    result = groceryTools.clearGroceryList();
                    break;
                    
                case "get_grocery_stats":
                    result = groceryTools.getGroceryStats();
                    break;
                    
                default:
                    return ResponseEntity.badRequest().body(Map.of(
                        "error", "Unknown tool: " + toolName,
                        "available_tools", "Use GET /mcp/tools to see available tools"
                    ));
            }
            
            return ResponseEntity.ok(Map.of(
                "tool", toolName,
                "result", result,
                "success", true
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "error", "Tool execution failed: " + e.getMessage(),
                "tool", toolName,
                "success", false
            ));
        }
    }
    
    // =============================================================================
    // RESOURCES ENDPOINTS - For accessing data
    // =============================================================================
    
    /**
     * List all available MCP resources.
     */
    @GetMapping("/resources")
    public ResponseEntity<Map<String, Object>> listResources() {
        Map<String, Object> resourcesInfo = new HashMap<>();
        
        Map<String, Object> resources = new HashMap<>();
        
        resources.put("grocery://all-items", Map.of(
            "description", "All grocery items in JSON format",
            "mimeType", "application/json"
        ));
        
        resources.put("grocery://items-by-category", Map.of(
            "description", "Grocery items grouped by category",
            "mimeType", "application/json"
        ));
        
        resources.put("grocery://completed-items", Map.of(
            "description", "Only completed grocery items",
            "mimeType", "application/json"
        ));
        
        resources.put("grocery://pending-items", Map.of(
            "description", "Only pending grocery items",
            "mimeType", "application/json"
        ));
        
        resources.put("grocery://shopping-list", Map.of(
            "description", "Formatted shopping list for printing",
            "mimeType", "text/plain"
        ));
        
        resources.put("grocery://statistics", Map.of(
            "description", "Detailed statistics about the grocery list",
            "mimeType", "application/json"
        ));
        
        resources.put("grocery://categories", Map.of(
            "description", "List of all categories in use",
            "mimeType", "application/json"
        ));
        
        resources.put("grocery://csv-export", Map.of(
            "description", "All grocery data in CSV format",
            "mimeType", "text/csv"
        ));
        
        resourcesInfo.put("resources", resources);
        resourcesInfo.put("count", resources.size());
        
        return ResponseEntity.ok(resourcesInfo);
    }
    
    /**
     * Access a specific MCP resource by URI.
     */
    @GetMapping("/resources/{resourceUri}")
    public ResponseEntity<String> getResource(@PathVariable String resourceUri) {
        String fullUri = "grocery://" + resourceUri;
        String content;
        String mimeType;
        
        try {
            switch (fullUri) {
                case "grocery://all-items":
                    content = groceryResources.getAllItemsResource();
                    mimeType = "application/json";
                    break;
                    
                case "grocery://items-by-category":
                    content = groceryResources.getItemsByCategoryResource();
                    mimeType = "application/json";
                    break;
                    
                case "grocery://completed-items":
                    content = groceryResources.getCompletedItemsResource();
                    mimeType = "application/json";
                    break;
                    
                case "grocery://pending-items":
                    content = groceryResources.getPendingItemsResource();
                    mimeType = "application/json";
                    break;
                    
                case "grocery://shopping-list":
                    content = groceryResources.getShoppingListResource();
                    mimeType = "text/plain";
                    break;
                    
                case "grocery://statistics":
                    content = groceryResources.getStatisticsResource();
                    mimeType = "application/json";
                    break;
                    
                case "grocery://categories":
                    content = groceryResources.getCategoriesResource();
                    mimeType = "application/json";
                    break;
                    
                case "grocery://csv-export":
                    content = groceryResources.getCsvExportResource();
                    mimeType = "text/csv";
                    break;
                    
                default:
                    return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok()
                    .header("Content-Type", mimeType)
                    .body(content);
                    
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .header("Content-Type", "application/json")
                    .body("{\"error\": \"Failed to access resource: " + e.getMessage() + "\"}");
        }
    }
    
    // =============================================================================
    // PROMPTS ENDPOINTS - For getting interaction guidance
    // =============================================================================
    
    /**
     * List all available MCP prompts.
     */
    @GetMapping("/prompts")
    public ResponseEntity<Map<String, Object>> listPrompts() {
        Map<String, Object> promptsInfo = new HashMap<>();
        
        Map<String, Object> prompts = new HashMap<>();
        
        prompts.put("getting-started", Map.of(
            "description", "Help new users get started with the grocery system",
            "arguments", Map.of()
        ));
        
        prompts.put("add-items-efficiently", Map.of(
            "description", "Guide users on adding multiple items efficiently",
            "arguments", Map.of()
        ));
        
        prompts.put("shopping-workflow", Map.of(
            "description", "Recommend an efficient shopping workflow",
            "arguments", Map.of()
        ));
        
        prompts.put("analyze-shopping-patterns", Map.of(
            "description", "Help users analyze their shopping patterns",
            "arguments", Map.of()
        ));
        
        prompts.put("troubleshooting", Map.of(
            "description", "Help users troubleshoot common issues",
            "arguments", Map.of()
        ));
        
        promptsInfo.put("prompts", prompts);
        promptsInfo.put("count", prompts.size());
        
        return ResponseEntity.ok(promptsInfo);
    }
    
    /**
     * Get a specific MCP prompt by name.
     */
    @GetMapping("/prompts/{promptName}")
    public ResponseEntity<Map<String, Object>> getPrompt(@PathVariable String promptName) {
        String content;
        
        try {
            switch (promptName) {
                case "getting-started":
                    content = groceryPrompts.getGettingStartedPrompt();
                    break;
                    
                case "add-items-efficiently":
                    content = groceryPrompts.getAddItemsEfficientlyPrompt();
                    break;
                    
                case "shopping-workflow":
                    content = groceryPrompts.getShoppingWorkflowPrompt();
                    break;
                    
                case "analyze-shopping-patterns":
                    content = groceryPrompts.getAnalyzeShoppingPatternsPrompt();
                    break;
                    
                case "troubleshooting":
                    content = groceryPrompts.getTroubleshootingPrompt();
                    break;
                    
                default:
                    return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(Map.of(
                "name", promptName,
                "content", content
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to get prompt: " + e.getMessage()
            ));
        }
    }
}