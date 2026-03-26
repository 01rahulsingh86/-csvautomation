# 🚀 CSV-Driven API Testing Framework

A production-grade, enterprise-ready API testing framework that uses CSV for flow control and JSON for payloads. Perfect for teams that want simplicity, maintainability, and AI-readiness.

## ✨ Key Features

- 📋 **CSV-Driven Test Flows** - Easy to read and modify by non-technical users
- 🎯 **Dynamic Data Generation** - UUID, timestamps, random numbers, emails
- 🔗 **Smart Context Chaining** - Automatic variable extraction and passing between steps
- 🧪 **Powerful Assertions** - Status codes, field validation, regex matching
- 🔄 **Retry Logic** - Configurable retry attempts with exponential backoff
- 📊 **Beautiful HTML Reports** - Collapsible request/response views with modern UI
- ⚡ **High Performance** - Parallel execution support, optimized HTTP client
- 🤖 **AI-Ready** - Clean architecture perfect for AI agent integration

## 🏗️ Architecture

```
CSV (Flow Control) → JSON (Payloads) → Java Engine → HTML Reports → AI Layer
```

## 📁 Project Structure

```
csvautomation/
├── pom.xml                           # Maven dependencies
├── src/main/java/com/testautomation/framework/
│   ├── Main.java                     # Entry point
│   ├── engine/
│   │   └── TestExecutor.java        # Core execution engine
│   ├── model/
│   │   ├── TestStep.java           # Test step model
│   │   └── StepResult.java         # Execution result model
│   ├── parser/
│   │   └── CsvParser.java          # CSV parsing logic
│   ├── report/
│   │   └── HtmlReportGenerator.java # HTML report generator
│   └── util/
│       ├── AssertionEngine.java    # Assertion validation
│       ├── ContextManager.java     # Variable context management
│       ├── DynamicValueResolver.java # Dynamic value generation
│       ├── PayloadOverrideEngine.java # JSON payload overrides
│       └── VariableResolver.java  # Variable substitution
├── src/main/resources/
│   ├── flows/
│   │   └── flow_checkout.csv       # Sample test flow
│   ├── payloads/
│   │   ├── login.json              # Sample payloads
│   │   ├── add_to_cart.json
│   │   ├── create_order.json
│   │   └── update_order.json
│   └── reports/                    # Generated HTML reports
└── README.md
```

## 🚀 Quick Start

### Prerequisites

- Java 11 or higher
- Maven 3.6 or higher

### Installation

1. **Clone/Download the project**
   ```bash
   # If you have this in a git repository
   git clone <repository-url>
   cd csvautomation
   ```

2. **Build the project**
   ```bash
   mvn clean compile
   ```

3. **Run the tests**
   ```bash
   # With default base URL (reqres.in)
   mvn exec:java -Dexec.mainClass="com.testautomation.framework.Main"
   
   # With custom base URL
   mvn exec:java -Dexec.mainClass="com.testautomation.framework.Main" -Dbase.url="https://your-api.com"
   ```

### Your First Test Run

The framework comes with a sample e-commerce checkout flow that demonstrates all features:

```bash
mvn exec:java -Dexec.mainClass="com.testautomation.framework.Main"
```

This will:
- Execute the checkout flow from `flow_checkout.csv`
- Generate a beautiful HTML report in `src/main/resources/reports/`
- Show execution summary in console

## 📋 CSV Format Explained

### Column Structure

| Column | Description | Example |
|--------|-------------|---------|
| `step` | Execution order | `1` |
| `api_name` | Logical name for the API | `login` |
| `method` | HTTP method | `POST` |
| `url` | API endpoint | `/api/auth/login` |
| `headers` | Request headers | `Authorization:Bearer {{token}}` |
| `body_file` | JSON payload file | `payloads/login.json` |
| `overrides` | Runtime JSON overrides | `user.email={{randomEmail()}}` |
| `extract` | Variable extraction | `token:$.data.token` |
| `assertions` | Validation rules | `status:200;response.token:not_null` |
| `depends_on` | Step dependencies | `login` |
| `retry` | Retry attempts | `3` |
| `condition` | Execution condition | `{{token}} != null` |

### Sample CSV Row

```csv
1,login,POST,/api/auth/login,,payloads/login.json,,"token:$.data.token","status:200;response.data.token:not_null",,3,
```

