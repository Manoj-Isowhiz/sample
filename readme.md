# Todo REST API

A fully functional **To-Do List REST API** built with Spring Boot, backed by an H2 in-memory database, and documented with Swagger/OpenAPI.

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+

### Run the application

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

---

## 📖 API Documentation

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | **Swagger UI** — interactive API explorer |
| http://localhost:8080/api-docs | OpenAPI JSON spec |
| http://localhost:8080/h2-console | H2 database console (JDBC URL: `jdbc:h2:mem:tododb`) |

---

## 🔗 Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/todos` | Get all todos (optional `?completed=true/false` filter) |
| `GET` | `/api/todos/{id}` | Get a single todo by ID |
| `POST` | `/api/todos` | Create a new todo |
| `PUT` | `/api/todos/{id}` | Update an existing todo |
| `PUT` | `/api/todos/{id}/complete` | Mark a todo as complete |
| `DELETE` | `/api/todos/{id}` | Delete a todo |

### Example: Create a todo

```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title": "Buy groceries", "description": "Milk, eggs, bread"}'
```

### Example: Get all pending todos

```bash
curl http://localhost:8080/api/todos?completed=false
```

### Example: Mark a todo complete

```bash
curl -X PUT http://localhost:8080/api/todos/1/complete
```

---

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/example/todoapp/
│   │   ├── TodoApplication.java          # Entry point
│   │   ├── config/
│   │   │   ├── OpenApiConfig.java        # Swagger/OpenAPI configuration
│   │   │   └── DataInitializer.java      # Sample data seeder
│   │   ├── controller/
│   │   │   └── TodoController.java       # REST endpoints
│   │   ├── service/
│   │   │   └── TodoService.java          # Business logic
│   │   ├── repository/
│   │   │   └── TodoRepository.java       # Spring Data JPA repository
│   │   ├── entity/
│   │   │   └── Todo.java                 # JPA entity
│   │   ├── dto/
│   │   │   ├── TodoRequestDTO.java       # Request payload
│   │   │   └── TodoResponseDTO.java      # Response payload
│   │   └── exception/
│   │       ├── GlobalExceptionHandler.java
│   │       ├── ResourceNotFoundException.java
│   │       ├── BadRequestException.java
│   │       └── ErrorResponse.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/example/todoapp/
        ├── TodoApplicationTests.java     # Context load smoke test
        ├── service/TodoServiceTest.java  # Service unit tests (Mockito)
        └── controller/TodoControllerTest.java  # Controller tests (MockMvc)
```

---

## 🛠️ Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.2.5 | Application framework |
| Spring Data JPA | (managed) | Database access |
| H2 Database | (managed) | In-memory database |
| SpringDoc OpenAPI | 2.5.0 | Swagger UI & API docs |
| Lombok | (managed) | Boilerplate reduction |
| JUnit 5 + Mockito | (managed) | Testing |

---

## ✅ Running Tests

```bash
mvn test
```

---

## 📝 Sample Todo JSON

```json
{
  "id": 1,
  "title": "Buy groceries",
  "description": "Milk, eggs, bread, and coffee",
  "completed": false,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "completedAt": null
}
```
