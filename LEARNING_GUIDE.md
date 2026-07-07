# 📘 Learning Guide — Cafe Settings Project

> **Purpose of this file:** A plain-English guide written so that YOU (or anyone)
> can come back to this project months later, read this file first, and
> immediately understand what the project is, what every file does, and what
> concepts it teaches — before reading a single line of code.

---

## 1. The One-Sentence Summary

This project teaches you how to build a **Spring Boot application whose features
can be plugged in without ever touching the core framework code** — demonstrated
through a chain of cafes where each cafe manages its own settings (e.g. music).

---

## 2. The Problem This Project Solves (Why It Exists)

Imagine you are building a SaaS product for cafe chains.
Each cafe needs to store and manage different kinds of settings:
- **Music settings** (volume, playlist, ambience)
- **Lighting settings** (brightness, mode)
- **WiFi settings** (SSID, password)
- … and many more to come

The naive approach is to write a new REST controller, new database table,
and new service class every time a new setting type is added.
That gets messy fast.

**This project shows a better way:** write the REST controller, database
storage, and request routing **once** in a generic framework, then let each
new setting type "plug in" as an independent unit.

---

## 3. The Two Modules — What They Are

```
cafe-settings/
├── framework-library/    ← The reusable engine. Never needs to change.
└── cafe-application/     ← The actual app. Contains the plugins (features).
```

Think of it like a **power strip (framework-library)** and **appliances
(cafe-application)**. You build the power strip once; appliances just plug in.

---

## 4. Key Concept: What Is a "Plugin" Here?

A **plugin** in this project is NOT a JAR you download or a runtime extension.
It is simply a Spring `@Service` class that implements the `SettingsProvider`
interface. That is the entire plug-in mechanism.

When the application starts, Spring Boot automatically finds every bean that
implements `SettingsProvider` and injects them into `SettingsService`. The
service registers each one in an internal `Map<String, SettingsConfig> registry`.
From that point on, every HTTP request is routed to the correct plugin using
the `settingsId` in the URL path (e.g. `music-settings`).

---

## 5. File-by-File Explanation

### 5.1 framework-library — The Core Engine

#### `SettingsProvider` (interface)
```java
public interface SettingsProvider {
    SettingsConfig getConfig();
}
```
**What it is:** The "plug socket" that every plugin must fit into.  
**What you learn:** How to define a plugin contract with a single interface.

---

#### `SettingsConfig` (value object / builder)
```java
SettingsConfig.builder()
    .id("music-settings")           // unique key used in the URL
    .dtoClass(MusicSettingsDto.class)
    .modelClass(MusicSettings.class)
    .mapper(new MusicSettingsMapper())
    .validator(new MusicSettingsValidator())
    .build();
```
**What it is:** A configuration bundle that a plugin hands to the framework.
It tells the framework: "Here is my ID, here are the classes you need to
deserialize requests and responses, and here is the code to convert and validate."  
**What you learn:** The **Builder Pattern** — how to construct complex objects
step-by-step with readable, chainable calls. Also how to make a class
**immutable** (all fields are `final`, set only once in the constructor).

---

#### `SettingsMapper<D, M>` (generic interface)
```java
public interface SettingsMapper<D, M> {
    M toModel(D dto);   // external → internal
    D toDto(M model);   // internal → external
}
```
**What it is:** Contract for converting between the API layer (DTO) and the
domain layer (Model).  
**What you learn:**
- The **DTO Pattern** — why you don't expose your internal model directly on
  the API (API contract stability, security, flexibility).
- **Java Generics** — `<D, M>` makes the interface work for any pair of types.
- The **Strategy Pattern** — each plugin provides its own mapper logic;
  the framework calls it without knowing what's inside.

---

#### `SettingsValidator<M>` (generic interface)
```java
public interface SettingsValidator<M> {
    void validate(M model) throws ValidationException;
}
```
**What it is:** Contract for enforcing business rules on the internal model
before it is saved.  
**What you learn:**
- How to separate **validation logic** from controller/service logic.
- How to use a **custom exception** (`ValidationException`) to signal
  business rule failures that the controller catches and returns as HTTP 400.

