"""
Pytest tests for ReflectAI Reflection Engine
TDD: Tests written to ensure pure functional behavior
"""

import pytest
from datetime import datetime, timedelta
from reflection_engine import (
    JournalEntry, MoodType, ReflectionType,
    detect_repeated_themes, detect_emotional_trends,
    detect_avoidance_language, generate_daily_summary,
    generate_weekly_digest, generate_reflection_question
)


class TestPatternDetection:
    """Test pattern detection functions"""
    
    def test_detect_repeated_themes_empty_entries(self):
        """Empty entries should return empty patterns"""
        patterns = detect_repeated_themes([])
        assert patterns == []
    
    def test_detect_repeated_themes_single_occurrence(self):
        """Single occurrence should not create pattern"""
        entries = [
            JournalEntry(1, "I went to work today", datetime.now(), None, [])
        ]
        patterns = detect_repeated_themes(entries, min_occurrences=2)
        assert len(patterns) == 0
    
    def test_detect_repeated_themes_multiple_occurrences(self):
        """Multiple occurrences should detect pattern"""
        now = datetime.now()
        entries = [
            JournalEntry(1, "I feel anxious about work", now, None, []),
            JournalEntry(2, "Work is making me anxious again", now, None, []),
            JournalEntry(3, "Another anxious day at work", now, None, [])
        ]
        patterns = detect_repeated_themes(entries, min_occurrences=2)
        
        # Should detect "work" and "anxious" as patterns
        assert len(patterns) >= 2
        themes = [p.theme for p in patterns]
        assert "work" in themes
        assert "anxious" in themes
    
    def test_detect_repeated_themes_confidence_levels(self):
        """Pattern confidence should scale with frequency"""
        now = datetime.now()
        entries = [
            JournalEntry(i, f"stress level {i}", now, None, [])
            for i in range(1, 11)
        ]
        patterns = detect_repeated_themes(entries)
        
        # "stress" appears in all entries - should be HIGH confidence
        stress_pattern = next((p for p in patterns if p.theme == "stress"), None)
        assert stress_pattern is not None
        assert stress_pattern.confidence == "HIGH"
        assert stress_pattern.occurrences == 10


class TestEmotionalTrends:
    """Test emotional trend detection"""
    
    def test_detect_emotional_trends_empty(self):
        """Empty entries should return empty distribution"""
        trends = detect_emotional_trends([])
        assert trends["distribution"] == {}
        assert trends["trend"] == "STABLE"
    
    def test_detect_emotional_trends_distribution(self):
        """Should calculate mood distribution correctly"""
        now = datetime.now()
        entries = [
            JournalEntry(1, "Great day", now, MoodType.GREAT, []),
            JournalEntry(2, "Good day", now, MoodType.GOOD, []),
            JournalEntry(3, "Another great day", now, MoodType.GREAT, []),
        ]
        trends = detect_emotional_trends(entries)
        
        # 2 GREAT (66.67%), 1 GOOD (33.33%)
        assert trends["distribution"]["GREAT"] > 60
        assert trends["distribution"]["GOOD"] > 30
    
    def test_detect_emotional_trends_improving(self):
        """Should detect improving trend"""
        now = datetime.now()
        entries = [
            # First half: low moods
            JournalEntry(1, "Difficult", now, MoodType.DIFFICULT, []),
            JournalEntry(2, "Low", now, MoodType.LOW, []),
            # Second half: high moods
            JournalEntry(3, "Good", now, MoodType.GOOD, []),
            JournalEntry(4, "Great", now, MoodType.GREAT, []),
        ]
        trends = detect_emotional_trends(entries)
        assert trends["trend"] == "IMPROVING"
    
    def test_detect_emotional_trends_declining(self):
        """Should detect declining trend"""
        now = datetime.now()
        entries = [
            # First half: high moods
            JournalEntry(1, "Great", now, MoodType.GREAT, []),
            JournalEntry(2, "Good", now, MoodType.GOOD, []),
            # Second half: low moods
            JournalEntry(3, "Low", now, MoodType.LOW, []),
            JournalEntry(4, "Difficult", now, MoodType.DIFFICULT, []),
        ]
        trends = detect_emotional_trends(entries)
        assert trends["trend"] == "DECLINING"


