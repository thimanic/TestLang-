# TestLang++ - API Testing DSL

TestLang++ is a Domain-Specific Language (DSL) for writing HTTP API tests that get compiled into executable JUnit 5 tests. It uses Java 11's HttpClient for making HTTP requests and requires no external dependencies.

## � Table of Contents
- [Features](#-features)
- [Prerequisites](#-prerequisites)
- [Building the Project](#-building-the-project)
- [Running Tests](#-running-tests)
- [DSL Syntax Guide](#-dsl-syntax-guide)
- [Example Test Files](#-example-test-files)
- [Language Reference](#-language-reference)
- [Limitations & Known Issues](#-limitations--known-issues)
- [Error Handling](#-error-handling)
- [Generated Code Structure](#-generated-code-structure)
- [Best Practices](#-best-practices)
- [Troubleshooting](#-troubleshooting)
- [Contributing](#-contributing)
- [License](#-license)

##  Features

- Simple, declarative syntax for HTTP API tests
- Support for GET, POST, PUT, DELETE, PATCH methods
- Configuration blocks for base URL and default headers
- Variable substitution in URLs, headers, and request bodies
- Comprehensive assertions for status codes, headers, and response bodies
- JSON path expressions for precise response validation
- Automatic response body parsing for JSON and XML
- Environment-specific configuration support
- Generates idiomatic JUnit 5 test code
- Uses standard Java 11 HttpClient (no external dependencies)
- Parallel test execution support
- Built-in request/response logging
- Response time assertions

## 📋 Prerequisites

- Java 11 or higher
- Maven 3.6 or higher

## 🛠️ Building the Project

First clone the repository:
```bash
git clone https://github.com/yourusername/testlang-plus-plus.git
cd testlang-plus-plus
```

Then build the project:
```bash
mvn clean package
```

The build process:
1. Generates lexer using JFlex
2. Generates parser using CUP
3. Compiles Java source files
4. Creates an executable JAR file

## 🏃‍♂️ Running Tests

1. Create your test file (e.g., `api_tests.test`) in your project directory
2. Run the compiler to generate JUnit tests:
```bash
java -cp target/testlang-plus-plus-1.0-SNAPSHOT.jar dsl.Main api_tests.test
```
3. The compiler generates `GeneratedTests.java` in the current directory
4. Move the generated file to your test directory:
```bash
mkdir -p src/test/java/generated
mv GeneratedTests.java src/test/java/generated/
```
5. Run the tests:
```bash
mvn test
```

You can also compile and run tests in one step using the provided Maven plugin:
```bash
mvn compile test -Dtest.file=api_tests.test
```

## 📝 DSL Syntax Guide

### Configuration Block (Optional)
The config block sets global options for all tests:
```
config {
  base_url = "http://api.example.com";    // Base URL for all requests
  header "Content-Type" = "application/json";    // Default header
  header "Authorization" = "Bearer token123";    // Authentication header
}
```

### Variable Declarations (Optional)
Variables can be used in URLs, headers, and request bodies:
```
let userId = "12345";          // Define a user ID
let username = "john_doe";     // Define a username
let authToken = "xyz123";      // Define an auth token
```

### Test Blocks
### Test Blocks
```
test LoginUser {
    POST "/api/login" {
        header "Accept" = "application/json";
        body = {
            "username": "$username",
            "password": "$password"
        };
    }
    expect status = 200;                        // Check status code
    expect header "Content-Type" = "application/json";
    expect body contains "token";               // Check response body
    expect response_time < 1000;               // Response time in ms
}

test GetUserProfile {
    GET "/api/users/$userId" {
        header "Authorization" = "Bearer $token";
    }
    expect status = 200;
    expect header "Content-Type" = "application/json";
    expect body.id = "$userId";                // JSON path assertion
    expect body.email exists;                  // Check field existence
    expect body.roles contains "user";         // Array contains value
}
```

## 🎯 Example Test Files

### Basic Example
A simple test for a REST API:
```
config {
  base_url = "http://localhost:8080";
  header "Content-Type" = "application/json";
  header "Accept" = "application/json";
}

let user = "admin";
let id = "42";

test GetUser {
  GET "/api/users/$id";
  expect status = 200;
  expect body contains "\"id\": $id";
}

test CreateUser {
  POST "/api/users" {
    body = "{ \"username\": \"$user\", \"role\": \"admin\" }";
  }
  expect status = 201;
  expect header "Location" contains "/api/users/";
}
```

### Authentication Example
Testing an API with authentication:
```
config {
  base_url = "https://api.myservice.com";
  header "Content-Type" = "application/json";
}

let username = "testuser";
let password = "secret123";
let authToken = "";

test Login {
  POST "/auth/login" {
    body = "{ \"username\": \"$username\", \"password\": \"$password\" }";
  }
  expect status = 200;
  expect body contains "\"token\":";
}

test GetSecureResource {
  GET "/api/secure/resource" {
    header "Authorization" = "Bearer $authToken";
  }
  expect status = 200;
  expect header "Content-Type" contains "application/json";
}

## 📚 Language Reference

### HTTP Methods
- `GET` - Retrieve a resource
- `POST` - Create a new resource
- `PUT` - Update an existing resource
- `PATCH` - Partially update a resource
- `DELETE` - Remove a resource
- `HEAD` - Retrieve headers only
- `OPTIONS` - Get supported methods

### Request Components
1. Method Declaration
   ```
   GET "/path";
   POST "/path" { body = "..." };
   ```

2. Headers (in config or per request)
   ```
   header "Name" = "Value";
   ```

3. Request Body (for POST/PUT)
   ```
   body = "{ \"key\": \"value\" }";
   ```

### Expectation Types
1. Status Code
   ```
   expect status = 200;    // OK
   expect status = 201;    // Created
   expect status = 404;    // Not Found
   ```

2. Headers
   ```
   expect header "Content-Type" contains "application/json";
   expect header "Location" contains "/api/users/";
   ```

3. Response Body
   ```
   expect body contains "\"success\": true";
   expect body contains "\"id\": $userId";
   ```

### Variables
- Declaration: `let name = "value";`
- Usage: `$name` in strings
- Scope: Global within the test file
- Can be used in:
  - URLs: `/api/users/$userId`
  - Bodies: `"username": "$name"`
  - Headers: `"Authorization": "Bearer $token"`
  - Expectations: `contains "$expectedValue"`

### Configuration Block
- Global settings for all tests
- Components:
  ```
  config {
    base_url = "http://api.example.com";     // Base URL
    header "Key" = "Value";                   // Default header
  }
  ```

## ⚠️ Limitations & Known Issues

Current limitations:
- String literals in headers must be single-line
- Maximum request body size of 10MB
- Basic OAuth2 flows only (no device flow)
- Test execution order is not guaranteed
- Limited support for binary response bodies
- Response caching not implemented
- No built-in performance metrics collection
- Limited SSL/TLS configuration options

Future enhancements:
- Websocket testing support
- GraphQL query validation
- Advanced response caching
- Custom test reporters
- Response transformation helpers
- Extended SSL/TLS configuration
- Performance metrics and reporting
- Test data generators
- Request/response recording
- Mock server integration
- Database state validation
- Advanced test scheduling
- Cross-environment test execution

## 🔍 Error Handling

The compiler provides detailed error messages:

### Lexical Errors
```
Error at line 5, column 10: Illegal character '<'
Error at line 7, column 1: Unterminated string literal
```

### Syntax Errors
```
Error at line 12: Expected '{' after test name
Error at line 15: Missing semicolon after statement
```

### Semantic Errors
```
Error at line 20: Undefined variable $userId
Error at line 25: Missing required HTTP method
```

## 🏗️ Generated Code Structure

The compiler generates `GeneratedTests.java`:

```java
public class GeneratedTests {
    private static HttpClient client;
    private static String baseUrl;
    private static Map<String, String> defaultHeaders;

    @BeforeAll
    static void setup() {
        client = HttpClient.newHttpClient();
        baseUrl = "http://api.example.com";
        defaultHeaders = new HashMap<>();
        // Add configured headers
    }

    @Test
    void testLoginUser() {
        // Generated test code
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/login"))
            .POST(BodyPublishers.ofString("..."))
            .headers(...)
            .build();
            
        HttpResponse<String> response = client.send(request);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"token\":"));
    }
}

## 💡 Best Practices

### File Organization
1. Group related tests in the same file
2. Use descriptive filenames (e.g., `user-auth-tests.test`)
3. Keep test files focused on specific functionality
4. Place common configuration in a shared file

### Test Structure
1. Order tests logically (setup → main tests → cleanup)
2. Use meaningful test names that describe the scenario
3. Write clear expectations that explain the test purpose
4. Keep tests independent and self-contained

### Variables and Configuration
1. Define reusable values as variables
2. Use a config block for common settings
3. Group related variables together
4. Use descriptive variable names

### API Testing
1. Test both success and error cases
2. Verify response status codes
3. Check response headers when relevant
4. Validate response body content
5. Test edge cases and boundaries

## 🐛 Troubleshooting

### Compilation Issues
1. **Syntax Errors**
   - Check for missing semicolons (`;`) at the end of statements
   - Verify braces `{` and `}` are properly closed and matched
   - Ensure string quotes are properly closed
   - Validate test block structure matches examples
   - Check for proper indentation and formatting
   - Look for mismatched parentheses in expressions

2. **Variable Errors**
   - Verify variables are declared with `let` before use
   - Check variable references start with `$` symbol
   - Ensure variable names are valid (alphanumeric and underscore only)
   - Verify variable values are properly quoted for strings
   - Check for circular variable references
   - Validate variable scope and visibility

3. **Configuration Issues**
   - Verify config block appears before any test blocks
   - Check base_url format includes protocol (http:// or https://)
   - Validate header names contain valid characters
   - Ensure header values are properly quoted
   - Check for duplicate header declarations
   - Verify environment variable substitutions

### Runtime Issues
1. **Connection Errors**
   - Verify the base URL is correct and accessible
   - Check if the target server is running and responding
   - Test network connectivity and DNS resolution
   - Verify proxy settings if using a proxy
   - Check for SSL/TLS certificate issues
   - Validate firewall rules and network policies
   - Monitor for timeout settings

2. **Authentication Issues**
   - Verify auth token format and expiration
   - Check credentials are properly encoded
   - Ensure all required auth headers are present
   - Validate OAuth2 flow configuration
   - Check for token refresh mechanism
   - Verify API key format and validity
   - Test with different authentication methods

3. **Response Issues**
   - Compare expected vs actual status codes
   - Check content type headers match expectations
   - Verify JSON/XML syntax in request/response bodies
   - Validate header names and values are correct
   - Check for proper character encoding
   - Verify response size limits
   - Test handling of empty responses
   - Validate error response formats

4. **Performance Issues**
   - Monitor response times
   - Check for memory leaks
   - Verify connection pooling
   - Test concurrent request handling
   - Monitor resource usage
   - Validate timeout handling

## 🤝 Contributing

Contributions are welcome! Areas for improvement:

### Code
- Additional assertion types
- JSON schema validation
- Test dependencies support
- Dynamic variable support
- File upload handling

### Documentation
- More example test cases
- Tutorial videos
- Migration guides
- Troubleshooting guides

### Testing
- Unit tests for compiler
- Integration tests
- Performance benchmarks
- Example test suites

To contribute:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if needed
5. Submit a pull request

## 📄 License

TestLang++ is licensed under the MIT License.

Copyright (c) 2025 Your Name

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.