---

#### `ValidationException` (custom exception)
```java
public class ValidationException extends RuntimeException {
    public ValidationException(String message) { super(message); }
}
```
**What it is:** A named exception that means "the data broke a business rule."  
**What you learn:** Why you create domain-specific exceptions instead of
throwing raw `IllegalArgumentException` — readability, targeted `catch` blocks,
and cleaner API error handling.

---

#### `SettingsEntity` (JPA entity)
```java
@Entity
@Table(name = "settings")
public class SettingsEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String settingsId;   // e.g. "music-settings"
    private String tenantId;     // e.g. "cafe-001"
    @Column(columnDefinition = "TEXT")
    private String jsonData;     // the whole settings object serialized as JSON
}
```
**What it is:** The single database table row.  
**What you learn:**
- **JPA / ORM basics** — `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`.
- **Schema-less JSON storage pattern** — instead of a column per field, store
  the whole settings object as a JSON string. This means you never need a
  database migration when you add a new plugin or change its fields.

---

#### `SettingsRepository` (Spring Data JPA)
```java
public interface SettingsRepository extends JpaRepository<SettingsEntity, Long> {
    Optional<SettingsEntity> findBySettingsIdAndTenantId(String settingsId, String tenantId);
    void deleteBySettingsIdAndTenantId(String settingsId, String tenantId);
}
```
**What it is:** The data access layer. Spring generates the SQL automatically
from the method names.  
**What you learn:**
- **Spring Data JPA derived queries** — how method names like
  `findBySettingsIdAndTenantId` auto-generate a `WHERE settingsId = ? AND tenantId = ?`
  query with zero SQL written by hand.
- The composite key concept (settingsId + tenantId together identify one row).

---

#### `SettingsService` (core business logic + plugin registry)
```java
// Constructor: auto-wired list of ALL SettingsProvider beans
public SettingsService(List<SettingsProvider> providers, ...) {
    for (SettingsProvider p : providers) {
        SettingsConfig cfg = p.getConfig();
        registry.put(cfg.getId(), cfg);  // register by ID
    }
}
```
**What it is:** The heart of the framework.
1. At startup it builds the plugin registry.
2. On `upsert`: converts DTO → Model (mapper), validates (validator),
   serializes to JSON (Jackson), upserts to DB.
3. On `get`: loads JSON from DB, deserializes to Model (Jackson), converts
   Model → DTO (mapper), returns DTO.
4. On `delete`: removes the row.

**What you learn:**
- **Dependency injection of a `List<>`** — Spring collects all beans of a
  given type into a list automatically. This is the core of the plugin
  auto-discovery mechanism.
- **`@Transactional`** — how to wrap database operations in a transaction
  so that failures roll back cleanly.
- **Jackson `ObjectMapper`** — how to serialize/deserialize Java objects to/from
  JSON strings programmatically (`writeValueAsString`, `readValue`).
- **Upsert pattern** — find the row; if it exists update it, if not create it.

---

#### `GenericSettingsController` (REST API)
```java
@RestController
@RequestMapping("/api/settings")
public class GenericSettingsController {
    @PutMapping("/{settingsId}")    // Create or update
    @GetMapping("/{settingsId}")    // Read
    @DeleteMapping("/{settingsId}") // Delete
}
```
**What it is:** A **single controller** that handles ALL setting types for ALL
tenants. No new controller is ever needed when a new plugin is added.  
**What you learn:**
- **Spring MVC REST basics** — `@RestController`, `@RequestMapping`,
  `@PutMapping`, `@GetMapping`, `@DeleteMapping`.
- **`@PathVariable`** — extracting `settingsId` from the URL.
- **`@RequestHeader`** — reading `X-Tenant-Id` from the HTTP header (the
  multi-tenancy mechanism).
- **`ResponseEntity`** — how to return different HTTP status codes (200, 204,
  400, 404, 500) from the same method.
