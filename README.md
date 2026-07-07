# Cafe Settings - Plugin-Style Architecture

## 📋 Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Plugin Architecture Explained](#plugin-architecture-explained)
- [How It Works](#how-it-works)
- [Getting Started](#getting-started)
- [API Usage](#api-usage)
- [Creating a New Plugin](#creating-a-new-plugin)
- [Exporting to PDF](#exporting-to-pdf)

---

## Overview

This project demonstrates a **plugin-style microkernel architecture** for managing multi-tenant settings in a Spring Boot application. The framework provides a generic settings management system where new setting types can be added as "plugins" without modifying the core framework code.

### Key Features
- ✅ Multi-tenant settings management
- ✅ Generic REST API for all setting types
- ✅ Plugin-based extensibility
- ✅ Validation framework
- ✅ JSON-based storage with JPA
- ✅ H2 in-memory database for development

---

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    cafe-application                          │
│  ┌──────────────────────────────────────────────────────┐   │
│  │         MusicSettingsPlugin (SettingsProvider)       │   │
│  │  ┌─────────────┐  ┌──────────┐  ┌────────────────┐  │   │
│  │  │ DTO         │  │ Model    │  │ Mapper         │  │   │
│  │  │ MusicSettings│  │ Music    │  │ Music          │  │   │
│  │  │ Dto         │  │ Settings │  │ SettingsMapper │  │   │
│  │  └─────────────┘  └──────────┘  └────────────────┘  │   │
│  │  ┌─────────────────────────────────────────────────┐ │   │
│  │  │  MusicSettingsValidator                         │ │   │
│  │  └─────────────────────────────────────────────────┘ │   │
│  └──────────────────────────────────────────────────────┘   │
│                            │                                 │
│                            ▼ implements SettingsProvider     │
└────────────────────────────┼─────────────────────────────────┘
                             │
┌────────────────────────────┼─────────────────────────────────┐
│                    framework-library                          │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              SettingsService (Core)                  │   │
│  │  - Plugin Registry                                   │   │
│  │  - Auto-discovers SettingsProvider beans            │   │
│  │  - Manages lifecycle of settings                     │   │
│  └──────────────────────────────────────────────────────┘   │
│                            │                                 │
│  ┌──────────────────────────────────────────────────────┐   │
│  │        GenericSettingsController (REST API)          │   │
│  │  - PUT  /api/settings/{settingsId}                   │   │
│  │  - GET  /api/settings/{settingsId}                   │   │
│  │  - DELETE /api/settings/{settingsId}                 │   │
│  └──────────────────────────────────────────────────────┘   │
│                            │                                 │
│  ┌──────────────────────────────────────────────────────┐   │
│  │        SettingsRepository (Data Layer)               │   │
│  │  - Stores settings as JSON in DB                     │   │
│  │  - Multi-tenant support                              │   │
│  └──────────────────────────────────────────────────────┘   │
└───────────────────────────────────────────────────────────────┘
```

### Design Patterns Used

1. **Microkernel (Plugin) Architecture**: Core framework with pluggable extensions
2. **Provider Pattern**: `SettingsProvider` interface for plugin discovery
3. **Strategy Pattern**: Different validation and mapping strategies per plugin
4. **Generic Repository**: Type-safe data access with Spring Data JPA
5. **DTO Pattern**: Separation of API contracts from internal models

---

## Project Structure

```
cafe-settings/
├── pom.xml                          # Root Maven POM (multi-module)
│
├── framework-library/               # Core Framework Module
│   ├── pom.xml
│   └── src/main/java/com/example/framework/
│       ├── GenericSettingsController.java    # REST API
│       ├── SettingsService.java              # Core business logic
│       ├── SettingsConfig.java               # Plugin configuration
│       ├── SettingsProvider.java             # Plugin interface
│       ├── SettingsMapper.java               # Mapper interface
│       ├── SettingsValidator.java            # Validator interface
│       ├── SettingsEntity.java               # JPA entity
│       ├── SettingsRepository.java           # Data access
│       └── ValidationException.java          # Custom exception
│
└── cafe-application/                # Application Module (Plugin Implementation)
    ├── pom.xml
    ├── src/main/java/com/example/cafe/
    │   ├── Application.java                  # Spring Boot main class
    │   ├── plugin/
    │   │   └── MusicSettingsPlugin.java      # Plugin implementation
    │   ├── dto/
    │   │   └── MusicSettingsDto.java         # API contract
    │   ├── model/
    │   │   └── MusicSettings.java            # Internal model
    │   ├── mapper/
    │   │   └── MusicSettingsMapper.java      # DTO ↔ Model conversion
    │   └── validator/
    │       └── MusicSettingsValidator.java   # Business rules
    └── src/main/resources/
        └── application.yaml                   # Spring Boot config
```

---

## Plugin Architecture Explained

### The Core Concept

The framework uses a **plugin-based architecture** where:

1. **Framework Library** provides the core infrastructure:
   - Generic REST endpoints
   - Settings storage and retrieval
   - Plugin discovery and registration
   
2. **Application Module** implements plugins by:
   - Creating a `SettingsProvider` bean
   - Defining DTO, Model, Mapper, and Validator
   - Registering with a unique settings ID

### Plugin Components

Each plugin consists of **5 key components**:

#### 1. **SettingsProvider** (Plugin Entry Point)
```java
@Service
public class MusicSettingsPlugin implements SettingsProvider {
    @Override
    public SettingsConfig getConfig() {
        return SettingsConfig.builder()
                .id("music-settings")              // Unique ID
                .dtoClass(MusicSettingsDto.class)  // API contract
                .modelClass(MusicSettings.class)   // Internal model
                .mapper(new MusicSettingsMapper()) // Conversion logic
                .validator(new MusicSettingsValidator()) // Business rules
                .build();
    }
}
```

#### 2. **DTO** (Data Transfer Object)
- Defines the public API contract
- What clients send/receive via REST API

#### 3. **Model** (Internal Representation)
- Internal business model
- May differ from DTO (e.g., computed fields, different structure)

#### 4. **Mapper** (DTO ↔ Model Conversion)
- Converts between DTO and Model
- Implements `SettingsMapper<DTO, Model>`

#### 5. **Validator** (Business Rules)
- Validates the Model before persistence
- Throws `ValidationException` for invalid data

---

## How It Works

### 1. Plugin Discovery & Registration

When the application starts:

```java
// SettingsService constructor
public SettingsService(List<SettingsProvider> providers, ...) {
    for (SettingsProvider p : providers) {
        SettingsConfig cfg = p.getConfig();
        registry.put(cfg.getId(), cfg);  // Register plugin
    }
}
```

Spring Boot automatically:
- Finds all beans implementing `SettingsProvider`
- Injects them into `SettingsService`
- Registers each plugin in the internal registry

### 2. Request Flow (PUT/Upsert)

```
┌──────────┐   1. PUT Request    ┌─────────────────────┐
│  Client  │ ──────────────────> │ Generic             │
│          │   (music-settings)  │ SettingsController  │
└──────────┘                     └──────────────┬──────┘
                                                │
                                                │ 2. Route to
                                                │    SettingsService
                                                ▼
                                     ┌──────────────────────┐
                                     │  SettingsService     │
                                     │  - Lookup plugin     │
                                     │  - Get mapper/       │
                                     │    validator         │
                                     └──────────┬───────────┘
                                                │
                        ┌───────────────────────┼───────────────────────┐
                        │ 3. Convert            │ 4. Validate           │
                        ▼                       ▼                       │
                  ┌─────────────┐         ┌──────────────┐             │
                  │   Mapper    │         │  Validator   │             │
                  │DTO → Model  │         │ validate()   │             │
                  └─────────────┘         └──────────────┘             │
                        │                                               │
                        │ 5. Serialize to JSON                          │
                        ▼                                               │
                  ┌─────────────────────────────────────┐              │
                  │    SettingsRepository               │              │
                  │    - Upsert JSON to DB              │              │
                  │    - settingsId + tenantId key      │              │
                  └─────────────────────────────────────┘              │
                                                │                       │
                                                │ 6. Return DTO         │
                        ┌───────────────────────┘                       │
                        ▼                                               │
                  ┌─────────────┐                                      │
                  │   Mapper    │                                      │
                  │ Model → DTO │                                      │
                  └─────────────┘                                      │
                        │                                               │
                        └───────────────────────────────────────────────┘
```

### 3. Data Storage

Settings are stored as JSON in a single table:

| id | settingsId      | tenantId | jsonData                                           |
|----|-----------------|----------|----------------------------------------------------|
| 1  | music-settings  | cafe-001 | {"volume":75,"playlist":"Jazz","ambience":"jazz"}  |
| 2  | music-settings  | cafe-002 | {"volume":50,"playlist":"Pop","ambience":"pop"}    |

**Key Benefits**:
- Schema-less: No database changes for new plugins
- Multi-tenant: Each tenant has isolated settings
- Flexible: Store any JSON structure

---

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- curl (for API testing)

### Build the Project

From the root directory:

```bash
mvn clean install
```

This will:
1. Build the `framework-library` module
2. Install it to local Maven repository
3. Build the `cafe-application` module
4. Create an executable JAR

### Run the Application

#### Option 1: Using Maven
```bash
cd cafe-application
mvn spring-boot:run
```

#### Option 2: Using JAR
```bash
cd cafe-application
java -jar target/cafe-application-1.0-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

### Verify Application Started

You should see console output:
```
Registered settings config: music-settings
Started Application in X.XXX seconds
```

---

## API Usage

All endpoints require the `X-Tenant-Id` header for multi-tenancy.

### Base URL
```
http://localhost:8080/api/settings
```

### 1. Create/Update Settings (PUT)

**Create music settings for a cafe:**

```bash
curl -X PUT \
  http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-001' \
  -d '{
    "volume": 75,
    "playlist": "Jazz Classics",
    "ambience": "jazz"
  }'
```

**Expected Response (200 OK):**
```json
{
  "volume": 75,
  "playlist": "Jazz Classics",
  "ambience": "jazz"
}
```

**Update existing settings:**

```bash
curl -X PUT \
  http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-001' \
  -d '{
    "volume": 85,
    "playlist": "Evening Jazz",
    "ambience": "jazz"
  }'
```

### 2. Retrieve Settings (GET)

**Get settings for a specific tenant:**

```bash
curl -X GET \
  http://localhost:8080/api/settings/music-settings \
  -H 'X-Tenant-Id: cafe-001'
```

**Expected Response (200 OK):**
```json
{
  "volume": 75,
  "playlist": "Jazz Classics",
  "ambience": "jazz"
}
```

**When settings don't exist (404 Not Found):**
```bash
curl -X GET \
  http://localhost:8080/api/settings/music-settings \
  -H 'X-Tenant-Id: cafe-999'
```

### 3. Delete Settings (DELETE)

**Remove settings for a tenant:**

```bash
curl -X DELETE \
  http://localhost:8080/api/settings/music-settings \
  -H 'X-Tenant-Id: cafe-001'
```

**Expected Response:** `204 No Content`

### 4. Validation Examples

**Invalid volume (must be 0-100):**

```bash
curl -X PUT \
  http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-001' \
  -d '{
    "volume": 150,
    "playlist": "Jazz",
    "ambience": "jazz"
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "error": "Volume must be between 0 and 100"
}
```

**Missing required playlist when ambience is set:**

```bash
curl -X PUT \
  http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-001' \
  -d '{
    "volume": 75,
    "ambience": "jazz"
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "error": "Playlist is required when ambience is set"
}
```

### 5. Multi-Tenant Example

**Different settings for different cafes:**

```bash
# Cafe 001 - Jazz setting
curl -X PUT \
  http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-001' \
  -d '{
    "volume": 75,
    "playlist": "Jazz Classics",
    "ambience": "jazz"
  }'

# Cafe 002 - Pop setting
curl -X PUT \
  http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-002' \
  -d '{
    "volume": 60,
    "playlist": "Top 40 Hits",
    "ambience": "pop"
  }'

# Cafe 003 - Ambient setting
curl -X PUT \
  http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-003' \
  -d '{
    "volume": 40,
    "playlist": "Nature Sounds",
    "ambience": "ambient"
  }'
```

Each tenant's settings are isolated and managed independently.

---

## Creating a New Plugin

Let's create a "Lighting Settings" plugin as an example.

### Step 1: Create the DTO

```java
// cafe-application/src/main/java/com/example/cafe/dto/LightingSettingsDto.java
package com.example.cafe.dto;

public class LightingSettingsDto {
    private Integer brightness;   // 0-100
    private String mode;          // "day", "evening", "night"
    private Boolean autoAdjust;
    
    // Getters and setters...
}
```

### Step 2: Create the Model

```java
// cafe-application/src/main/java/com/example/cafe/model/LightingSettings.java
package com.example.cafe.model;

public class LightingSettings {
    private Integer brightness;
    private String mode;
    private Boolean autoAdjust;
    
    // Getters and setters...
}
```

### Step 3: Create the Mapper

```java
// cafe-application/src/main/java/com/example/cafe/mapper/LightingSettingsMapper.java
package com.example.cafe.mapper;

import com.example.cafe.dto.LightingSettingsDto;
import com.example.cafe.model.LightingSettings;
import com.example.framework.SettingsMapper;

public class LightingSettingsMapper 
    implements SettingsMapper<LightingSettingsDto, LightingSettings> {
    
    @Override
    public LightingSettings toModel(LightingSettingsDto dto) {
        if (dto == null) return null;
        LightingSettings m = new LightingSettings();
        m.setBrightness(dto.getBrightness());
        m.setMode(dto.getMode());
        m.setAutoAdjust(dto.getAutoAdjust());
        return m;
    }

    @Override
    public LightingSettingsDto toDto(LightingSettings model) {
        if (model == null) return null;
        LightingSettingsDto dto = new LightingSettingsDto();
        dto.setBrightness(model.getBrightness());
        dto.setMode(model.getMode());
        dto.setAutoAdjust(model.getAutoAdjust());
        return dto;
    }
}
```

### Step 4: Create the Validator

```java
// cafe-application/src/main/java/com/example/cafe/validator/LightingSettingsValidator.java
package com.example.cafe.validator;

import com.example.cafe.model.LightingSettings;
import com.example.framework.SettingsValidator;
import com.example.framework.ValidationException;
import java.util.Arrays;

public class LightingSettingsValidator implements SettingsValidator<LightingSettings> {
    
    private static final List<String> VALID_MODES = 
        Arrays.asList("day", "evening", "night");
    
    @Override
    public void validate(LightingSettings model) throws ValidationException {
        if (model == null) {
            throw new ValidationException("Lighting settings cannot be null");
        }
        
        Integer brightness = model.getBrightness();
        if (brightness == null || brightness < 0 || brightness > 100) {
            throw new ValidationException("Brightness must be between 0 and 100");
        }
        
        String mode = model.getMode();
        if (mode == null || !VALID_MODES.contains(mode)) {
            throw new ValidationException(
                "Mode must be one of: " + String.join(", ", VALID_MODES));
        }
    }
}
```

### Step 5: Create the Plugin

```java
// cafe-application/src/main/java/com/example/cafe/plugin/LightingSettingsPlugin.java
package com.example.cafe.plugin;

import com.example.cafe.dto.LightingSettingsDto;
import com.example.cafe.mapper.LightingSettingsMapper;
import com.example.cafe.model.LightingSettings;
import com.example.cafe.validator.LightingSettingsValidator;
import com.example.framework.SettingsConfig;
import com.example.framework.SettingsProvider;
import org.springframework.stereotype.Service;

@Service
public class LightingSettingsPlugin implements SettingsProvider {
    
    @Override
    public SettingsConfig getConfig() {
        return SettingsConfig.builder()
                .id("lighting-settings")
                .dtoClass(LightingSettingsDto.class)
                .modelClass(LightingSettings.class)
                .mapper(new LightingSettingsMapper())
                .validator(new LightingSettingsValidator())
                .build();
    }
}
```

### Step 6: Test the Plugin

Restart the application and test:

```bash
curl -X PUT \
  http://localhost:8080/api/settings/lighting-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-001' \
  -d '{
    "brightness": 80,
    "mode": "evening",
    "autoAdjust": true
  }'
```

**That's it!** No changes to the framework required. The plugin is automatically discovered and registered.

---

## Exporting to PDF

Yes, you can easily convert this README to PDF using various tools:

### Option 1: Using Pandoc (Recommended)

1. **Install Pandoc:**
   ```bash
   brew install pandoc              # macOS
   sudo apt-get install pandoc      # Linux
   # Windows: Download from https://pandoc.org/
   ```

2. **Install LaTeX (for better PDF quality):**
   ```bash
   brew install basictex            # macOS
   sudo apt-get install texlive     # Linux
   ```

3. **Convert to PDF:**
   ```bash
   pandoc README.md -o README.pdf \
     --pdf-engine=xelatex \
     --toc \
     --number-sections \
     -V geometry:margin=1in
   ```

### Option 2: Using Visual Studio Code

1. Install the "Markdown PDF" extension
2. Open `README.md`
3. Right-click → "Markdown PDF: Export (pdf)"

### Option 3: Using Online Tools

- [Markdown to PDF](https://www.markdowntopdf.com/)
- [Dillinger](https://dillinger.io/) (export as PDF)
- [StackEdit](https://stackedit.io/) (export as PDF)

### Option 4: Using grip + wkhtmltopdf

```bash
# Install tools
pip install grip
brew install wkhtmltopdf  # macOS

# Generate PDF
grip README.md --export README.html
wkhtmltopdf README.html README.pdf
```

---

## Advanced Topics

### Database Configuration

The application uses H2 in-memory database by default. To use PostgreSQL or MySQL:

**PostgreSQL:**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cafedb
    username: your_user
    password: your_password
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
```

**MySQL:**
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/cafedb
    username: your_user
    password: your_password
  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
```

### H2 Console

Access the H2 console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:cafedb`
- Username: `sa`
- Password: (leave blank)

### Security Considerations

For production:
1. Add Spring Security
2. Implement JWT authentication
3. Validate tenant IDs against authenticated user
4. Add rate limiting
5. Use HTTPS

---

## Troubleshooting

### Application Won't Start

**Problem:** `Unable to find main class`

**Solution:** Ensure `spring-boot-maven-plugin` is NOT configured with `<skip>true</skip>` in `cafe-application/pom.xml`

### Repository Bean Not Found

**Problem:** `Could not find bean of type 'SettingsRepository'`

**Solution:** Ensure `@EnableJpaRepositories` is configured in `Application.java`:
```java
@EnableJpaRepositories(basePackages = "com.example.framework")
@EntityScan(basePackages = "com.example.framework")
```

### Plugin Not Registered

**Problem:** Plugin settings return 404

**Solution:** 
1. Check console logs for "Registered settings config: {your-id}"
2. Ensure plugin class has `@Service` annotation
3. Verify plugin ID matches the URL path

---

## Contributing

To add new plugins:
1. Follow the "Creating a New Plugin" guide
2. Add tests in `src/test/java`
3. Update this README with new examples

---

## License

This project is for educational purposes.

---

## Contact & Support

For questions or issues, please refer to the project documentation or create an issue in the repository.

---

**Happy Coding! 🚀**

