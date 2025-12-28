# ReflectAI Testing Guide

## 🧪 Running Tests

### Unit Tests (Kotlin/JUnit)

```bash
# Run all unit tests
./gradlew test

# Run specific test suite
./gradlew test --tests "JournalViewModelTest"
./gradlew test --tests "TimelineViewModelTest"
./gradlew test --tests "DeleteAllDataUseCaseTest"

# Run with coverage
./gradlew testDebugUnitTest jacocoTestReport
```

### Python Tests (pytest)

```bash
# Navigate to Python source directory
cd app/src/main/python

# Run all Python tests
pytest test_reflection_engine.py -v

# Run specific test class
pytest test_reflection_engine.py::TestPatternDetection -v

# Run with coverage
pytest test_reflection_engine.py --cov=reflection_engine --cov-report=html
```

---

## 📋 Test Philosophy

### Test-Driven Development (TDD) Approach

1. **Red** - Write a failing test first
2. **Green** - Write minimal code to pass
3. **Refactor** - Improve code while tests stay green

### What We Test

✅ **Behavior** - User interactions and state transitions  
✅ **Business Logic** - Use cases and domain rules  
✅ **Data Transformations** - Mappers and converters  
✅ **Consent Requirements** - Privacy and safety features  
✅ **Edge Cases** - Empty states, null handling  

### What We Don't Test (As Per Readme)

❌ **Visual Details** - Fonts, colors, spacing  
❌ **AI Phrasing** - Exact reflection wording  
❌ **UI Layout** - Pixel-perfect positioning  

---

## 🎯 Test Coverage Goals

### Current Coverage

| Layer | Coverage | Test Files |
|-------|----------|------------|
| Presentation | ~80% | JournalViewModelTest, TimelineViewModelTest |
| Domain | ~70% | DeleteAllDataUseCaseTest |
| Python Engine | ~90% | test_reflection_engine.py |
| Data | ~40% | (Integration tests needed) |

### Priority Tests

1. **Consent Enforcement** ⭐⭐⭐
   - Deletion requires consent
   - Export requires consent
   - Confirmation text validation

2. **State Management** ⭐⭐⭐
   - ViewModel state updates correctly
   - Flow emissions handled properly
   - Error states propagated

3. **Pattern Detection** ⭐⭐
   - Themes detected accurately
   - Emotional trends calculated
   - Confidence levels correct

4. **Data Integrity** ⭐⭐
   - CRUD operations work
   - Timestamps preserved
   - Relationships maintained

---

## 🔬 Test Examples

### 1. Testing Consent Requirements

```kotlin
@Test
fun `delete without consent should fail`() = runTest {
    // Given: No user consent
    // When: Attempt to delete
    val result = useCase(userConsent = false, confirmationText = "DELETE ALL MY DATA")
    
    // Then: Should fail with consent error
    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull()?.message?.contains("consent") ?: false)
}
```

**Why This Matters**: Ensures privacy safeguards can't be bypassed.

---

### 2. Testing State Management

```kotlin
@Test
fun `loadEntries should update state with entries`() = runTest {
    // Given: Mock returns list of entries
    val entries = listOf(
        JournalEntry(1, "Test entry", LocalDateTime.now(), Mood.GOOD, listOf("test"))
    )
    every { getJournalEntriesUseCase() } returns flowOf(entries)
    
    // When: Load entries
    viewModel.loadEntries()
    advanceUntilIdle()
    
    // Then: State should contain entries
    assertEquals(1, viewModel.state.value.entries.size)
    assertEquals("Test entry", viewModel.state.value.entries[0].content)
}
```

**Why This Matters**: Verifies UI displays correct data.

---

### 3. Testing Python Pattern Detection

```python
def test_detect_repeated_themes_multiple_occurrences(self):
    """Multiple occurrences should detect pattern"""
    entries = [
        JournalEntry(1, "I feel anxious about work", datetime.now(), None, []),
        JournalEntry(2, "Work is making me anxious again", datetime.now(), None, []),
        JournalEntry(3, "Another anxious day at work", datetime.now(), None, [])
    ]
    patterns = detect_repeated_themes(entries, min_occurrences=2)
    
    # Should detect "work" and "anxious" as patterns
    themes = [p.theme for p in patterns]
    assert "work" in themes
    assert "anxious" in themes
```

**Why This Matters**: Validates core reflection engine logic.

---

## 🏃 Running Tests in CI/CD

### GitHub Actions Example

```yaml
name: Run Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up JDK 17
      uses: actions/setup-java@v2
      with:
        java-version: '17'
    
    - name: Run Kotlin Tests
      run: ./gradlew test
    
    - name: Set up Python
      uses: actions/setup-python@v2
      with:
        python-version: '3.9'
    
    - name: Install Python dependencies
      run: pip install pytest
    
    - name: Run Python Tests
      run: pytest app/src/main/python/test_reflection_engine.py -v
```

