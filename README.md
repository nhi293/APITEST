# API Tester — Desktop API Testing Application

A **Postman-inspired** desktop application for testing REST APIs with **AI-based error analysis**, built with JavaFX and Spring Boot.

---

## ✨ Features

- 🔄 **Send HTTP Requests** — GET, POST, PUT, DELETE with custom headers & body
- 📋 **Formatted JSON Responses** — syntax-highlighted, pretty-printed response viewer
- 📜 **Request History** — automatically saved and searchable request log
- 📁 **Collections** — organize requests into named groups for reuse
- 🤖 **AI Error Analysis** — intelligent rule-based diagnosis of API errors with actionable suggestions
- 🔐 **JWT Authentication** — secure user sessions with token-based auth
- 📊 **Execution Statistics** — response time, status codes, and headers at a glance
- 🌑 **Dark Theme UI** — sleek Postman-style dark interface built with JavaFX

---

## 🏗️ Architecture

Maven multi-module project:

```
APITest/
├── be/          → Spring Boot 3.2 backend (REST API, JWT security, H2 database)
├── fe/          → JavaFX 21 frontend (FXML, dark theme CSS)
├── pom.xml      → Parent POM
└── README.md
```

### Backend Layers

```
Controller → Service → Repository → H2 Database
     ↕            ↕
   DTOs      Security (JWT)
     ↕
  Mappers
```

### Key Modules

| Module | Description |
|--------|-------------|
| `be/` | Spring Boot 3.2 REST API with H2 database, JWT security, and AI analysis engine |
| `fe/` | JavaFX 21 desktop UI with FXML views, CSS dark theme, and HTTP client integration |

---

## 📋 Prerequisites

- **Java 17+** (JDK, not JRE)
- **Maven 3.8+**
- **Git**

Verify your setup:

```bash
java -version    # Should show 17+
mvn -version     # Should show 3.8+
```

---

## 🚀 Quick Start

### 1. Clone the repository

```bash
git clone <repo-url>
cd APITest
```

### 2. Build the project

```bash
mvn clean install
```

### 3. Run the backend

```bash
cd be
mvn spring-boot:run
```

Backend starts at **http://localhost:8080**

### 4. Run the frontend (in a new terminal)

```bash
cd fe
mvn javafx:run
```

---

## 🔑 Default Credentials (Development)

| Field    | Value              |
|----------|--------------------|
| Username | `admin`            |
| Password | `admin123`         |
| Email    | `admin@apitester.com` |

> **Note:** These credentials are seeded automatically when running in dev mode with H2.

---

## 🗄️ H2 Database Console

Access the embedded database at runtime:

| Setting   | Value                    |
|-----------|--------------------------|
| URL       | http://localhost:8080/h2-console |
| JDBC URL  | `jdbc:h2:mem:apitesterdb`|
| Username  | `sa`                     |
| Password  | *(empty)*                |

---

## 📡 API Endpoints

### Authentication

| Method | Endpoint             | Description        | Auth Required |
|--------|----------------------|--------------------|:-------------:|
| POST   | `/api/auth/login`    | User login         | ❌            |
| POST   | `/api/auth/register` | User registration  | ❌            |

### Request Execution

| Method | Endpoint             | Description              | Auth Required |
|--------|----------------------|--------------------------|:-------------:|
| POST   | `/api/request/send`  | Execute an API request   | ✅            |

### History

| Method | Endpoint                    | Description           | Auth Required |
|--------|-----------------------------|-----------------------|:-------------:|
| GET    | `/api/history?userId=`      | Get request history   | ✅            |
| DELETE | `/api/history/{id}`         | Delete history entry  | ✅            |
| DELETE | `/api/history/clear?userId=`| Clear all history     | ✅            |

### Collections

| Method | Endpoint                                  | Description           | Auth Required |
|--------|-------------------------------------------|-----------------------|:-------------:|
| GET    | `/api/collections?userId=`                | List collections      | ✅            |
| POST   | `/api/collections`                        | Create collection     | ✅            |
| PUT    | `/api/collections/{id}`                   | Update collection     | ✅            |
| DELETE | `/api/collections/{id}`                   | Delete collection     | ✅            |
| GET    | `/api/collections/{id}/requests`          | List saved requests   | ✅            |
| POST   | `/api/collections/{id}/requests`          | Save request          | ✅            |
| DELETE | `/api/collections/{cId}/requests/{rId}`   | Delete saved request  | ✅            |

### AI Analysis

| Method | Endpoint            | Description           | Auth Required |
|--------|---------------------|-----------------------|:-------------:|
| POST   | `/api/ai/analyze`   | Analyze API response  | ✅            |

---

## ⌨️ Keyboard Shortcuts

