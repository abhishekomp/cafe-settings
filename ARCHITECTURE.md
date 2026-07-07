# Architecture Diagrams

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                                                                   │
│                         CLIENT LAYER                              │
│                                                                   │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐        │
│  │  Cafe 1  │  │  Cafe 2  │  │  Cafe 3  │  │  Cafe N  │        │
│  └─────┬────┘  └─────┬────┘  └─────┬────┘  └─────┬────┘        │
│        │             │             │             │               │
└────────┼─────────────┼─────────────┼─────────────┼───────────────┘
         │             │             │             │
         │ X-Tenant-Id │ X-Tenant-Id │ X-Tenant-Id │
         │  (cafe-001) │  (cafe-002) │  (cafe-003) │
         │             │             │             │
         └─────────────┴─────────────┴─────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────────┐
│                       API GATEWAY                                 │
│                                                                   │
│            GenericSettingsController                              │
│    ┌────────────────────────────────────────────────┐           │
│    │ PUT    /api/settings/{settingsId}              │           │
│    │ GET    /api/settings/{settingsId}              │           │
│    │ DELETE /api/settings/{settingsId}              │           │
│    └────────────────────────────────────────────────┘           │
└───────────────────────────┬───────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                    FRAMEWORK CORE                                 │
│                                                                   │
│                    SettingsService                                │
│    ┌─────────────────────────────────────────────────┐          │
│    │  Plugin Registry                                 │          │
│    │  ┌──────────────┐ ┌──────────────┐             │          │
│    │  │music-settings│ │lighting-...  │  ...        │          │
│    │  └──────────────┘ └──────────────┘             │          │
│    │                                                  │          │
│    │  Operations:                                     │          │
│    │  • validate()                                    │          │
│    │  • toModel() / toDto()                          │          │
│    │  • upsert() / get() / delete()                  │          │
│    └─────────────────────────────────────────────────┘          │
└───────────────────────────┬───────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                    DATA LAYER                                     │
│                                                                   │
│                SettingsRepository (JPA)                           │
│    ┌─────────────────────────────────────────────────┐          │
│    │  SettingsEntity                                  │          │
│    │  ┌────┬──────────────┬──────────┬────────────┐ │          │
│    │  │ id │ settingsId   │ tenantId │ jsonData   │ │          │
│    │  ├────┼──────────────┼──────────┼────────────┤ │          │
│    │  │ 1  │music-settings│cafe-001  │{...json...}│ │          │
│    │  │ 2  │music-settings│cafe-002  │{...json...}│ │          │
│    │  │ 3  │lighting-...  │cafe-001  │{...json...}│ │          │
│    │  └────┴──────────────┴──────────┴────────────┘ │          │
│    └─────────────────────────────────────────────────┘          │
│                                                                   │
│                   H2 Database (In-Memory)                         │
└─────────────────────────────────────────────────────────────────┘
```

## Plugin Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     PLUGIN INTERFACE                              │
│                                                                   │
│                    SettingsProvider                               │
│         ┌────────────────────────────────────┐                   │
│         │  getConfig() → SettingsConfig      │                   │
│         └────────────────────────────────────┘                   │
└───────────────────────┬───────────────────────────────────────────┘
                        │ implements
         ┌──────────────┼──────────────┐
         │              │              │
         ▼              ▼              ▼
┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│   Plugin 1  │ │   Plugin 2  │ │   Plugin N  │
│             │ │             │ │             │
│   Music     │ │  Lighting   │ │   Custom    │
│  Settings   │ │  Settings   │ │  Settings   │
└─────────────┘ └─────────────┘ └─────────────┘
       │               │               │
       │ provides      │ provides      │ provides
       ▼               ▼               ▼
┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│   Config    │ │   Config    │ │   Config    │
│ ┌─────────┐ │ │ ┌─────────┐ │ │ ┌─────────┐ │
│ │id       │ │ │ │id       │ │ │ │id       │ │
│ │dtoClass │ │ │ │dtoClass │ │ │ │dtoClass │ │
│ │model    │ │ │ │model    │ │ │ │model    │ │
│ │mapper   │ │ │ │mapper   │ │ │ │mapper   │ │
│ │validator│ │ │ │validator│ │ │ │validator│ │
│ └─────────┘ │ │ └─────────┘ │ │ └─────────┘ │
└─────────────┘ └─────────────┘ └─────────────┘
```

