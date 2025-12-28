# ReflectAI Architecture Diagram

## 📐 Clean Architecture Layers

```
┌─────────────────────────────────────────────────────────────────┐
│                      PRESENTATION LAYER                          │
│                    (UI + ViewModels + State)                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐    │
│  │ JournalScreen  │  │ TimelineScreen │  │ SettingsScreen │    │
│  │   (Compose)    │  │   (Compose)    │  │   (Compose)    │    │
│  └────────┬───────┘  └────────┬───────┘  └────────┬───────┘    │
│           │                   │                    │             │
│           ▼                   ▼                    ▼             │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐    │
│  │JournalViewModel│  │TimelineViewModel│  │SettingsViewModel│   │
│  │ + UiState      │  │ + UiState       │  │ + UiState       │   │
│  └────────┬───────┘  └────────┬────────┘  └────────┬────────┘   │
│           │                   │                     │            │
└───────────┼───────────────────┼─────────────────────┼────────────┘
            │                   │                     │
            │    Unidirectional Data Flow ↓           │
            │                   │                     │
┌───────────┼───────────────────┼─────────────────────┼────────────┐
│           │     DOMAIN LAYER  │                     │            │
│           │  (Business Logic) │                     │            │
├───────────┼───────────────────┼─────────────────────┼────────────┤
│           ▼                   ▼                     ▼            │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                    USE CASES (Commands)                  │    │
│  │  ┌──────────────────┐  ┌──────────────────┐             │    │
│  │  │ CreateJournalUse │  │  GetTimelineUse  │             │    │
│  │  │      Case        │  │      Case        │             │    │
│  │  └────────┬─────────┘  └────────┬─────────┘             │    │
│  │  ┌──────────────────┐  ┌──────────────────┐             │    │
│  │  │ DeleteJournalUse │  │  ExportDataUse   │             │    │
│  │  │      Case        │  │      Case        │             │    │
│  │  └────────┬─────────┘  └────────┬─────────┘             │    │
│  └───────────┼────────────────────┬─┼─────────────────────────┘ │
│              │                    │ │                            │
│              ▼                    ▼ ▼                            │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │              DOMAIN MODELS (Pure Kotlin)                 │    │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │    │
│  │  │ JournalEntry │  │  Reflection  │  │ TimelineItem │  │    │
│  │  └──────────────┘  └──────────────┘  └──────────────┘  │    │
│  └─────────────────────────────────────────────────────────┘    │
│              │                                                   │
│              ▼                                                   │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │         REPOSITORY INTERFACES (Contracts)                │    │
│  │  ┌──────────────────┐  ┌──────────────────┐             │    │
│  │  │JournalRepository │  │ReflectionRepository│            │    │
│  │  │   (interface)    │  │   (interface)     │             │    │
│  │  └──────────────────┘  └──────────────────┘             │    │
│  └─────────────────────────────────────────────────────────┘    │
│                                                                   │
└───────────────────────────────┬───────────────────────────────────┘
                                │
                     Dependency Inversion ↓
                                │
┌───────────────────────────────┼───────────────────────────────────┐
│              DATA LAYER       │                                    │
│         (Framework & I/O)     │                                    │
├───────────────────────────────┼────────────────────────────────────┤
│                               ▼                                    │
│  ┌─────────────────────────────────────────────────────────┐      │
│  │     REPOSITORY IMPLEMENTATIONS (Adapter Pattern)         │      │
│  │  ┌──────────────────┐  ┌──────────────────┐             │      │
│  │  │JournalRepositoryImpl│ │ReflectionRepositoryImpl│      │      │
│  │  │   (implements)   │  │   (implements)     │             │      │
│  │  └────────┬─────────┘  └────────┬─────────┘             │      │
│  └───────────┼────────────────────┬─┼─────────────────────────┘   │
│              │                    │ │                              │
│              ▼                    ▼ ▼                              │
│  ┌─────────────────────────────────────────────────────────┐      │
│  │                   MAPPERS (Adapter Pattern)              │      │
│  │  Entity ←→ Domain transformations                        │      │
│  │  ┌──────────────────┐  ┌──────────────────┐             │      │
│  │  │JournalEntryMapper│  │ ReflectionMapper │             │      │
│  │  └────────┬─────────┘  └────────┬─────────┘             │      │
│  └───────────┼────────────────────┬─┼─────────────────────────┘   │
│              │                    │ │                              │
│              ▼                    ▼ ▼                              │
│  ┌─────────────────────────────────────────────────────────┐      │
│  │                  ROOM DATABASE (DAOs)                    │      │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │      │
│  │  │  JournalDao  │  │ReflectionDao │  │  PatternDao  │  │      │
│  │  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘  │      │
│  └─────────┼──────────────────┼──────────────────┼─────────┘      │
│            │                  │                  │                │
│            ▼                  ▼                  ▼                │
│  ┌─────────────────────────────────────────────────────────┐      │
│  │            ROOM ENTITIES (Database Tables)               │      │
│  │  ┌────────────────┐  ┌────────────────┐  ┌──────────┐  │      │
│  │  │JournalEntry    │  │Reflection      │  │ Pattern  │  │      │
│  │  │    Entity      │  │    Entity      │  │  Entity  │  │      │
│  │  └────────────────┘  └────────────────┘  └──────────┘  │      │
│  └─────────────────────────────────────────────────────────┘      │
│                              │                                     │
│                              ▼                                     │
│  ┌─────────────────────────────────────────────────────────┐      │
│  │          ENCRYPTED SQLite DATABASE (SQLCipher)           │      │
│  │                   Local Storage Only                     │      │
│  └─────────────────────────────────────────────────────────┘      │
│                                                                    │
│  ┌─────────────────────────────────────────────────────────┐      │
│  │              WORKMANAGER (Scheduled Tasks)               │      │
│  │  ┌────────────────────┐  ┌────────────────────┐         │      │
│  │  │DailyReflectionWorker│ │WeeklyDigestWorker  │         │      │
│  │  │  (9 PM daily)      │  │  (Sunday 8 PM)     │         │      │
│  │  └────────────────────┘  └────────────────────┘         │      │
│  └─────────────────────────────────────────────────────────┘      │
│                                                                    │
└────────────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────────────┐
│                    PYTHON REFLECTION ENGINE                         │
│                   (Chaquopy Integration)                            │
├────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  ┌─────────────────────────────────────────────────────────┐       │
│  │           reflection_engine.py (Pure Functions)          │       │
│  │                                                           │       │
│  │  • detect_repeated_themes()                              │       │
│  │  • detect_emotional_trends()                             │       │
│  │  • detect_avoidance_language()                           │       │
│  │  • generate_daily_summary()                              │       │
│  │  • generate_weekly_digest()                              │       │
│  │  • generate_reflection_question()                        │       │
│  │                                                           │       │
│  │  ✓ No ML Training                                        │       │
│  │  ✓ No External Calls                                     │       │
│  │  ✓ Pure Functional                                       │       │
│  └─────────────────────────────────────────────────────────┘       │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────┐       │
│  │        test_reflection_engine.py (pytest)                │       │
│  │                                                           │       │
│  │  • TestPatternDetection                                  │       │
│  │  • TestEmotionalTrends                                   │       │
│  │  • TestAvoidanceDetection                                │       │
│  │  • TestPrivacyAndConsent                                 │       │
│  └─────────────────────────────────────────────────────────┘       │
│                                                                     │
└────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Data Flow Patterns

### 1. Creating a Journal Entry

```
User Action
    ↓
