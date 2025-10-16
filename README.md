# MCP Implementation Demo - Grocery List Management

A comprehensive workshop demonstrating how to create a **Model Context Protocol (MCP) server** using Spring Boot. This project teaches developers the core concepts of MCP through a practical grocery list management application.

## 🎯 Workshop Objectives

By completing this workshop, you will understand:

1. **MCP Core Concepts**: Tools, Resources, and Prompts
2. **MCP Server Architecture**: How to structure an MCP-compliant server
3. **Tool Implementation**: Creating actionable functions for external systems
4. **Resource Management**: Exposing data through standardized endpoints
5. **Prompt Engineering**: Providing contextual guidance for interactions

## 🏗️ Architecture Overview

### Spring Boot Application Layer
- **REST API**: Standard HTTP endpoints for grocery management
- **Service Layer**: Business logic and in-memory data storage
- **Model Layer**: Data structures and validation

### MCP Server Layer
- **Tools**: Functions that perform actions (CRUD operations)
- **Resources**: Data access endpoints (various formats and views)
- **Prompts**: Interactive guidance and workflow templates

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Basic understanding of Spring Boot

### Running the Application

1. **Clone and Navigate**
   ```bash
   git clone <repository-url>
   cd MCP-implementation-demo
   ```

2. **Build and Run**
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

3. **Verify Setup**
   ```bash
   curl http://localhost:8080/api/groceries | jq
   ```

The application starts with sample data (Milk, Bread, Apples) to demonstrate functionality.

## 📚 MCP Concepts Explained

### 1. MCP Tools 🔧

**What they are**: Functions that external systems can call to perform actions.

**Available Tools**:
- `list_groceries` - Retrieve items (with filtering options)
- `add_grocery` - Create new grocery items
- `update_grocery` - Modify existing items
- `delete_grocery` - Remove items
- `mark_grocery_completed` - Update completion status
- `get_grocery_stats` - Retrieve list statistics

**Example Usage**:
```bash
# List all groceries
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{"name": "list_groceries", "parameters": {}}'

# Add a new item
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{
    "name": "add_grocery",
    "parameters": {
      "name": "Bananas",
      "quantity": 6,
      "category": "Produce",
      "unit": "pieces"
    }
  }'
```

### 2. MCP Resources 📊

**What they are**: Data endpoints that provide read-only access to information in various formats.

**Available Resources**:
- `grocery://all-items` - Complete dataset (JSON)
- `grocery://shopping-list` - Formatted shopping list (Text)
- `grocery://statistics` - Analytics and metrics (JSON)
- `grocery://csv-export` - Data export format (CSV)

**Example Usage**:
```bash
# Get formatted shopping list
curl http://localhost:8080/mcp/resources/shopping-list

# Get statistics
curl http://localhost:8080/mcp/resources/statistics | jq

# Export as CSV
curl http://localhost:8080/mcp/resources/csv-export
```

### 3. MCP Prompts 💬

**What they are**: Interactive templates that guide users through workflows and provide contextual help.

**Available Prompts**:
- `getting-started` - New user onboarding
- `shopping-workflow` - Efficient shopping process
- `add-items-efficiently` - Batch operation guidance
- `troubleshooting` - Problem-solving guide

**Example Usage**:
```bash
# Get getting started guide
curl http://localhost:8080/mcp/prompts/getting-started

# Get shopping workflow
curl http://localhost:8080/mcp/prompts/shopping-workflow
```

## 🔍 Exploring the Implementation

### 1. Examine the MCP Tools (`src/main/java/com/example/grocerylist/mcp/tools/`)

The `GroceryTools` class demonstrates:
- Parameter validation and error handling
- JSON serialization of responses
- Integration with business logic services
- Consistent API patterns

**Key Learning Points**:
- Tools should be atomic operations
- Always validate inputs and provide meaningful error messages
- Return structured data (JSON) for consistency
- Keep tools focused on single responsibilities

### 2. Study the MCP Resources (`src/main/java/com/example/grocerylist/mcp/resources/`)

The `GroceryResources` class shows:
- Multiple data format support (JSON, CSV, Text)
- Data transformation and aggregation
- URI-based resource addressing
- Different views of the same underlying data

**Key Learning Points**:
- Resources should be read-only
- Provide multiple formats for different use cases
- Use clear, descriptive URI schemes
- Include both raw data and processed views

### 3. Analyze the MCP Prompts (`src/main/java/com/example/grocerylist/mcp/prompts/`)

The `GroceryPrompts` class demonstrates:
- Dynamic content generation based on current state
- Workflow guidance and best practices
- Troubleshooting and help content
- User onboarding experiences