- **Structured error responses** — catching `ValidationException` and
  returning `{"error": "..."}` with HTTP 400.

---

### 5.2 cafe-application — The Plugin Implementation

#### `Application.java` (Spring Boot entry point)
```java
@SpringBootApplication(scanBasePackages = {"com.example.framework", "com.example.cafe"})
@EnableJpaRepositories(basePackages = "com.example.framework")
@EntityScan(basePackages = "com.example.framework")
public class Application { ... }
```
**What you learn:**
- Why `scanBasePackages` is needed when beans live in a different package
  from `main()`.
- Why `@EnableJpaRepositories` and `@EntityScan` are needed when JPA classes
  live in a library module, not in the application module.

---

#### `MusicSettingsDto` (API contract)
Fields: `volume` (Integer), `playlist` (String), `ambience` (String).  
**What it is:** The JSON shape that clients send and receive.  
**What you learn:** Why DTOs exist as a separate class — you control what the
API exposes independently of what you store internally.

---

#### `MusicSettings` (domain model)
Same fields as the DTO in this case, but **conceptually separate**.  
**What you learn:** Even when DTO and Model look identical today, keeping them
separate is good practice — they will inevitably diverge as requirements change
(e.g., you add a computed field, rename a property, or add internal metadata
that clients should never see).

---

#### `MusicSettingsMapper` (implements `SettingsMapper<MusicSettingsDto, MusicSettings>`)
**What it is:** The manual field-by-field conversion between DTO and Model.  
**What you learn:** How to implement the `SettingsMapper` interface, and why
explicit mapping gives you full control over what gets converted and how.

---

#### `MusicSettingsValidator` (implements `SettingsValidator<MusicSettings>`)
Business rules enforced:
- `volume` must be between 0 and 100.
- `playlist` is required if `ambience` is set.

**What you learn:** How to implement feature-specific validation that is
completely isolated from the framework. The framework just calls `validate()`;
it does not know or care what the rules are.

---

#### `MusicSettingsPlugin` (implements `SettingsProvider`)
```java
@Service
public class MusicSettingsPlugin implements SettingsProvider {
    @Override
    public SettingsConfig getConfig() {
        return SettingsConfig.builder()
                .id("music-settings")
                .dtoClass(MusicSettingsDto.class)
                .modelClass(MusicSettings.class)
                .mapper(new MusicSettingsMapper())
                .validator(new MusicSettingsValidator())
                .build();
    }
}
```
**What it is:** The glue that registers everything above with the framework.
One class, one method, done.  
**What you learn:** This is the **entire cost of adding a new feature** — create
the 5 classes above and wire them here. The framework handles the rest.

---

## 6. The Design Patterns — Named and Explained

| Pattern | Where It Appears | What It Teaches |
|---|---|---|
| **Microkernel / Plugin** | `SettingsProvider` + `SettingsService` registry | Extend behavior without modifying the core |
| **Builder** | `SettingsConfig.Builder` | Construct complex objects readably and safely |
| **Strategy** | `SettingsMapper`, `SettingsValidator` | Swap algorithms (mapping/validation) per feature |
| **DTO (Data Transfer Object)** | `MusicSettingsDto` vs `MusicSettings` | Decouple API contract from internal model |
| **Repository** | `SettingsRepository` extends `JpaRepository` | Abstract data access behind an interface |
| **Template Method (implicit)** | `SettingsService.upsert/get/delete` | Fixed algorithm skeleton; plugins fill in the steps |

---

## 7. The Multi-Tenancy Model

Multi-tenancy means **one running application serves multiple independent
customers** (tenants), with each tenant's data isolated from others.

In this project:
- The tenant is identified by the `X-Tenant-Id` HTTP header on every request.
- Data is stored in one table with a logical composite key: **(settingsId, tenantId)**.
- `cafe-001` and `cafe-002` can both have `music-settings`, and they never see each other's data.

```
| settingsId      | tenantId | jsonData                                |
|-----------------|----------|-----------------------------------------|
| music-settings  | cafe-001 | {"volume":75,"playlist":"Jazz",...}     |
| music-settings  | cafe-002 | {"volume":50,"playlist":"Pop",...}      |
```