[JournalScreen] User types content
    ↓
[JournalViewModel] updateContent("...")
    ↓
[JournalViewModel] saveCurrentEntry()
    ↓
[CreateJournalEntryUseCase] invoke(entry)
    ↓
[JournalRepository] createEntry(entry)
    ↓
[JournalRepositoryImpl] (maps domain → entity)
    ↓
[JournalDao] insertEntry(entity)
    ↓
[Room Database] INSERT INTO journal_entries
    ↓
[Flow emission] Database change triggers Flow
    ↓
[JournalRepository] getAllEntries() emits new list
    ↓
[JournalViewModel] State updates with new entry
    ↓
[JournalScreen] UI recomposes with updated state
```

---

### 2. Generating Daily Reflection

```
9 PM Daily (WorkManager Scheduled)
    ↓
[DailyReflectionWorker] doWork()
    ↓
[JournalRepository] getEntriesInRange(today)
    ↓
[Python Engine] generate_daily_summary(entries)
    ↓
[Reflection Model] Created with summary content
    ↓
[ReflectionRepository] createReflection(reflection)
    ↓
[Room Database] INSERT INTO reflections
    ↓
[Flow emission] New reflection available
    ↓
[TimelineViewModel] Timeline updates automatically
    ↓
[TimelineScreen] User sees new reflection next visit
```

---

### 3. Deleting with Consent

```
User Action
    ↓
[JournalScreen] User clicks delete button
    ↓
[DeleteConfirmationDialog] Shows "Are you sure?"
    ↓
User confirms
    ↓
[JournalViewModel] deleteEntry(id, userConsent = true)
    ↓
[DeleteJournalEntryUseCase] invoke(id, consent)
    ↓
[Consent Check] if (!consent) → FAIL
    ↓
[JournalRepository] deleteEntryById(id)
    ↓
[JournalDao] DELETE FROM journal_entries WHERE id = ?
    ↓
[Flow emission] Database change triggers Flow
    ↓
[JournalViewModel] State updates (entry removed)
    ↓
[JournalScreen] UI recomposes (entry gone)
```

---

## 🎨 Design Patterns Applied

### 1. Repository Pattern
```
┌─────────────────────────────────────┐
│  JournalRepository (interface)      │  ← Domain Layer
└─────────────┬───────────────────────┘
              │ implements
              ▼
┌─────────────────────────────────────┐
│  JournalRepositoryImpl              │  ← Data Layer
│  - journalDao: JournalDao           │
│  + getAllEntries(): Flow<List>      │
└─────────────────────────────────────┘
```
**Benefit**: Domain doesn't know about Room/SQLite

---

### 2. Adapter Pattern (Mapper)
```
Domain Model (JournalEntry)
    ↕ (Mapper)
