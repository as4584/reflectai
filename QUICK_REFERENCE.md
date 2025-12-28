# ReflectAI Quick Reference

## 📂 Project Structure at a Glance

```
reflectAi/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/reflectai/
│   │   │   │   ├── domain/          # Business logic (no Android deps)
│   │   │   │   ├── data/            # Data sources (Room, repos)
│   │   │   │   └── presentation/    # UI (Compose, ViewModels)
│   │   │   ├── python/              # Reflection engine
│   │   │   └── AndroidManifest.xml
│   │   ├── test/                    # Unit tests
│   │   └── androidTest/             # Instrumentation tests
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── readme.md                        # Original specification
├── IMPLEMENTATION.md                # What was built
├── ARCHITECTURE.md                  # How it's structured
├── TESTING.md                       # How to test
└── BUILD_COMPLETE.md               # Final summary
```

---

## 🚀 Quick Commands

### Build & Test
```bash
# Build the project
./gradlew build

# Run Kotlin unit tests
./gradlew test

# Run Python tests
cd app/src/main/python && pytest test_reflection_engine.py -v

# Run specific test
./gradlew test --tests "JournalViewModelTest"

# Generate coverage report
./gradlew testDebugUnitTest jacocoTestReport
```

---

## 🧩 Key Components

### Domain Layer (Pure Business Logic)
| Component | Purpose |
|-----------|---------|
| `JournalEntry` | Core journal data model |
| `Reflection` | Generated insights |
| `TimelineItem` | Unified timeline view |
| `JournalRepository` | Data access interface |
| `CreateJournalEntryUseCase` | Business logic for creating entries |

### Data Layer (Implementation)
| Component | Purpose |
|-----------|---------|
| `JournalEntryEntity` | Room database table |
| `JournalDao` | Database operations |
| `JournalRepositoryImpl` | Repository implementation |
| `ReflectDatabase` | Encrypted SQLite database |
| `DailyReflectionWorker` | Scheduled daily summary |

### Presentation Layer (UI)
| Component | Purpose |
|-----------|---------|
| `JournalScreen` | Compose UI for journals |
| `JournalViewModel` | State management |
| `JournalUiState` | Immutable UI state |

### Python Engine
| Function | Purpose |
|----------|---------|
| `detect_repeated_themes()` | Find recurring words |
| `detect_emotional_trends()` | Mood analysis |
| `generate_daily_summary()` | Daily reflection |
| `generate_weekly_digest()` | Weekly insights |

---

## 🎨 Design Patterns Quick Reference

### Repository Pattern
```kotlin
// Domain defines interface
interface JournalRepository {
    fun getAllEntries(): Flow<List<JournalEntry>>
}

// Data implements
class JournalRepositoryImpl(
    private val dao: JournalDao
) : JournalRepository {
    override fun getAllEntries() = dao.getAllEntries()
        .map { entities -> entities.map { mapper.toDomain(it) } }
}
```

### Command Pattern (Use Cases)
```kotlin
class CreateJournalEntryUseCase(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(entry: JournalEntry): Result<Long> {
        return try {
            Result.success(repository.createEntry(entry))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### MVVM Pattern
```kotlin
class JournalViewModel(
    private val getEntries: GetJournalEntriesUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(JournalUiState())
    val state: StateFlow<JournalUiState> = _state.asStateFlow()
    
    fun loadEntries() {
        viewModelScope.launch {
            getEntries().collect { entries ->
                _state.update { it.copy(entries = entries) }
            }
        }
    }
}
```

---

## 🔐 Privacy Checklist

- ✅ Encrypted database (SQLCipher)
- ✅ No cloud sync
- ✅ No background capture
- ✅ Consent required for deletion
- ✅ Exportable data (JSON)
- ✅ No network calls in Python engine
- ✅ Pure functions (no side effects)
- ✅ Local-first architecture

---

## 🧪 Testing Quick Reference

### Writing a ViewModel Test
```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class MyViewModelTest {
    
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }
    
    @Test
    fun `test case description`() = runTest {
        // Given
        val mockData = ...
        
        // When
        viewModel.doSomething()
        advanceUntilIdle()
        
        // Then
        assertEquals(expected, viewModel.state.value.property)
    }
}
```

### Writing a Python Test
```python
def test_function_behavior(self):
    """Test description"""
    # Given
    entries = [JournalEntry(...)]
    
    # When
    result = function_to_test(entries)
    
    # Then
    assert result is not None
    assert len(result) > 0
