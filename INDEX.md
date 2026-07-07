# 📚 Documentation Index

Welcome to the Cafe Settings project documentation!

## 📖 Available Documentation

### 1. [README.md](README.md) - Main Documentation
**What's inside:**
- Complete project overview
- Plugin architecture explanation
- How the system works
- Getting started guide
- API usage with curl examples
- Step-by-step plugin creation guide

**When to read:** Start here for comprehensive understanding

---

### 2. [ARCHITECTURE.md](ARCHITECTURE.md) - Visual Architecture Guide
**What's inside:**
- System architecture diagrams
- Plugin architecture flow
- Request flow visualization
- Class relationships
- Module dependencies
- Multi-tenancy model

**When to read:** When you need visual understanding of the system

---

### 3. [QUICK_START.md](QUICK_START.md) - Quick Reference
**What's inside:**
- Fast startup commands
- API quick reference
- Plugin creation checklist
- Key points summary

**When to read:** When you need quick commands without detailed explanations

---

### 4. [LEARNING_GUIDE.md](LEARNING_GUIDE.md) - Learning Guide ⭐ Start Here
**What's inside:**
- Plain-English explanation of every file and why it exists
- All design patterns named and explained
- Full request lifecycle walkthrough (step by step)
- Multi-tenancy model explained
- Checklist of skills you gain from this project
- Checklist for adding a new plugin

**When to read:** When you come back after a long time and need to re-orient yourself quickly

---

### 5. [PDF_CONVERSION.md](PDF_CONVERSION.md) - PDF Export Guide
**What's inside:**
- 6 different methods to convert docs to PDF
- Installation instructions
- Troubleshooting tips
- Batch conversion scripts

**When to read:** When you want to export documentation as PDF

---

## 🚀 Quick Navigation

### For New Developers
1. Read [README.md](README.md) - Sections: Overview, Architecture, Getting Started
2. Follow [QUICK_START.md](QUICK_START.md) to run the app
3. Try the curl examples in [README.md](README.md) - API Usage section

### For Architects/Reviewers
1. Check [ARCHITECTURE.md](ARCHITECTURE.md) for visual diagrams
2. Review [README.md](README.md) - Plugin Architecture Explained section
3. Understand the request flow and multi-tenancy model

### For Plugin Developers
1. Read [README.md](README.md) - Creating a New Plugin section
2. Use [QUICK_START.md](QUICK_START.md) as a reference card
3. Follow the 5-step plugin creation process

### For PDF Export
1. Read [PDF_CONVERSION.md](PDF_CONVERSION.md)
2. Choose your preferred method (Pandoc recommended)
3. Run `./generate-pdfs.sh` for automated generation

---

## 📂 Project Structure

```
cafe-settings/
├── README.md                    # Main documentation (comprehensive)
├── ARCHITECTURE.md              # Visual architecture diagrams
├── QUICK_START.md              # Quick reference guide
├── PDF_CONVERSION.md           # PDF export instructions
├── INDEX.md                    # This file
├── generate-pdfs.sh            # PDF generation script
│
├── pom.xml                     # Root Maven configuration
│
├── framework-library/          # Core framework module
│   ├── pom.xml
│   └── src/main/java/com/example/framework/
│       ├── GenericSettingsController.java
│       ├── SettingsService.java
│       ├── SettingsConfig.java
│       ├── SettingsProvider.java
│       ├── SettingsMapper.java
│       ├── SettingsValidator.java
│       ├── SettingsEntity.java
│       ├── SettingsRepository.java
│       └── ValidationException.java
│
└── cafe-application/           # Application with plugins
    ├── pom.xml
    ├── src/main/java/com/example/cafe/
    │   ├── Application.java
    │   ├── plugin/
    │   │   └── MusicSettingsPlugin.java
    │   ├── dto/
    │   │   └── MusicSettingsDto.java
    │   ├── model/
    │   │   └── MusicSettings.java
    │   ├── mapper/
    │   │   └── MusicSettingsMapper.java
    │   └── validator/
    │       └── MusicSettingsValidator.java
    └── src/main/resources/
        └── application.yaml
```

---

## 🎯 Common Tasks

### Build and Run
```bash
# Build entire project
mvn clean install

# Run application
cd cafe-application
mvn spring-boot:run
```