Data Model (JournalEntryEntity)

JournalEntryMapper {
    toDomain(entity) → JournalEntry
    toEntity(domain) → JournalEntryEntity
}
```
**Benefit**: Clean separation, easy to change persistence

---

### 3. Command Pattern (Use Cases)
```
interface UseCase<Input, Output> {
    suspend operator fun invoke(input: Input): Output
}

CreateJournalEntryUseCase : UseCase<JournalEntry, Result<Long>>
DeleteJournalEntryUseCase : UseCase<DeleteParams, Result<Unit>>
```
**Benefit**: Encapsulated business logic, testable in isolation

---

### 4. Observer Pattern (Flow)
```
Repository emits Flow<List<JournalEntry>>
    ↓
ViewModel collects and transforms to StateFlow
    ↓
Compose UI observes StateFlow
    ↓
UI automatically recomposes on state change
```
**Benefit**: Reactive, automatic UI updates

---

### 5. MVVM (Model-View-ViewModel)
```
View (Compose) ←observes← ViewModel ←uses← Model (Repository)
     │                         ↑
     └──────sends events───────┘
```
**Benefit**: Separation of concerns, testable ViewModels

---

## 🧪 Testing Architecture

### Test Pyramid

```
         ┌─────────┐
         │   E2E   │  ← Few, slow, expensive
         │  Tests  │
         └─────────┘
        /           \
       /             \
      ┌───────────────┐
      │ Integration   │  ← Some, medium speed
      │    Tests      │
      └───────────────┘
     /                 \
    /                   \
   ┌─────────────────────┐
   │     Unit Tests      │  ← Many, fast, cheap
   │   (TDD Approach)    │
   └─────────────────────┘
```

### Test Coverage by Layer

```
Presentation Layer
├── JournalViewModelTest (8 tests)
├── TimelineViewModelTest (5 tests)
└── SettingsViewModelTest (planned)

Domain Layer
├── CreateJournalEntryUseCaseTest (planned)
├── DeleteAllDataUseCaseTest (3 tests)
└── ExportDataUseCaseTest (planned)

Data Layer
├── RepositoryTests (planned - integration)
└── MapperTests (planned - unit)

Python Engine
└── test_reflection_engine.py (15+ tests)
```

---

## 🔒 Privacy & Security Architecture

```
┌────────────────────────────────────────────────────────┐
│                   USER DEVICE ONLY                      │
│                  (No Cloud Services)                    │
├────────────────────────────────────────────────────────┤
│                                                         │
│  ┌──────────────────────────────────────────────┐     │
│  │     Application Memory (Unencrypted)         │     │
│  │  - ViewModels, UI State, Temp Data           │     │
│  └──────────────────┬───────────────────────────┘     │
│                     │                                   │
│                     ▼                                   │
│  ┌──────────────────────────────────────────────┐     │
│  │    Encrypted SQLite Database (SQLCipher)     │     │
│  │  - All persistent data encrypted at rest     │     │
│  │  - Passphrase required on app launch         │     │
│  └──────────────────────────────────────────────┘     │
│                                                         │
│  ┌──────────────────────────────────────────────┐     │
│  │    Local Audio Files (Device Storage)        │     │
│  │  - Voice notes stored locally only            │     │
│  │  - No cloud upload                            │     │
│  └──────────────────────────────────────────────┘     │
│                                                         │
│  ┌──────────────────────────────────────────────┐     │
│  │    Python Reflection Engine (Local Only)     │     │
│  │  - No network imports                         │     │
│  │  - Pure functions, no side effects            │     │
│  │  - Runs entirely on device                    │     │
│  └──────────────────────────────────────────────┘     │
│                                                         │
│  ┌──────────────────────────────────────────────┐     │
│  │        Consent Gates (Everywhere)            │     │
│  │  - Delete requires explicit consent           │     │
│  │  - Export requires explicit consent           │     │
│  │  - Nuclear delete requires confirmation text  │     │
│  └──────────────────────────────────────────────┘     │
│                                                         │
└────────────────────────────────────────────────────────┘

        ✗ No Cloud ✗ No Telemetry ✗ No Analytics
        ✓ Local-First ✓ Privacy-First ✓ User-Owned
```

---

## 📦 Module Dependencies

```
app
 ├─ domain (no external dependencies)
 │   └─ Pure Kotlin models & interfaces
 │
 ├─ data (depends on domain)
 │   ├─ Room
 │   ├─ SQLCipher
 │   └─ WorkManager
 │
 ├─ presentation (depends on domain)
 │   ├─ Compose
 │   ├─ ViewModel
 │   └─ Lifecycle
 │
 └─ python (no Android dependencies)
     └─ Pure Python 3 stdlib
```

**Dependency Rule**: Inner circles don't know about outer circles

---

This architecture ensures:
- ✅ Clean separation of concerns
- ✅ Testability at every layer
- ✅ Privacy-first design
- ✅ Local-first operation
- ✅ Maintainability and scalability
