# Quick Start Guide

## 🚀 Start Application

```bash
# Build
mvn clean install

# Run
cd cafe-application
mvn spring-boot:run
```

## 📡 API Reference

**Base URL:** `http://localhost:8080/api/settings`

**Required Header:** `X-Tenant-Id: {tenant-id}`

### Create/Update Settings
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

### Get Settings
```bash
curl -X GET \
  http://localhost:8080/api/settings/music-settings \
  -H 'X-Tenant-Id: cafe-001'
```

### Delete Settings
```bash
curl -X DELETE \
  http://localhost:8080/api/settings/music-settings \
  -H 'X-Tenant-Id: cafe-001'
```

## 🔧 Create New Plugin (5 Steps)

1. **DTO** - API contract
2. **Model** - Internal representation
3. **Mapper** - DTO ↔ Model conversion
4. **Validator** - Business rules
5. **Plugin** - Wire everything together with `@Service`

Example:
```java
@Service
public class MySettingsPlugin implements SettingsProvider {
    @Override
    public SettingsConfig getConfig() {
        return SettingsConfig.builder()
                .id("my-settings")
                .dtoClass(MyDto.class)
                .modelClass(MyModel.class)
                .mapper(new MyMapper())
                .validator(new MyValidator())
                .build();
    }
}
```

## 🎯 Key Points

- **Multi-tenant:** Each tenant has isolated settings
- **JSON Storage:** Settings stored as JSON in single table
- **Auto-discovery:** Plugins auto-registered on startup
- **No DB changes:** Add new settings without schema changes

## 📊 H2 Console

**URL:** `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:cafedb`
- User: `sa`
- Password: (blank)

