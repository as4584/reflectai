"""
ReflectAI Reflection Engine
Pure functional Python module for pattern detection and reflection generation
No ML training, no cloud dependencies
"""

from typing import List, Dict, Optional, Set
from dataclasses import dataclass
from datetime import datetime
from enum import Enum


class MoodType(Enum):
    GREAT = "GREAT"
    GOOD = "GOOD"
    NEUTRAL = "NEUTRAL"
    LOW = "LOW"
    DIFFICULT = "DIFFICULT"


class ReflectionType(Enum):
    DAILY_SUMMARY = "DAILY_SUMMARY"
    WEEKLY_DIGEST = "WEEKLY_DIGEST"
    PATTERN_INSIGHT = "PATTERN_INSIGHT"
    GENTLE_PROMPT = "GENTLE_PROMPT"
    QUESTION = "QUESTION"


@dataclass
class JournalEntry:
    """Journal entry data structure"""
    id: int
    content: str
    timestamp: datetime
    mood: Optional[MoodType]
    tags: List[str]


@dataclass
class Pattern:
    """Detected pattern data structure"""
    theme: str
    occurrences: int
    entry_ids: List[int]
    confidence: str  # LOW, MEDIUM, HIGH


@dataclass
class Reflection:
    """Generated reflection data structure"""
    type: ReflectionType
    content: str
    related_entry_ids: List[int]


def detect_repeated_themes(entries: List[JournalEntry], min_occurrences: int = 2) -> List[Pattern]:
    """
    Detect repeated themes in journal entries using simple keyword frequency
    Rule-based approach, not ML
    """
    if not entries:
        return []
    
    # Extract common words (excluding stop words)
    stop_words = {'the', 'a', 'an', 'and', 'or', 'but', 'in', 'on', 'at', 'to', 'for', 'of', 'with', 'by', 'from', 'as', 'is', 'was', 'are', 'were', 'been', 'be', 'have', 'has', 'had', 'do', 'does', 'did', 'will', 'would', 'could', 'should', 'may', 'might', 'must', 'can', 'i', 'you', 'he', 'she', 'it', 'we', 'they', 'my', 'your', 'his', 'her', 'its', 'our', 'their'}
    
    word_entry_map: Dict[str, List[int]] = {}
    
    for entry in entries:
        words = entry.content.lower().split()
        unique_words = set(word for word in words if word not in stop_words and len(word) > 3)
        
        for word in unique_words:
            if word not in word_entry_map:
                word_entry_map[word] = []
            word_entry_map[word].append(entry.id)
    
    # Find patterns (words appearing in multiple entries)
    patterns = []
    for word, entry_ids in word_entry_map.items():
        unique_entries = list(set(entry_ids))
        occurrences = len(unique_entries)
        
        if occurrences >= min_occurrences:
            confidence = _calculate_confidence(occurrences, len(entries))
            patterns.append(Pattern(
                theme=word,
                occurrences=occurrences,
                entry_ids=unique_entries,
                confidence=confidence
            ))
    
    # Sort by occurrences descending
    patterns.sort(key=lambda p: p.occurrences, reverse=True)
    return patterns


def detect_emotional_trends(entries: List[JournalEntry]) -> Dict[str, any]:
    """
    Detect emotional trends over time
    Returns mood distribution and trend direction
    """
    if not entries:
        return {"distribution": {}, "trend": "STABLE"}
    
    mood_counts = {mood: 0 for mood in MoodType}
    
    for entry in entries:
        if entry.mood:
            mood_counts[entry.mood] += 1
    
    total = sum(mood_counts.values())
    distribution = {mood.value: count / total * 100 if total > 0 else 0 
                   for mood, count in mood_counts.items()}
    
    # Simple trend detection: compare first half vs second half
    if len(entries) >= 4:
        midpoint = len(entries) // 2
        first_half = entries[:midpoint]
        second_half = entries[midpoint:]
        
        first_avg = _calculate_mood_score(first_half)
        second_avg = _calculate_mood_score(second_half)
        
        if second_avg > first_avg + 0.5:
            trend = "IMPROVING"
        elif second_avg < first_avg - 0.5:
            trend = "DECLINING"
        else:
            trend = "STABLE"
    else:
        trend = "INSUFFICIENT_DATA"
    
    return {
        "distribution": distribution,
        "trend": trend
    }