class TestAvoidanceDetection:
    """Test avoidance language detection"""
    
    def test_detect_avoidance_language_none(self):
        """No avoidance language should return empty"""
        entries = [
            JournalEntry(1, "I decided to go for a walk", datetime.now(), None, [])
        ]
        reflections = detect_avoidance_language(entries)
        assert len(reflections) == 0
    
    def test_detect_avoidance_language_detected(self):
        """Should detect uncertain language patterns"""
        entries = [
            JournalEntry(1, "I should probably do something", datetime.now(), None, []),
            JournalEntry(2, "Maybe I will try later", datetime.now(), None, []),
            JournalEntry(3, "I don't know what to do", datetime.now(), None, [])
        ]
        reflections = detect_avoidance_language(entries)
        
        assert len(reflections) == 1
        assert reflections[0].type == ReflectionType.PATTERN_INSIGHT
        assert "uncertain language" in reflections[0].content.lower()
        assert len(reflections[0].related_entry_ids) >= 2


class TestDailySummary:
    """Test daily summary generation"""
    
    def test_generate_daily_summary_empty(self):
        """Empty entries should return None"""
        summary = generate_daily_summary([])
        assert summary is None
    
    def test_generate_daily_summary_single_entry(self):
        """Should generate summary for single entry"""
        entries = [
            JournalEntry(1, "Today was good", datetime.now(), MoodType.GOOD, [])
        ]
        summary = generate_daily_summary(entries)
        
        assert summary is not None
        assert summary.type == ReflectionType.DAILY_SUMMARY
        assert "1 entry" in summary.content
        assert "good" in summary.content.lower()
    
    def test_generate_daily_summary_multiple_entries(self):
        """Should generate summary for multiple entries"""
        entries = [
            JournalEntry(1, "Morning journal", datetime.now(), None, []),
            JournalEntry(2, "Evening reflection", datetime.now(), None, [])
        ]
        summary = generate_daily_summary(entries)
        
        assert summary is not None
        assert "2 entries" in summary.content


class TestWeeklyDigest:
    """Test weekly digest generation"""
    
    def test_generate_weekly_digest_with_patterns(self):
        """Should include patterns in digest"""
        now = datetime.now()
        entries = [
            JournalEntry(i, f"Work stress meeting {i}", now - timedelta(days=i), None, [])
            for i in range(7)
        ]
        digest = generate_weekly_digest(entries)
        
        assert digest is not None
        assert digest.type == ReflectionType.WEEKLY_DIGEST
        assert "7 journal entries" in digest.content
        assert "themes" in digest.content.lower()
    
    def test_generate_weekly_digest_includes_trends(self):
        """Should include emotional trends in digest"""
        now = datetime.now()
        entries = [
            JournalEntry(i, f"Entry {i}", now, MoodType.GOOD, [])
            for i in range(5)
        ]
        digest = generate_weekly_digest(entries)
        
        assert digest is not None
        assert "trend" in digest.content.lower()


class TestReflectionQuestions:
    """Test reflection question generation"""
    
    def test_generate_reflection_question_from_pattern(self):
        """Should generate question from detected pattern"""
        from reflection_engine import Pattern
        patterns = [
            Pattern(theme="anxiety", occurrences=5, entry_ids=[1, 2, 3, 4, 5], confidence="HIGH")
        ]
        
        question = generate_reflection_question(patterns)
        
        assert question is not None
        assert question.type == ReflectionType.QUESTION
        assert "anxiety" in question.content
        assert "?" in question.content  # Should be a question
        assert len(question.related_entry_ids) == 5
    
    def test_generate_reflection_question_empty_patterns(self):
        """Empty patterns should return None"""
        question = generate_reflection_question([])
        assert question is None


class TestPrivacyAndConsent:
    """Test that engine respects privacy principles"""
    
    def test_no_external_calls(self):
        """Engine should work entirely locally - no network calls"""
        # This is enforced by not importing any HTTP libraries
        import sys
        
        # Verify no requests/urllib in reflection_engine module
        import reflection_engine
        module_vars = dir(reflection_engine)
        assert 'requests' not in str(module_vars).lower()
        assert 'urllib' not in str(module_vars).lower()
    
    def test_pure_functions_no_side_effects(self):
        """All functions should be pure - no side effects"""
        entries = [
            JournalEntry(1, "Test", datetime.now(), None, [])
        ]
        
        # Call multiple times - should get same result
        result1 = detect_repeated_themes(entries)
        result2 = detect_repeated_themes(entries)
        
        # Results should be equivalent
        assert len(result1) == len(result2)


if __name__ == "__main__":
    pytest.main([__file__, "-v"])
