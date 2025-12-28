# ReflectAI v1.0 - Manual Smoke Test Checklist

**Duration**: ~10 minutes  
**Required**: Debug APK (app/build/outputs/apk/debug/app-debug.apk)  
**Device**: Android emulator or physical device (API 26+)

---

## Pre-Test Setup

- [ ] Build debug APK: `./gradlew assembleDebug`
- [ ] Install APK: `adb install app/build/outputs/apk/debug/app-debug.apk`
- [ ] Launch app
- [ ] Verify app opens to Journal screen (bottom nav shows 3 tabs)

---

## Test 1: Journal Entry Creation (Core Flow)

### Steps:
1. Tap **+** FAB button on Journal screen
2. CreateEntryDialog opens
3. Type in content field: "Test entry for smoke test"
4. Select mood: Tap "good" chip
5. Type tags: "test, smoke"
6. Tap **Save**

### Expected:
- [x] Dialog closes
- [x] New entry appears in list with:
  - Content: "Test entry for smoke test"
  - Mood chip: "Good"
  - Tags: "test", "smoke"
  - Timestamp: Current date/time

---

## Test 2: Voice Note Record + Playback

### Steps:
1. Tap **+** FAB
2. In dialog, tap "Add Voice Note"
3. Grant microphone permission if prompted
4. VoiceRecorder appears with 🎙 button
5. Tap 🎙 to record
6. Speak for 3 seconds: "This is a voice test"
7. Tap ⏹ to stop
8. See "✓ Voice note attached"
9. Tap **Save**
10. Entry appears in list
11. Tap **▶️** play button on entry

### Expected:
- [x] Recording starts/stops without crash
- [x] Entry saves with voice player visible
- [x] Voice note plays back (hear your voice)
- [x] Progress bar moves during playback
- [x] Duration shows (e.g., "0:03")

---

## Test 3: Daily Reflection Generation

### Steps:
1. Tap **Settings** tab (bottom nav)
2. Scroll to "Reflections" card
3. Tap "Generate Daily Reflection Now"
4. Wait for loading spinner
5. See success message: "Daily reflection generated successfully"
6. Tap **Timeline** tab
7. Scroll to find reflection item

### Expected:
- [x] Button shows loading state
- [x] Success message appears (green card)
- [x] Timeline shows reflection with:
  - Type: "DAILY SUMMARY"
  - Timestamp: Current date/time
  - Content mentions entry count (e.g., "Today you wrote 2 entries")
  - Different background color (secondaryContainer)

---

## Test 4: Weekly Digest Generation

### Steps:
1. In **Settings** tab
2. Tap "Generate Weekly Digest Now"
3. Wait for loading spinner
4. See success message: "Weekly digest generated successfully"
5. Go to **Timeline** tab
6. Scroll to find weekly digest

### Expected:
- [x] Button shows loading state
- [x] Success message appears
- [x] Timeline shows digest with:
  - Type: "WEEKLY DIGEST"
  - Content mentions week summary (e.g., "This week you created X entries")
  - Distinct from daily reflection

---

## Test 5: Timeline Filter

### Steps:
1. In **Timeline** tab
2. Tap "GOOD" mood filter chip
3. Observe filtered list
4. Tap "Clear" chip

### Expected:
- [x] Only entries with "GOOD" mood show
- [x] Reflections still show (no mood filter)
- [x] "Clear" chip appears when filtered
- [x] Tapping "Clear" shows all items again

---

## Test 6: Export JSON

### Steps:
1. Go to **Settings** tab
2. Tap "Export Data"
3. Wait briefly
4. Scroll to see "Exported Data" card

### Expected:
- [x] JSON appears in card below button
- [x] JSON contains array with entries
- [x] Each entry has: id, content, timestamp, mood, tags
- [x] Valid JSON format (starts with `[`, ends with `]`)

---

## Test 7: Delete Single Entry (With Consent)

### Steps:
1. Go to **Journal** tab
2. Find first entry in list
3. Tap "Delete" button on entry
4. Confirmation dialog appears
5. Tap "Delete" (confirm button)

### Expected:
- [x] Dialog shows: "Delete Entry" title
- [x] Dialog text warns: "cannot be undone"
- [x] Confirm button is red
- [x] After confirm: Entry disappears from list
- [x] No crash

---

## Test 8: Delete All Data (Double Consent Gate)

### Steps:
1. Go to **Settings** tab
2. Tap "Delete All Data" (red button)
3. Dialog appears
4. TextField shows: "Type DELETE to confirm"
5. Type: "DELETE" (all caps)
6. Observe "Delete" button enables
7. Tap "Delete"

### Expected:
- [x] Button disabled until "DELETE" typed
- [x] After confirm: All data deleted
- [x] Stats show 0 entries
- [x] Go to Journal tab: Empty state or no entries
- [x] Go to Timeline tab: Empty or only reflections remain
- [x] No crash

---

## Test 9: Navigation Persistence

### Steps:
1. Tap **Journal** tab → see active highlight
2. Tap **Timeline** tab → see active highlight
3. Tap **Settings** tab → see active highlight
4. Return to **Journal** tab

### Expected:
- [x] Bottom nav shows correct active state
- [x] Screen content switches correctly
- [x] No flicker or reload
- [x] Icons and labels correct for each tab

---

## Test 10: Empty State Handling

### Steps:
1. After delete all (Test 8), go to **Journal** tab
2. Tap **+** FAB
3. Try to save with empty content
4. Tap **Timeline** tab (should show empty or only reflections)

### Expected:
- [x] Journal shows no entries or empty message
- [x] Create dialog Save button disabled when content empty
- [x] Timeline shows only reflections (if any) or empty state
- [x] No crashes on empty data

---

## Pass Criteria

**PASS if all 10 tests succeed**  
**FAIL if any crashes, data loss, or consent bypasses occur**

---

## Failure Reporting

If any test fails, report:
1. Test number that failed
2. Device info (API level, manufacturer)
3. Logcat excerpt (use `adb logcat | grep -i reflect`)
4. Steps to reproduce
5. Screenshot of failure state

---

## Sign-Off

- [ ] All 10 tests passed
- [ ] No crashes observed
- [ ] Consent gates enforced
- [ ] Voice playback audible
- [ ] JSON export valid
- [ ] Timeline shows all item types

**Tester Name**: ___________________  
**Date**: ___________________  
**Device**: ___________________  
**Result**: PASS / FAIL

---

**Ready for Production**: ✅ YES / ❌ NO
