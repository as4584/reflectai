# ReflectAI Feature List & Test Coverage

## Domain Features (Business Logic)

### 1. Journal Management
**Purpose**: Core journaling functionality
**Classes**:
- `JournalEntry` (model)
- `CreateJournalEntryUseCase` (SRP: only creates entries)
- `GetJournalEntriesUseCase` (SRP: only retrieves entries)
- `UpdateJournalEntryUseCase` (SRP: only updates entries)
- `DeleteJournalEntryUseCase` (SRP: only deletes with consent)

**Tests**: `test/domain/journal/`

### 2. Pattern Detection (Strategy Pattern - OCP)
**Purpose**: Detect behavioral patterns from journal data
**Interfaces** (DIP):
- `PatternDetector` - strategy interface

**Implementations**:
- `ThemeDetector` - finds repeated themes
- `EmotionalTrendDetector` - tracks mood trends
- `AvoidanceLanguageDetector` - identifies avoidance patterns
- `ContradictionDetector` - finds goal vs behavior mismatches

**Tests**: `test/domain/patterns/`

### 3. Reflection Generation
**Purpose**: Generate insights and prompts
**Classes**:
- `GenerateReflectionQuestionUseCase`
- `GenerateDailySummaryUseCase`
- `GenerateWeeklyDigestUseCase`

**Tests**: `test/domain/reflection/`

### 4. Timeline
**Purpose**: Chronological view of journals + reflections
**Classes**:
- `GetTimelineUseCase`
- `TimelineItem` (sealed class)

**Tests**: `test/domain/timeline/`

### 5. Data Export/Import (ISP)
**Purpose**: User data portability
**Interfaces**:
- `DataExporter` - export data
- `DataImporter` - import data (future)

**Implementations**:
- `JsonExporter`
- `CsvExporter` (future)

**Tests**: `test/domain/export/`

### 6. Privacy & Consent
**Purpose**: Explicit user consent for sensitive operations
**Classes**:
- `ConsentValidator` - validates consent strings
- `DeleteAllDataUseCase` - requires "DELETE" confirmation

**Tests**: `test/domain/privacy/`

### 7. User Preferences (Learn Feature)
**Purpose**: Local preference learning
**Classes**:
- `UserPreferences` (model)
- `UpdatePromptStyleUseCase`
- `DismissPatternUseCase`
- `AcceptPatternUseCase`

**Tests**: `test/domain/preferences/`

## Data Layer (Persistence)

### 8. Repository Implementations (LSP)
**Interfaces** (DIP):
- `JournalRepository`
- `ReflectionRepository`
- `TimelineRepository`
- `UserPreferencesRepository`

**Implementations** (all must satisfy LSP):
- `JournalRepositoryImpl` (Room)
- `ReflectionRepositoryImpl` (Room)
- `TimelineRepositoryImpl` (Room)
- `UserPreferencesRepositoryImpl` (DataStore)

**Test Doubles**:
- `FakeJournalRepository` (in-memory for tests)
- `FakeReflectionRepository`

**Tests**: `test/data/repository/`

### 9. Database Entities & Mappers
**Purpose**: Separate persistence models from domain models
**Classes**:
- `JournalEntryEntity`
- `ReflectionEntity`
- `JournalEntryMapper` (entity ↔ domain)

**Tests**: `test/data/mapper/`

## Presentation Layer

### 10. ViewModels (Thin Coordinators)
**Purpose**: Coordinate use cases, hold UI state
**Classes**:
- `JournalViewModel` - only coordinates journal use cases
- `TimelineViewModel` - only coordinates timeline use cases
- `SettingsViewModel` - only coordinates settings use cases

**Tests**: `test/presentation/viewmodel/`

### 11. Voice Recording
**Purpose**: Capture audio notes
**Classes**:
- `VoiceRecorder` (composable)
- `MediaRecorderWrapper` (adapter for Android MediaRecorder)

**Tests**: `test/presentation/voice/`

### 12. Biometric Lock
**Purpose**: App security
**Classes**:
- `BiometricAuthenticator` (wraps BiometricPrompt)

**Tests**: `test/presentation/security/`

### 13. Navigation
**Purpose**: Screen navigation
**Classes**:
- `Screen` (sealed class)
- `AppNavigation`

**Tests**: `test/presentation/navigation/`

## Python Reflection Engine

### 14. Pattern Detection Algorithms
**Purpose**: NLP-based pattern detection
**Functions**:
- `detect_repeated_themes()`
- `detect_emotional_trends()`
- `detect_avoidance_language()`
- `detect_contradictions()`

**Tests**: `test_reflection_engine.py` (pytest)

## SOLID Compliance Matrix