| Shortcut       | Action         |
|----------------|----------------|
| `Ctrl + Enter` | Send request   |
| `Ctrl + S`     | Save request   |

---

## 🛠️ Tech Stack

| Layer      | Technology           |
|------------|----------------------|
| Language   | Java 17              |
| Backend    | Spring Boot 3.2.x    |
| Frontend   | JavaFX 21            |
| Security   | Spring Security + JWT|
| Database   | H2 (in-memory)       |
| Testing    | JUnit 5, Mockito     |
| Build      | Maven                |

---

## 📁 Project Structure

```
APITest/
├── be/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/apitester/
│       │   │   ├── ApiTesterApplication.java
│       │   │   ├── config/
│       │   │   │   └── SecurityConfig.java
│       │   │   ├── controller/
│       │   │   │   ├── AuthController.java
│       │   │   │   ├── RequestController.java
│       │   │   │   ├── HistoryController.java
│       │   │   │   ├── CollectionController.java
│       │   │   │   └── AiAnalysisController.java
│       │   │   ├── dto/
│       │   │   │   ├── request/
│       │   │   │   │   ├── LoginRequest.java
│       │   │   │   │   ├── RegisterRequest.java
│       │   │   │   │   ├── SendRequestDto.java
│       │   │   │   │   └── CreateCollectionRequest.java
│       │   │   │   └── response/
│       │   │   │       ├── ApiResponse.java
│       │   │   │       ├── AuthResponse.java
│       │   │   │       ├── RequestExecutionResponse.java
│       │   │   │       ├── HistoryResponse.java
│       │   │   │       ├── CollectionResponse.java
│       │   │   │       └── AiAnalysisResponse.java
│       │   │   ├── entity/
│       │   │   │   ├── User.java
│       │   │   │   ├── RequestHistory.java
│       │   │   │   ├── ApiCollection.java
│       │   │   │   └── SavedRequest.java
│       │   │   ├── exception/
│       │   │   │   ├── GlobalExceptionHandler.java
│       │   │   │   ├── HttpRequestException.java
│       │   │   │   ├── ResourceNotFoundException.java
│       │   │   │   └── ValidationException.java
│       │   │   ├── mapper/
│       │   │   │   ├── UserMapper.java
│       │   │   │   ├── RequestHistoryMapper.java
│       │   │   │   ├── CollectionMapper.java
│       │   │   │   └── SavedRequestMapper.java
│       │   │   ├── repository/
│       │   │   │   ├── UserRepository.java
│       │   │   │   ├── RequestHistoryRepository.java
│       │   │   │   ├── CollectionRepository.java
│       │   │   │   └── SavedRequestRepository.java
│       │   │   ├── security/
│       │   │   │   ├── JwtAuthenticationFilter.java
│       │   │   │   ├── JwtService.java
│       │   │   │   └── CustomUserDetailsService.java
│       │   │   └── service/
│       │   │       ├── AuthService.java
│       │   │       ├── RequestExecutorService.java
│       │   │       ├── AIAnalysisService.java
│       │   │       ├── CollectionService.java
│       │   │       ├── HistoryService.java
│       │   │       ├── analysis/
│       │   │       │   ├── AnalysisStrategy.java
│       │   │       │   └── RuleBasedAnalysisStrategy.java
│       │   │       └── impl/
│       │   │           ├── AuthServiceImpl.java
│       │   │           ├── CollectionServiceImpl.java
│       │   │           └── HistoryServiceImpl.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── data.sql
│       └── test/
│           └── java/com/apitester/
│               ├── ApiTesterApplicationTest.java
│               └── service/
│                   ├── AuthServiceTest.java
│                   ├── RequestExecutorServiceTest.java
│                   ├── AIAnalysisServiceTest.java
│                   └── CollectionServiceTest.java
├── fe/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/apitester/fe/
│           │   ├── FxApplication.java
│           │   ├── controller/
│           │   ├── model/
│           │   └── service/
│           └── resources/
│               ├── fxml/
│               └── css/
│                   └── dark-theme.css
├── pom.xml
└── README.md
```

---

## 🧪 Running Tests

### Run all unit tests

```bash
mvn test
```

### Run all tests including integration

```bash
mvn test -Dgroups="integration"
```

### Run a specific test class

```bash
mvn test -Dtest=AuthServiceTest
```

### Generate test coverage report

```bash
mvn test jacoco:report
# Report at: be/target/site/jacoco/index.html
```

---

## 🔧 Configuration

Key settings in `be/src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:apitesterdb
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true

jwt:
  secret: your-256-bit-secret-key-here
  expiration: 86400000  # 24 hours
```

---

## 📝 License

MIT

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request