**Key Learning Points**:
- Prompts should be contextual and helpful
- Include examples and step-by-step instructions
- Provide different prompts for different user levels
- Update content based on current system state

## 🧪 Testing the MCP Server

### 1. Discover Server Capabilities
```bash
curl http://localhost:8080/mcp/server/info | jq
```

### 2. List Available Tools
```bash
curl http://localhost:8080/mcp/tools | jq
```

### 3. Execute Tool Operations
```bash
# Add items
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{"name": "add_grocery", "parameters": {"name": "Eggs", "quantity": 12, "unit": "pieces"}}'

# List pending items
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{"name": "list_groceries", "parameters": {"completed": false}}'

# Mark item completed
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{"name": "mark_grocery_completed", "parameters": {"id": 1, "completed": true}}'
```

### 4. Access Resources
```bash
# View all resources
curl http://localhost:8080/mcp/resources | jq

# Get formatted shopping list
curl http://localhost:8080/mcp/resources/shopping-list

# Get detailed statistics
curl http://localhost:8080/mcp/resources/statistics | jq
```

### 5. Use Prompts for Guidance
```bash
# Get help for new users
curl http://localhost:8080/mcp/prompts/getting-started

# Learn efficient workflows
curl http://localhost:8080/mcp/prompts/shopping-workflow
```

## 📖 Workshop Exercises

### Exercise 1: Understanding MCP Tools
1. Use the `list_groceries` tool to see current items
2. Add 3 new grocery items using `add_grocery`
3. Update one item's quantity using `update_grocery`
4. Mark one item as completed using `mark_grocery_completed`
5. Get statistics using `get_grocery_stats`

### Exercise 2: Exploring MCP Resources
1. Compare the output of `grocery://all-items` vs `grocery://pending-items`
2. Generate a shopping list using `grocery://shopping-list`
3. Analyze the data structure in `grocery://items-by-category`
4. Export data using `grocery://csv-export`

### Exercise 3: Learning with MCP Prompts
1. Read the `getting-started` prompt
2. Follow the `shopping-workflow` prompt step by step
3. Use the `troubleshooting` prompt to solve a simulated problem

### Exercise 4: Building New MCP Components
Try extending the system:
1. Add a new tool for bulk operations
2. Create a new resource for weekly meal planning
3. Design a prompt for meal planning workflow

## 🔧 Development Notes

### Project Structure
```
src/main/java/com/example/grocerylist/
├── GroceryListApplication.java          # Main Spring Boot application
├── controller/
│   └── GroceryController.java           # REST API endpoints
├── service/
│   └── GroceryService.java              # Business logic
├── model/
│   └── GroceryItem.java                 # Data model
└── mcp/
    ├── McpServerController.java         # MCP endpoint controller
    ├── tools/
    │   └── GroceryTools.java            # MCP Tools implementation
    ├── resources/
    │   └── GroceryResources.java        # MCP Resources implementation
    └── prompts/
        └── GroceryPrompts.java          # MCP Prompts implementation
```

### Key Dependencies
- **Spring Boot Web**: REST API framework
- **Spring Boot Actuator**: Health checks and monitoring
- **Jackson**: JSON serialization
- **Bean Validation**: Input validation

### Configuration
- Server runs on port 8080
- CORS enabled for development
- In-memory storage (no database required)
- Actuator endpoints exposed at `/actuator`

## 🎓 Learning Outcomes

After completing this workshop, you should be able to:

1. **Explain MCP Architecture**: Understand the roles of Tools, Resources, and Prompts
2. **Implement MCP Tools**: Create actionable functions with proper validation and error handling
3. **Design MCP Resources**: Expose data in multiple formats with clear URI schemes
4. **Create MCP Prompts**: Provide contextual guidance and workflow assistance
5. **Structure MCP Servers**: Organize code for maintainability and extensibility
6. **Test MCP Endpoints**: Validate functionality through HTTP requests
7. **Apply MCP Patterns**: Use these concepts in your own applications

## 🚀 Next Steps

1. **Extend the Application**: Add features like categories, tags, or due dates
2. **Add Persistence**: Replace in-memory storage with a database
3. **Create a Client**: Build a CLI tool or web interface that uses the MCP server
4. **Explore Advanced MCP**: Look into streaming, subscriptions, and real-time updates
5. **Integration**: Connect this MCP server to AI models or other external systems

## 📞 Support

If you encounter issues during the workshop:

1. Check the troubleshooting prompt: `GET /mcp/prompts/troubleshooting`
2. Verify server status: `GET /mcp/server/info`
3. Review application logs for error details
4. Test basic functionality with the provided curl examples

Happy learning! 🎉