## Request Flow

```
┌──────────┐
│  Client  │
└─────┬────┘
      │ 1. HTTP Request
      │    PUT /api/settings/music-settings
      │    X-Tenant-Id: cafe-001
      │    Body: { volume: 75, ... }
      ▼
┌────────────────────────────────┐
│ GenericSettingsController      │
└────────────┬───────────────────┘
             │ 2. Route to service
             ▼
┌────────────────────────────────┐
│ SettingsService                │
│ • Lookup plugin from registry  │
│ • Get mapper & validator       │
└────────────┬───────────────────┘
             │
    ┌────────┴────────┐
    │                 │
    ▼ 3. Convert      ▼ 4. Validate
┌─────────┐      ┌──────────┐
│ Mapper  │      │Validator │
│DTO→Model│      │validate()│
└────┬────┘      └─────┬────┘
     │                 │
     └────────┬────────┘
              │ 5. Serialize to JSON
              ▼
┌────────────────────────────────┐
│ SettingsRepository             │
│ • Upsert entity                │
│ • settingsId + tenantId key    │
└────────────┬───────────────────┘
             │ 6. Persist
             ▼
┌────────────────────────────────┐
│         Database               │
│  { json data stored }          │
└────────────┬───────────────────┘
             │ 7. Return result
             ▼
┌────────────────────────────────┐
│ Mapper: Model → DTO            │
└────────────┬───────────────────┘
             │ 8. Response
             ▼
┌────────────────────────────────┐
│ Client receives DTO            │
└────────────────────────────────┘
```

## Plugin Components

```
┌───────────────────────────────────────────────────────────────┐
│                      PLUGIN STRUCTURE                          │
└───────────────────────────────────────────────────────────────┘

┌─────────────────┐     ┌─────────────────┐     ┌──────────────┐
│                 │     │                 │     │              │
│   DTO Layer     │────▶│  Model Layer    │────▶│  Database    │
│  (External)     │     │  (Internal)     │     │  (JSON)      │
│                 │     │                 │     │              │
└────────┬────────┘     └────────┬────────┘     └──────────────┘
         │                       │
         │ Mapper                │ Validator
         │ toDto()              │ validate()
         │ toModel()            │
         │                       │
         │                       │
┌────────┴───────────────────────┴────────┐
│                                          │
│         SettingsProvider                 │
│         (Plugin Entry Point)             │
│                                          │
│  • Registers with framework              │
│  • Provides configuration                │
│  • Links all components                  │
│                                          │
└──────────────────────────────────────────┘
```

## Multi-Tenancy Model

```
┌──────────────────────────────────────────────────────────────┐
│                    SINGLE DATABASE                            │
│                                                               │
│    ┌─────────────────────────────────────────────────┐      │
│    │            settings TABLE                        │      │
│    │                                                  │      │
│    │  id  │ settingsId      │ tenantId │ jsonData    │      │
│    ├──────┼─────────────────┼──────────┼─────────────┤      │
│    │  1   │ music-settings  │ cafe-001 │ {...}       │ ◄────┼──── Cafe 1
│    │  2   │ music-settings  │ cafe-002 │ {...}       │ ◄────┼──── Cafe 2
│    │  3   │ lighting-...    │ cafe-001 │ {...}       │ ◄────┼──── Cafe 1
│    │  4   │ lighting-...    │ cafe-002 │ {...}       │ ◄────┼──── Cafe 2
│    │  5   │ music-settings  │ cafe-003 │ {...}       │ ◄────┼──── Cafe 3
│    └──────┴─────────────────┴──────────┴─────────────┘      │
│                                                               │
│    Composite Key: (settingsId, tenantId)                     │
│    • Each tenant has isolated settings                       │
│    • Same settings type for different tenants                │
│    • Schema-less JSON storage                                │
│                                                               │
└──────────────────────────────────────────────────────────────┘
```

## Class Relationships