| Feature | SRP | OCP | LSP | ISP | DIP |
|---------|-----|-----|-----|-----|-----|
| Journal Management | ✅ Each use case = 1 responsibility | ✅ Add operations via new use cases | ✅ Repositories are interchangeable | ✅ Separate read/write concerns | ✅ Depends on repository interfaces |
| Pattern Detection | ✅ Each detector = 1 pattern type | ✅ Add detectors without changing existing | N/A | ✅ Strategy per pattern type | ✅ Depends on detector interface |
| Data Export | ✅ One exporter per format | ✅ Add formats via new exporters | ✅ All exporters work same way | ✅ Separate export/import | ✅ Depends on exporter interface |
| Repositories | ✅ Each repo = 1 entity type | ✅ Add implementations (Room/Mock) | ✅ All impls satisfy contracts | ✅ Small interfaces | ✅ Domain depends on abstractions |
| ViewModels | ✅ Coordinate only, no business logic | N/A | N/A | N/A | ✅ Depends on use cases, not DAOs |
| Privacy | ✅ ConsentValidator single job | ✅ Add validators without changing | ✅ All validators work consistently | ✅ Separate validation concern | ✅ Use cases depend on validator |

## Test Organization Structure

```
test/
├── domain/
│   ├── journal/
│   │   ├── CreateJournalEntryUseCaseTest.kt
│   │   ├── GetJournalEntriesUseCaseTest.kt
│   │   ├── UpdateJournalEntryUseCaseTest.kt
│   │   └── DeleteJournalEntryUseCaseTest.kt
│   ├── patterns/
│   │   ├── PatternDetectorTest.kt
│   │   ├── ThemeDetectorTest.kt
│   │   ├── EmotionalTrendDetectorTest.kt
│   │   ├── AvoidanceLanguageDetectorTest.kt
│   │   └── ContradictionDetectorTest.kt
│   ├── reflection/
│   │   ├── GenerateReflectionQuestionUseCaseTest.kt
│   │   ├── GenerateDailySummaryUseCaseTest.kt
│   │   └── GenerateWeeklyDigestUseCaseTest.kt
│   ├── timeline/
│   │   └── GetTimelineUseCaseTest.kt
│   ├── export/
│   │   ├── ExportDataUseCaseTest.kt
│   │   └── JsonExporterTest.kt
│   ├── privacy/
│   │   ├── ConsentValidatorTest.kt
│   │   └── DeleteAllDataUseCaseTest.kt
│   └── preferences/
│       ├── UpdatePromptStyleUseCaseTest.kt
│       ├── DismissPatternUseCaseTest.kt
│       └── AcceptPatternUseCaseTest.kt
├── data/
│   ├── repository/
│   │   ├── JournalRepositoryImplTest.kt
│   │   ├── ReflectionRepositoryImplTest.kt
│   │   ├── TimelineRepositoryImplTest.kt
│   │   └── UserPreferencesRepositoryImplTest.kt
│   ├── mapper/
│   │   ├── JournalEntryMapperTest.kt
│   │   └── ReflectionMapperTest.kt
│   └── fake/
│       ├── FakeJournalRepository.kt
│       └── FakeReflectionRepository.kt
└── presentation/
    ├── viewmodel/
    │   ├── JournalViewModelTest.kt
    │   ├── TimelineViewModelTest.kt
    │   └── SettingsViewModelTest.kt
    ├── voice/
    │   └── MediaRecorderWrapperTest.kt
    ├── security/
    │   └── BiometricAuthenticatorTest.kt
    └── navigation/
        └── NavigationTest.kt
```

## Implementation Status

✅ **Implemented**: Journal, Timeline, Preferences, Export, Privacy, Navigation, Voice, Biometric
⚠️ **Needs Refactoring**: Pattern detection (currently in Python, needs Strategy pattern in Kotlin)
❌ **Missing Tests**: Mappers, Repository implementations, Voice, Security, Preferences use cases

## Next Steps to Full SOLID Compliance

1. **Extract Pattern Detection Strategy** (OCP)
   - Create `PatternDetector` interface
   - Implement concrete detectors
   - Add tests for each detector

2. **Split Repository Interfaces** (ISP)
   - `JournalReader` interface (queries only)
   - `JournalWriter` interface (mutations only)
   - Remove mega-interface

3. **Add Consent Validator** (SRP)
   - Extract validation logic from use cases
   - Single responsibility: validate consent
   - Testable in isolation

4. **Create Fake Repositories** (LSP)
   - In-memory implementations for tests
   - Must behave identically to Room implementations
   - Tests enforce LSP

5. **Add Missing Tests**
   - Mapper tests (domain ↔ entity conversion)
   - Repository implementation tests
   - Voice recorder wrapper tests
   - Preference use case tests