def detect_avoidance_language(entries: List[JournalEntry]) -> List[Reflection]:
    """
    Detect avoidance or minimizing language patterns
    e.g., "I should", "maybe", "probably", "I don't know"
    """
    avoidance_patterns = [
        "i should", "i need to", "i have to", "i must",
        "maybe", "probably", "i think", "kind of", "sort of",
        "i don't know", "i'm not sure", "whatever", "it's fine"
    ]
    
    entries_with_avoidance = []
    
    for entry in entries:
        content_lower = entry.content.lower()
        for pattern in avoidance_patterns:
            if pattern in content_lower:
                entries_with_avoidance.append(entry.id)
                break
    
    if len(entries_with_avoidance) >= 2:
        return [Reflection(
            type=ReflectionType.PATTERN_INSIGHT,
            content=f"You've used uncertain language in {len(entries_with_avoidance)} recent entries. What might you be avoiding deciding?",
            related_entry_ids=entries_with_avoidance
        )]
    
    return []


def generate_daily_summary(entries: List[JournalEntry]) -> Optional[Reflection]:
    """
    Generate a daily summary reflection
    Rule-based, not AI-generated prose
    """
    if not entries:
        return None
    
    word_count = sum(len(entry.content.split()) for entry in entries)
    avg_words = word_count // len(entries)
    
    mood_summary = ""
    if entries[0].mood:
        mood_summary = f" Your mood was {entries[0].mood.value.lower()}."
    
    content = f"You wrote {len(entries)} {'entry' if len(entries) == 1 else 'entries'} today ({avg_words} words average).{mood_summary}"
    
    return Reflection(
        type=ReflectionType.DAILY_SUMMARY,
        content=content,
        related_entry_ids=[e.id for e in entries]
    )


def generate_weekly_digest(entries: List[JournalEntry]) -> Optional[Reflection]:
    """
    Generate a weekly digest reflection
    """
    if not entries:
        return None
    
    patterns = detect_repeated_themes(entries, min_occurrences=2)
    trends = detect_emotional_trends(entries)
    
    content_parts = [
        f"This week you created {len(entries)} journal entries.",
    ]
    
    if patterns:
        top_themes = [p.theme for p in patterns[:3]]
        content_parts.append(f"Recurring themes: {', '.join(top_themes)}.")
    
    if trends["trend"] != "INSUFFICIENT_DATA":
        content_parts.append(f"Emotional trend: {trends['trend'].lower()}.")
    
    return Reflection(
        type=ReflectionType.WEEKLY_DIGEST,
        content=" ".join(content_parts),
        related_entry_ids=[e.id for e in entries]
    )


def generate_reflection_question(patterns: List[Pattern]) -> Optional[Reflection]:
    """
    Generate a reflection question based on detected patterns
    Hypothesis, not truth
    """
    if not patterns:
        return None
    
    top_pattern = patterns[0]
    
    questions = [
        f"You've written about '{top_pattern.theme}' {top_pattern.occurrences} times. What does this reveal?",
        f"The word '{top_pattern.theme}' appears often. What pattern might this be pointing to?",
        f"'{top_pattern.theme}' keeps coming up. What are you not noticing?"
    ]
    
    # Simple rotation based on entry count
    question = questions[top_pattern.occurrences % len(questions)]
    
    return Reflection(
        type=ReflectionType.QUESTION,
        content=question,
        related_entry_ids=top_pattern.entry_ids
    )


def _calculate_confidence(occurrences: int, total_entries: int) -> str:
    """Calculate pattern confidence level"""
    ratio = occurrences / total_entries if total_entries > 0 else 0
    
    if ratio >= 0.5:
        return "HIGH"
    elif ratio >= 0.3:
        return "MEDIUM"
    else:
        return "LOW"


def _calculate_mood_score(entries: List[JournalEntry]) -> float:
    """Convert moods to numeric score for trend analysis"""
    mood_scores = {
        MoodType.GREAT: 2.0,
        MoodType.GOOD: 1.0,
        MoodType.NEUTRAL: 0.0,
        MoodType.LOW: -1.0,
        MoodType.DIFFICULT: -2.0
    }
    
    scores = [mood_scores.get(entry.mood, 0.0) for entry in entries if entry.mood]
    return sum(scores) / len(scores) if scores else 0.0