## 🎯 Dynamic Functions

The framework supports powerful dynamic value generation:

### Available Functions

| Function | Description | Example |
|----------|-------------|---------|
| `{{uuid()}}` | Generate UUID | `{{uuid()}}` → `550e8400-e29b-41d4-a716-446655440000` |
| `{{timestamp()}}` | Current timestamp | `{{timestamp()}}` → `1640995200000` |
| `{{date(format)}}` | Formatted date | `{{date(yyyy-MM-dd)}}` → `2024-01-01` |
| `{{randomInt(min,max)}}` | Random integer | `{{randomInt(1000,9999)}}` → `4231` |
| `{{randomString(length)}}` | Random string | `{{randomString(10)}}` → `aB3xY9zP2k` |
| `{{randomEmail()}}` | Random email | `{{randomEmail()}}` → `test123@gmail.com` |

### Usage Examples

```csv
# In overrides column
order.id={{uuid()}}
user.createdAt={{timestamp()}}
order.number={{randomInt(10000,99999)}}
session.id={{randomString(20)}}
contact.email={{randomEmail()}}
invoice.date={{date(yyyy-MM-dd)}}
```

## 🔗 Variable Substitution

### Context Variables

Variables extracted from one step are available in subsequent steps:

```csv
# Step 1: Extract token
1,login,POST,/login,,payloads/login.json,,"token:$.data.token","status:200",,,

# Step 2: Use token
2,getProfile,GET,/profile,"Authorization:Bearer {{token}}",,,"userId:$.data.id","status:200","login",,
```

### Payload Variables

Use variables directly in JSON payloads:

```json
{
  "user": {
    "id": "{{userId}}",
    "email": "{{userEmail}}",
    "sessionId": "{{uuid()}}"
  }
}
```

## 🧪 Assertions

### Supported Assertion Types

| Type | Syntax | Description |
|------|--------|-------------|
| **Status Code** | `status:200` | Validate HTTP status |
| **Not Null** | `response.field:not_null` | Field must exist and not be null |
| **Contains** | `response.field:contains:value` | Field contains specific text |
| **Regex** | `response.field:regex:^[A-Z]+$` | Field matches regex pattern |
| **Exact Match** | `response.field:exact_value` | Field equals exact value |

### Assertion Examples

```csv
# Multiple assertions separated by semicolon
"status:200;response.data.token:not_null;response.user.email:contains:@"

# Complex validation
"status:201;response.order.id:regex:^ORD-[0-9]+$;response.total:>0"
```

## 🔄 Payload Overrides

Dynamically modify JSON payloads at runtime:

### Override Syntax

```csv
# Format: json.path=value
order.productId={{productId}}
user.email={{randomEmail()}}
order.items[0].quantity=5
order.metadata.createdAt={{timestamp()}}
```

### Real Example

**Base JSON** (`create_order.json`):
```json
{
  "order": {
    "productId": "",
    "userId": "",
    "sessionId": ""
  }
}
```

**CSV Override**:
```csv
"order.productId={{productId}};order.userId={{userId}};order.sessionId={{uuid()}}"
```

**Result**:
```json
{
  "order": {
    "productId": "PROD-123",
    "userId": "USER-456", 
    "sessionId": "550e8400-e29b-41d4-a716-446655440000"
  }
}
```

## 📊 HTML Reports

The framework generates beautiful, interactive HTML reports with:

- ✨ **Modern UI** - Clean, responsive design
- 📱 **Mobile Friendly** - Works on all devices
- 🔍 **Collapsible Sections** - Expand/collapse request details
- 🎨 **Color Coding** - Green for success, red for failures
- 📈 **Execution Metrics** - Timing, status codes, assertions
- 🔍 **Search & Filter** - Find specific steps quickly
- 📋 **Copy JSON** - Easy debugging with formatted code

### Report Features

- **Summary Dashboard** - Pass/fail statistics
- **Step-by-Step Details** - Complete request/response information
- **Assertion Results** - Detailed validation feedback
- **Timing Information** - Performance metrics
- **Error Messages** - Clear failure descriptions

## ⚙️ Configuration

### System Properties

| Property | Default | Description |
|----------|---------|-------------|
| `base.url` | `https://reqres.in` | Base URL for API calls |
| `report.path` | `src/main/resources/reports/` | HTML report location |