```
┌──────────────────────────────────────────────────────────────┐
│                  FRAMEWORK LIBRARY                            │
│                                                               │
│  ┌──────────────────────────────────────────────┐           │
│  │ GenericSettingsController                    │           │
│  │  - SettingsService service                   │           │
│  │  - ObjectMapper objectMapper                 │           │
│  └────────────────────┬─────────────────────────┘           │
│                       │ uses                                 │
│  ┌────────────────────▼─────────────────────────┐           │
│  │ SettingsService                              │           │
│  │  - Map<String, SettingsConfig> registry      │           │
│  │  - SettingsRepository repository             │           │
│  │  - List<SettingsProvider> providers (injected)│          │
│  └────────────────────┬─────────────────────────┘           │
│                       │ uses                                 │
│  ┌────────────────────▼─────────────────────────┐           │
│  │ SettingsRepository (interface)               │           │
│  │  - findBySettingsIdAndTenantId()            │           │
│  │  - deleteBySettingsIdAndTenantId()          │           │
│  └──────────────────────────────────────────────┘           │
│                                                               │
│  ┌──────────────────────────────────────────────┐           │
│  │ SettingsProvider (interface)                 │           │
│  │  + getConfig(): SettingsConfig               │           │
│  └──────────────────────────────────────────────┘           │
│                       ▲                                      │
│                       │ implements                           │
└───────────────────────┼──────────────────────────────────────┘
                        │
┌───────────────────────┼──────────────────────────────────────┐
│                       │  CAFE APPLICATION                     │
│  ┌────────────────────┴─────────────────────────┐           │
│  │ MusicSettingsPlugin (Service)                │           │
│  │  + getConfig(): SettingsConfig               │           │
│  │    - id: "music-settings"                    │           │
│  │    - dtoClass: MusicSettingsDto              │           │
│  │    - modelClass: MusicSettings               │           │
│  │    - mapper: MusicSettingsMapper             │           │
│  │    - validator: MusicSettingsValidator       │           │
│  └──────────────────────────────────────────────┘           │
│                                                               │
│  ┌────────────────┐  ┌────────────────┐                     │
│  │MusicSettingsDto│  │ MusicSettings  │                     │
│  │ (API contract) │  │ (Domain model) │                     │
│  └────────────────┘  └────────────────┘                     │
│           ▲                    ▲                              │
│           │                    │                              │
│  ┌────────┴────────┐  ┌────────┴────────────┐               │
│  │SettingsMapper   │  │SettingsValidator    │               │
│  │ - toModel()     │  │ - validate()        │               │
│  │ - toDto()       │  │                     │               │
│  └─────────────────┘  └─────────────────────┘               │
│                                                               │
└──────────────────────────────────────────────────────────────┘
```

## Module Dependencies

```
┌─────────────────────────────────────────┐
│         cafe-settings (root)            │
│              (pom)                       │
│                                          │
│  • Defines Spring Boot parent           │
│  • Manages dependency versions          │
│  • Defines modules                       │
└─────────────┬──────────┬─────────────────┘
              │          │
       ┌──────┘          └──────┐
       │                        │
       ▼                        ▼
┌──────────────┐      ┌─────────────────┐
│framework-    │      │ cafe-           │
│library       │◄─────│ application     │
│              │      │                 │
│ • Core       │      │ • Spring Boot   │
│   framework  │      │   application   │
│ • Generic    │      │ • Plugins       │
│   APIs       │      │ • H2 database   │
│ • Interfaces │      │                 │
└──────────────┘      └─────────────────┘
      (jar)                 (jar)
                         depends on
```

---

## Benefits of This Architecture

### ✅ Separation of Concerns
- Framework is reusable across applications
- Plugins are independent and focused

### ✅ Open/Closed Principle
- Open for extension (new plugins)
- Closed for modification (framework unchanged)

### ✅ Scalability
- Add unlimited setting types
- No database schema changes needed

### ✅ Multi-Tenancy
- Built-in tenant isolation
- Single codebase, multiple customers

### ✅ Testability
- Each plugin can be tested independently
- Mock framework components easily

### ✅ Maintainability
- Clear boundaries between components
- Easy to understand and modify