```

---

## 📊 File Count Summary

| Category | Count |
|----------|-------|
| Domain Models | 4 |
| Domain Repositories | 3 |
| Use Cases | 6 |
| Data Entities | 3 |
| DAOs | 3 |
| Repository Impls | 3 |
| ViewModels | 3 |
| Compose Screens | 3 |
| Python Modules | 2 |
| Test Suites | 4 |
| Config Files | 5 |
| Documentation | 5 |
| **TOTAL** | **45+** |

---

## 🎯 Core Principles

### 1. Clean Architecture
```
Presentation → Domain ← Data
     ↓           ↑
  Depends on interfaces defined in Domain
```

### 2. Dependency Rule
Inner circles don't depend on outer circles:
```
Domain (center) → No external dependencies
Data (middle) → Depends on Domain
Presentation (outer) → Depends on Domain
```

### 3. Unidirectional Data Flow
```
User Action → ViewModel → Use Case → Repository → Database
                ↓
         State Update
                ↓
          UI Recomposes
```

---

## 🚦 Next Steps to Build

1. **Add Hilt Dependency Injection**
   ```kotlin
   @HiltAndroidApp
   class ReflectAiApplication : Application()
   
   @Module
   @InstallIn(SingletonComponent::class)
   object DatabaseModule {
       @Provides
       fun provideDatabase(context: Context): ReflectDatabase
   }
   ```

2. **Set up Navigation**
   ```kotlin
   NavHost(navController, startDestination = "journal") {
       composable("journal") { JournalScreen() }
       composable("timeline") { TimelineScreen() }
       composable("settings") { SettingsScreen() }
   }
   ```

3. **Configure Chaquopy**
   ```gradle
   python {
       buildPython("/usr/bin/python3")
       pip {
           install("pytest")
       }
   }
   ```

4. **Add Resources**
   - strings.xml
   - themes.xml
   - ic_launcher.png

5. **Build APK**
   ```bash
   ./gradlew assembleDebug
   ```

---

## 💡 Pro Tips

### Performance
- Use `Flow` for reactive updates (automatic)
- Use `LazyColumn` for long lists (virtualized)
- Use `remember` for expensive calculations

### Privacy
- Always require explicit consent for data operations
- Keep Python engine pure (no I/O)
- Encrypt database with user passphrase

### Testing
- Write tests BEFORE implementation (TDD)
- Use descriptive test names (documents behavior)
- Mock external dependencies (isolation)

### Architecture
- Keep domain layer pure Kotlin (portable)
- Use mappers between layers (flexibility)
- Inject dependencies (testability)

---

## 📞 Common Questions

**Q: Why Clean Architecture?**  
A: Separation of concerns, testability, maintainability, platform independence.

**Q: Why Repository Pattern?**  
A: Abstracts data sources, easy to swap implementations, testable in isolation.

**Q: Why Use Cases?**  
A: Encapsulates business logic, reusable, testable, clear intent.

**Q: Why Python for reflection engine?**  
A: Easier NLP/pattern detection, no ML framework bloat, testable with pytest.

**Q: Why local-first?**  
A: Privacy, user ownership, no cloud costs, works offline.

---

## 🔗 Key Dependencies

```kotlin
// Compose
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")

// Room
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// WorkManager
implementation("androidx.work:work-runtime-ktx:2.9.0")

// Chaquopy (Python)
implementation("com.chaquo.python:gradle:14.0.2")

// Testing
testImplementation("junit:junit:4.13.2")
testImplementation("io.mockk:mockk:1.13.8")
```

---

## 🎓 Learning Resources

This codebase demonstrates:
- Clean Architecture (Uncle Bob)
- SOLID Principles
- TDD Methodology
- Reactive Programming (Flow)
- Modern Android (Compose, ViewModel)
- Privacy-First Design

Study the code to learn professional Android development patterns.

---

## ✨ Project Philosophy

> **"ReflectAI v1 is a mirror, not a machine."**

Every component respects:
- **Clarity** over complexity
- **Consent** over convenience
- **Agency** over automation

---

This quick reference should help navigate the codebase efficiently. For detailed explanations, see the full documentation files.
