# MCP Implementation Workshop Guide

## 🎯 Workshop Overview

This hands-on workshop teaches developers how to create a **Model Context Protocol (MCP) server** using Spring Boot. Through building a grocery list management system, participants will learn the core concepts of MCP: **Tools**, **Resources**, and **Prompts**.

### Workshop Duration: 2-3 hours
### Difficulty Level: Intermediate
### Prerequisites: Java, Spring Boot basics, REST API knowledge

## 📚 Learning Objectives

By the end of this workshop, participants will:
1. Understand MCP architecture and use cases
2. Implement MCP Tools for actionable operations
3. Create MCP Resources for data access
4. Design MCP Prompts for user guidance
5. Structure and test an MCP server

## 🚀 Workshop Setup

### Step 1: Environment Preparation (15 minutes)

**Required Tools:**
- Java 17+ installed
- Maven 3.6+ installed
- curl or Postman for testing
- Text editor or IDE
- Terminal/Command Prompt

**Verify Setup:**
```bash
java --version     # Should show Java 17+
mvn --version      # Should show Maven 3.6+
curl --version     # For testing endpoints
```

### Step 2: Clone and Start (10 minutes)

```bash
# Clone the repository
git clone <repository-url>
cd MCP-implementation-demo

# Build and run
mvn clean compile
mvn spring-boot:run
```

**Verification:**
```bash
# Test basic functionality
curl http://localhost:8080/api/groceries | jq

# Test MCP server
curl http://localhost:8080/mcp/server/info | jq
```

## 📖 Workshop Modules

### Module 1: Understanding MCP Concepts (30 minutes)

#### 1.1 What is MCP?
- Model Context Protocol overview
- Use cases and benefits
- Architecture patterns

#### 1.2 MCP Components Deep Dive

**Tools** - Actions your system can perform:
```bash
# List available tools
curl http://localhost:8080/mcp/tools | jq

# Execute a tool
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{"name": "list_groceries", "parameters": {}}'
```

**Resources** - Data your system can provide:
```bash
# List available resources
curl http://localhost:8080/mcp/resources | jq

# Access a resource
curl http://localhost:8080/mcp/resources/shopping-list
```

**Prompts** - Guidance for interactions:
```bash
# List available prompts
curl http://localhost:8080/mcp/prompts | jq

# Get a prompt
curl http://localhost:8080/mcp/prompts/getting-started
```

#### Exercise 1.1: Explore the MCP Server (10 minutes)
1. Discover all available tools, resources, and prompts
2. Try executing different tools with various parameters
3. Access different resources and compare their formats
4. Read through different prompts to understand their purposes

### Module 2: MCP Tools Implementation (45 minutes)

#### 2.1 Code Walkthrough: GroceryTools.java

**Key Learning Points:**
- Tool method signatures and parameter handling
- Input validation and error responses
- JSON serialization patterns
- Integration with business logic

#### 2.2 Tool Design Principles

1. **Single Responsibility**: Each tool does one thing well
2. **Parameter Validation**: Always validate inputs
3. **Consistent Returns**: Use JSON for structured responses
4. **Error Handling**: Provide meaningful error messages

#### Exercise 2.1: Add New Tools (15 minutes)
Create a new tool in GroceryTools.java:

```java
public String searchGroceriesByCategory(String category) {
    // Implementation here
}
```

1. Add parameter validation
2. Implement the search logic
3. Return JSON response
4. Test your new tool

#### Exercise 2.2: Tool Testing (15 minutes)

Test your tools comprehensively:

```bash
# Test adding items
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{
    "name": "add_grocery",
    "parameters": {
      "name": "Organic Eggs",
      "quantity": 12,
      "category": "Dairy",
      "unit": "pieces",
      "notes": "Free range"
    }
  }'

# Test searching
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{
    "name": "list_groceries",
    "parameters": {"search": "egg"}
  }'

# Test updating
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{
    "name": "update_grocery",
    "parameters": {"id": 1, "quantity": 2}
  }'

# Test completion
curl -X POST http://localhost:8080/mcp/tools/execute \
  -H "Content-Type: application/json" \
  -d '{
    "name": "mark_grocery_completed",
    "parameters": {"id": 1, "completed": true}
  }'
```

### Module 3: MCP Resources Implementation (30 minutes)

#### 3.1 Code Walkthrough: GroceryResources.java

**Key Learning Points:**
- Resource URI patterns
- Multiple format support (JSON, CSV, Text)
- Data transformation and aggregation
- MIME type handling

#### 3.2 Resource Design Principles

1. **Read-Only**: Resources should not modify data
2. **Multiple Formats**: Provide data in different formats
3. **Clear URIs**: Use descriptive resource identifiers
4. **Efficient Access**: Optimize for common use cases

#### Exercise 3.1: Create New Resources (15 minutes)

Add a new resource method:

```java
public String getWeeklyMealPlanResource() {
    // Create a meal plan based on grocery items
    // Return formatted text
}
```