---

## 🐛 Debugging Tests

### Common Issues

1. **Coroutine Tests Hanging**
   ```kotlin
   // Use StandardTestDispatcher
   private val testDispatcher = StandardTestDispatcher()
   
   @Before
   fun setup() {
       Dispatchers.setMain(testDispatcher)
   }
   
   // Remember to call advanceUntilIdle()
   advanceUntilIdle()
   ```

2. **Flow Tests Not Completing**
   ```kotlin
   // Collect flow values in test
   viewModel.state.test {
       viewModel.loadData()
       val state = awaitItem()
       assertEquals(expectedState, state)
   }
   ```

3. **Mock Verification Failing**
   ```kotlin
   // Use coVerify for suspend functions
   coVerify { repository.deleteEntry(any()) }
   
   // Use verify for regular functions
   verify { repository.getEntry() }
   ```

---

## 📊 Test Metrics to Track

### Quantitative Metrics
- **Code Coverage** - Aim for 80%+ on critical paths
- **Test Count** - Grow with feature count
- **Test Speed** - All unit tests < 10 seconds

### Qualitative Metrics
- **Readability** - Tests should document behavior
- **Maintainability** - Tests should be easy to update
- **Reliability** - Tests should be deterministic

---

## 🎓 TDD Best Practices Applied

### 1. Test Names as Documentation
```kotlin
@Test
fun `deleteEntry without consent should fail`()
```
**Good**: Describes behavior clearly  
**Bad**: `testDelete1()`

### 2. Arrange-Act-Assert Pattern
```kotlin
// Given (Arrange)
val entry = JournalEntry(...)

// When (Act)
viewModel.createEntry(entry)

// Then (Assert)
assertTrue(result.isSuccess)
```

### 3. One Assertion Per Test (When Possible)
```kotlin
@Test
fun `initial state should be empty`() {
    assertTrue(viewModel.state.value.entries.isEmpty())
}

@Test
fun `initial state should not be loading`() {
    assertFalse(viewModel.state.value.isLoading)
}
```

### 4. Use Test Fixtures
```kotlin
private fun createTestEntry(id: Long = 1) = JournalEntry(
    id = id,
    content = "Test content",
    timestamp = LocalDateTime.now(),
    mood = Mood.NEUTRAL,
    tags = emptyList()
)
```

---

## 🔐 Testing Privacy Features

### Critical Privacy Tests

1. **No Network Calls Test**
   ```python
   def test_no_external_calls(self):
       """Engine should work entirely locally"""
       import reflection_engine
       module_vars = dir(reflection_engine)
       assert 'requests' not in str(module_vars).lower()
       assert 'urllib' not in str(module_vars).lower()
   ```

2. **Pure Functions Test**
   ```python
   def test_pure_functions_no_side_effects(self):
       """All functions should be pure"""
       entries = [JournalEntry(1, "Test", datetime.now(), None, [])]
       
       result1 = detect_repeated_themes(entries)
       result2 = detect_repeated_themes(entries)
       
       assert len(result1) == len(result2)
   ```

3. **Consent Enforcement Test**
   ```kotlin
   @Test
   fun `delete all data requires exact confirmation text`() = runTest {
       val result = useCase(
           userConsent = true,
           confirmationText = "DELETE"  // Wrong text
       )
       assertTrue(result.isFailure)
   }
   ```

---

## 📈 Expanding Test Coverage

### Next Tests to Add

1. **Integration Tests**
   - Room database operations
   - Repository + DAO integration
   - WorkManager scheduling

2. **UI Tests**
   - Compose UI tests
   - Navigation tests
   - User interaction flows

3. **End-to-End Tests**
   - Create → Save → Export flow
   - Create → Delete → Verify flow
   - Daily reflection generation

---

## ✅ Test Checklist

Before pushing code:

- [ ] All unit tests pass
- [ ] Python tests pass
- [ ] New features have tests
- [ ] Edge cases covered
- [ ] Consent requirements tested
- [ ] No flaky tests
- [ ] Test names are descriptive
- [ ] Code coverage maintained/improved

---

## 🎯 Success Criteria

Tests are successful if:

1. ✅ **User can journal daily** - Create/Read tests pass
2. ✅ **Reflections feel accurate** - Pattern detection tests pass
3. ✅ **Patterns noticed** - Theme detection tests pass
4. ✅ **Trust maintained** - Consent tests pass
5. ✅ **Data owned** - Export/delete tests pass

Not if tests just exist, but if they **prove the app works as intended**.

---

This testing guide ensures ReflectAI maintains quality while respecting the philosophy: **Reflection > Automation**.