### Running with Custom Configuration

```bash
mvn exec:java -Dexec.mainClass="com.testautomation.framework.Main" \
  -Dbase.url="https://your-api.com" \
  -Dreport.path="/custom/reports/"
```

## 🛠️ Advanced Usage

### Conditional Execution

Skip steps based on conditions:

```csv
8,cleanup,DELETE,/data/{{sessionId}},"Authorization:Bearer {{token}}",,,,"status:200","createOrder",,"{{cleanupEnabled}} == true"
```

### Retry Logic

Configure automatic retries:

```csv
3,createOrder,POST,/orders,"Authorization:Bearer {{token}}",payloads/order.json,,"orderId:$.data.id","status:201","getProducts",3,
```

### Header Management

Per-step header configuration:

```csv
# No auth for login
1,login,POST,/login,,payloads/login.json,,,"status:200",,,

# Bearer token for protected endpoints
2,getProfile,GET,/profile,"Authorization:Bearer {{token}}",,,,"status:200","login",,

# Multiple headers
3,updateProfile,PUT,/profile,"Authorization:Bearer {{token}};Content-Type:application/json;x-client:web",payloads/profile.json,,,"status:200","login",,
```

## 🤖 AI Integration Ready

The clean architecture makes this framework perfect for AI agent integration:

### Planner Agent
```python
# AI generates CSV automatically
def generate_test_flow(user_story):
    # Generate CSV steps based on requirements
    return csv_content
```

### Debug Agent  
```python
# AI analyzes failures and suggests fixes
def debug_failure(step_result):
    # Analyze error and provide recommendations
    return fix_suggestions
```

### Data Agent
```python
# AI generates test data
def generate_test_data(schema):
    # Create realistic test data
    return test_payloads
```

## 🔧 Customization

### Adding New Dynamic Functions

1. Open `DynamicValueResolver.java`
2. Add new pattern and resolver method
3. Update documentation

### Adding New Assertion Types

1. Open `AssertionEngine.java`
2. Extend `validateSingleAssertion()` method
3. Add validation logic

### Custom Report Templates

1. Modify `HtmlReportGenerator.java`
2. Update CSS styles and HTML structure
3. Add new sections or metrics

## 📝 Best Practices

### CSV Design
- ✅ Keep CSV clean and readable
- ✅ Use meaningful API names
- ✅ Add proper dependencies
- ✅ Include comprehensive assertions
- ❌ Don't put large JSON in CSV
- ❌ Don't add complex logic to CSV

### Payload Management
- ✅ Keep payloads in separate JSON files
- ✅ Use overrides for dynamic values
- ✅ Maintain consistent structure
- ❌ Don't duplicate payloads
- ❌ Don't hardcode test data

### Context Management
- ✅ Use descriptive variable names
- ✅ Extract only necessary data
- ✅ Plan variable dependencies
- ❌ Don't extract sensitive data
- ❌ Don't create variable name conflicts

## 🐛 Troubleshooting

### Common Issues

**CSV Parsing Errors**
- Check column headers match exactly
- Ensure proper escaping of special characters
- Verify no extra commas in fields

**Variable Resolution**
- Verify variable names match extraction
- Check dependency order in CSV
- Ensure context is properly maintained

**Assertion Failures**
- Validate JSON paths are correct
- Check expected value formats
- Verify response structure

**Connection Issues**
- Check base URL configuration
- Verify network connectivity
- Ensure API endpoints are accessible

### Debug Mode

Enable detailed logging by modifying logback configuration or adding debug prints to the executor.

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Make your changes
4. Add tests if applicable
5. Submit pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For issues and questions:
1. Check this README
2. Review sample files
3. Examine error messages in HTML reports
4. Check console output for detailed execution logs

---

## 🎉 You're Ready!

You now have a production-ready, enterprise-grade API testing framework that's:

- 🚀 **Powerful** - Handles complex scenarios with ease
- 📋 **Simple** - CSV-driven for maximum accessibility  
- 🔗 **Smart** - Automatic context management
- 📊 **Beautiful** - Modern HTML reports
- 🤖 **AI-Ready** - Perfect for automation and intelligence

**Start building amazing test flows!** 🎯