### Test API
```bash
# Create settings
curl -X PUT http://localhost:8080/api/settings/music-settings \
  -H 'Content-Type: application/json' \
  -H 'X-Tenant-Id: cafe-001' \
  -d '{"volume": 75, "playlist": "Jazz", "ambience": "jazz"}'

# Get settings
curl -X GET http://localhost:8080/api/settings/music-settings \
  -H 'X-Tenant-Id: cafe-001'

# Delete settings
curl -X DELETE http://localhost:8080/api/settings/music-settings \
  -H 'X-Tenant-Id: cafe-001'
```

### Generate PDFs
```bash
# Using the script (requires pandoc)
./generate-pdfs.sh

# Individual file
pandoc README.md -o README.pdf --pdf-engine=xelatex --toc
```

---

## 🔑 Key Concepts

### Plugin Architecture
- **Framework**: Generic, reusable settings management
- **Plugins**: Specific setting types (music, lighting, etc.)
- **Discovery**: Automatic registration via Spring Boot
- **Isolation**: Each plugin is independent

### Multi-Tenancy
- Each tenant (cafe) has isolated settings
- Tenant ID passed via `X-Tenant-Id` header
- Same settings type for different tenants
- Stored in single table with composite key

### Data Flow
```
Client → Controller → Service → Mapper → Validator → Repository → Database
                                  ↓
                              JSON Storage
```

---

## 🛠️ Technology Stack

| Layer | Technology |
|-------|-----------|
| **Framework** | Spring Boot 3.5.8 |
| **Build Tool** | Maven 3.6+ |
| **Language** | Java 17+ |
| **Persistence** | Spring Data JPA |
| **Database** | H2 (in-memory) |
| **Serialization** | Jackson |
| **Architecture** | Microkernel (Plugin-based) |

---

## 📊 Documentation Statistics

| Document | Purpose | Size | Sections |
|----------|---------|------|----------|
| README.md | Complete guide | ~800 lines | 11 major |
| ARCHITECTURE.md | Visual diagrams | ~400 lines | 8 diagrams |
| QUICK_START.md | Quick reference | ~100 lines | 4 sections |
| PDF_CONVERSION.md | PDF export | ~300 lines | 6 methods |

---

## ❓ FAQ

### How do I add a new settings type?
See [README.md](README.md) → "Creating a New Plugin" section

### How does the plugin discovery work?
See [ARCHITECTURE.md](ARCHITECTURE.md) → "Plugin Architecture" diagram

### What's the API endpoint format?
See [QUICK_START.md](QUICK_START.md) → "API Reference" section

### How to export docs as PDF?
See [PDF_CONVERSION.md](PDF_CONVERSION.md) or run `./generate-pdfs.sh`

### Where are settings stored?
In `settings` table as JSON, keyed by (settingsId, tenantId)

### Can I use a real database?
Yes! Update `application.yaml` with PostgreSQL/MySQL config

---

## 📞 Getting Help

1. **For Architecture Questions**: Read [ARCHITECTURE.md](ARCHITECTURE.md)
2. **For Implementation Help**: Read [README.md](README.md)
3. **For Quick Commands**: Check [QUICK_START.md](QUICK_START.md)
4. **For PDF Issues**: See [PDF_CONVERSION.md](PDF_CONVERSION.md)

---

## ✅ Documentation Checklist

- [x] Project overview and purpose
- [x] Architecture explanation with diagrams
- [x] Getting started instructions
- [x] Complete API documentation with examples
- [x] Plugin creation guide
- [x] Multi-tenancy explanation
- [x] Request flow diagrams
- [x] Class relationships
- [x] Troubleshooting section
- [x] PDF conversion guide
- [x] Quick reference card
- [x] Visual architecture diagrams

---

## 🎓 Learning Path

### Beginner
1. Read README.md introduction
2. Run the application following QUICK_START.md
3. Test with provided curl examples
4. Examine MusicSettingsPlugin code

### Intermediate
1. Study ARCHITECTURE.md diagrams
2. Create a new plugin following the guide
3. Understand validation and mapping
4. Explore multi-tenancy features

### Advanced
1. Modify framework-library for new features
2. Implement custom repository methods
3. Add security layer
4. Deploy with real database

---

**Last Updated:** December 19, 2025

**Version:** 1.0

**License:** Educational/MIT