1. Implement meal planning logic
2. Format as readable text
3. Add to McpServerController
4. Test the new resource

#### Exercise 3.2: Resource Formats (10 minutes)

Test different resource formats:

```bash
# JSON resources
curl http://localhost:8080/mcp/resources/all-items | jq
curl http://localhost:8080/mcp/resources/statistics | jq

# Text resources
curl http://localhost:8080/mcp/resources/shopping-list

# CSV resources
curl http://localhost:8080/mcp/resources/csv-export | head -5
```

### Module 4: MCP Prompts Implementation (30 minutes)

#### 4.1 Code Walkthrough: GroceryPrompts.java

**Key Learning Points:**
- Dynamic prompt generation
- Context-aware content
- Workflow guidance patterns
- User onboarding strategies

#### 4.2 Prompt Design Principles

1. **Contextual**: Use current system state
2. **Actionable**: Provide specific examples
3. **Progressive**: Match user expertise levels
4. **Helpful**: Solve real user problems

#### Exercise 4.1: Create Interactive Prompts (15 minutes)

Add a new prompt method:

```java
public String getMealPlanningPrompt() {
    // Generate a prompt that helps users plan meals
    // based on their current grocery list
}
```

1. Analyze current grocery items
2. Suggest meal combinations
3. Provide shopping recommendations
4. Include step-by-step instructions

#### Exercise 4.2: Prompt Testing (10 minutes)

Test different prompts and analyze their effectiveness:

```bash
# Get contextual help
curl http://localhost:8080/mcp/prompts/getting-started | head -20

# Get workflow guidance
curl http://localhost:8080/mcp/prompts/shopping-workflow | head -30

# Get troubleshooting help
curl http://localhost:8080/mcp/prompts/troubleshooting | head -25
```

### Module 5: MCP Server Structure (20 minutes)

#### 5.1 Code Walkthrough: McpServerController.java

**Key Learning Points:**
- Endpoint organization patterns
- Request/response handling
- Error management
- Discovery mechanisms

#### 5.2 Server Design Principles

1. **Discoverability**: Provide metadata endpoints
2. **Consistency**: Use standard response formats
3. **Extensibility**: Design for easy additions
4. **Documentation**: Include clear descriptions

#### Exercise 5.1: Server Enhancement (15 minutes)

Add new functionality to the MCP server:

1. Add versioning to endpoints
2. Implement request logging
3. Add rate limiting
4. Create health checks

### Module 6: Testing and Validation (30 minutes)

#### 6.1 Testing Strategy

**Unit Tests**: Test individual components
**Integration Tests**: Test endpoint functionality
**MCP Compliance**: Validate protocol adherence

#### Exercise 6.1: Create Test Suite (20 minutes)

Run existing tests:
```bash
mvn test
```

Create additional tests:

1. Test tool parameter validation
2. Test resource format consistency
3. Test prompt dynamic content
4. Test error scenarios

#### Exercise 6.2: Manual Testing Scenarios (10 minutes)

**Scenario 1: New User Onboarding**
1. Get server info
2. Read getting-started prompt
3. List initial groceries
4. Add first item
5. View updated shopping list

**Scenario 2: Shopping Workflow**
1. Get shopping workflow prompt
2. List pending items
3. Mark items as completed
4. Check statistics
5. Clear completed items

**Scenario 3: Data Analysis**
1. Get shopping patterns prompt
2. Export data as CSV
3. View statistics
4. Analyze category breakdown
5. Optimize shopping list

## 🎉 Workshop Wrap-up (15 minutes)

### Key Takeaways

1. **MCP Architecture**: Tools, Resources, Prompts
2. **Implementation Patterns**: Validation, error handling, responses
3. **Testing Strategies**: Unit, integration, manual testing
4. **Best Practices**: Design principles and patterns

### Next Steps

1. **Extend the Application**: Add new features
2. **Add Persistence**: Replace in-memory storage
3. **Create Clients**: Build tools that use your MCP server
4. **Explore Advanced MCP**: Streaming, subscriptions
5. **Real-world Applications**: Apply to your projects

### Resources

- [MCP Specification](https://modelcontextprotocol.io)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Example Code Repository](./README.md)

## 🔧 Troubleshooting

### Common Issues

**Application won't start:**
- Check Java version (17+)
- Verify Maven installation
- Check port 8080 availability

**Tests failing:**
- Run `mvn clean compile` first
- Check application startup logs
- Verify test dependencies

**MCP endpoints not working:**
- Confirm application is running
- Check endpoint URLs
- Verify JSON request format

### Getting Help

1. Check the troubleshooting prompt: `GET /mcp/prompts/troubleshooting`
2. Review application logs
3. Use the getting-started prompt for guidance
4. Test basic functionality first

## 📝 Workshop Feedback

Please provide feedback on:
- Content clarity and pace
- Exercise difficulty
- Technical setup issues
- Suggestions for improvement

Thank you for participating in the MCP Implementation Workshop! 🚀