**What you learn:** A simple, practical introduction to multi-tenancy using
a shared database + discriminator column approach (no separate schemas needed).

---

## 8. The Request Lifecycle (Step by Step)

```
PUT /api/settings/music-settings
X-Tenant-Id: cafe-001
Body: {"volume":75,"playlist":"Jazz","ambience":"jazz"}
```

1. **Controller** receives the request. Reads `settingsId = "music-settings"` from
   the URL and `tenantId = "cafe-001"` from the header.
2. **Controller** looks up the plugin config from the registry by `settingsId`.
3. **Controller** uses Jackson to convert the raw `Map<String, Object>` body into a
   typed `MusicSettingsDto` object (using `cfg.getDtoClass()`).
4. **Controller** calls `service.upsert(settingsId, tenantId, dto)`.
5. **Service** retrieves the `SettingsMapper` from the config and calls
   `mapper.toModel(dto)` → produces a `MusicSettings` model object.
6. **Service** retrieves the `SettingsValidator` and calls `validator.validate(model)`.
   If validation fails → throws `ValidationException` → controller catches it and returns HTTP 400.
7. **Service** serializes the model to a JSON string using Jackson `ObjectMapper`.
8. **Service** calls `repository.findBySettingsIdAndTenantId(...)`:
   - Found → update `jsonData`.
   - Not found → create a new `SettingsEntity`.
9. **Service** calls `repository.save(entity)` → SQL INSERT or UPDATE.
10. **Service** calls `mapper.toDto(model)` and returns the DTO.
11. **Controller** returns HTTP 200 with the DTO as the JSON response body.

---

## 9. What You Will Know After Studying This Project

After reading and understanding this project, you will be able to explain and
implement:

- ✅ How to split a Java project into Maven modules (multi-module POM)
- ✅ How Spring Boot auto-discovers beans and injects lists of them
- ✅ What the Builder Pattern is and why it's useful
- ✅ What DTOs are and why they are separated from domain models
- ✅ How to write a generic interface with Java type parameters (`<D, M>`)
- ✅ How Spring Data JPA auto-generates queries from method names
- ✅ How JPA entities and `@Transactional` work
- ✅ How to store schema-less JSON in a relational database
- ✅ How to build a REST API with Spring MVC and return proper HTTP status codes
- ✅ How multi-tenancy works with a shared database and a tenant discriminator
- ✅ How to design a plugin / microkernel architecture
- ✅ How to keep business validation isolated and testable
- ✅ The Open/Closed Principle in practice (open for extension, closed for modification)

---

## 10. How to Add a New Plugin (Checklist)

To add, for example, "Lighting Settings":

- [ ] `LightingSettingsDto.java` — fields: `brightness`, `mode`, `autoAdjust`
- [ ] `LightingSettings.java` — same fields (internal model)
- [ ] `LightingSettingsMapper.java` — implements `SettingsMapper<LightingSettingsDto, LightingSettings>`
- [ ] `LightingSettingsValidator.java` — implements `SettingsValidator<LightingSettings>`
- [ ] `LightingSettingsPlugin.java` — `@Service`, implements `SettingsProvider`, returns a `SettingsConfig` with id `"lighting-settings"`

**Zero changes** to `framework-library`. The framework automatically discovers
the new `@Service` bean at startup and registers it.

---

## 11. Technology Reference

| Technology | Version | Role |
|---|---|---|
| Java | 17+ | Language |
| Spring Boot | 3.x | Application framework, DI container, auto-config |
| Spring MVC | (included) | REST API layer |
| Spring Data JPA | (included) | Database access abstraction |
| Hibernate | (included) | JPA implementation / ORM |
| Jackson | (included) | JSON serialization / deserialization |
| H2 | (included) | In-memory database for dev/testing |
| Maven | 3.6+ | Build tool, multi-module project management |

---

*This guide was written to be self-contained. Read this file → read the code → everything will make sense.*

