ReflectAI — Personal OS

Source of Truth (v1 — Buildable Now)

ReflectAI is a local-first Android application that helps a user reflect on their life by capturing intentional inputs, organizing them over time, and surfacing patterns and questions, not commands.

ReflectAI is not autonomous, not clinical, and not surveillance.

1. Core Philosophy (Non-Negotiable)

Reflection > automation

Suggestions > prescriptions

User intent > passive capture

Local-first > cloud-first

Privacy is a feature, not a setting

The phone is the brain

ReflectAI exists to help answer:

“What patterns am I repeating, and what am I not noticing?”

2. What ReflectAI Is (Right Now)

ReflectAI is:

A journaling system

A timeline of self

A pattern-aware reflection assistant

A personal memory organizer

A daily / weekly insight generator

ReflectAI is NOT:

A therapist

An always-on listener

A wearable-first system

A predictive life engine

A productivity dictator

3. Closed-Loop Intelligence (Scoped to v1)

ReflectAI follows a strict loop using only currently buildable inputs.

OBSERVE (Only Intentional Inputs)

Text journals

Voice notes (user-initiated)

Mood check-ins

Manual tags

App-generated events (save, delete, reflect)

Time + date context

No:

Background mic

Location tracking

App usage scraping

Continuous recording

DECIDE (Rule-Based + Assisted Reasoning)

Detect repeated themes in journals

Detect emotional trends over time

Identify repeated avoidance language

Identify contradictions (goals vs actions)

Group memories into timelines

Track frequency, not meaning certainty

Outputs are hypotheses, not truths.

ACT (Reflection-Only Outputs)

Reflection questions

Pattern summaries

Gentle prompts

Daily summaries

Weekly insight digests

ReflectAI never:

Tells you what to do

Automates behavior

Acts without user approval

LEARN (Local Adaptation Only)

ReflectAI learns from:

User writing style

Accepted vs dismissed prompts

Reflection timing preferences

Tag usage

Learning is:

Local

Transparent

Resettable

4. Functional Modules (v1 Only)
4.1 Journal Module

Text journals

Voice note journals (audio + transcript)

Optional mood tag

Optional project / topic tags

4.2 Timeline Module

Chronological view of:

Journals

Voice notes

Reflections

Filterable by:

Date

Mood

Tag

Project

4.3 Reflection Engine

Daily reflection summary

Weekly insight digest

Pattern surfacing

Question generation

Rule-based first, AI-assisted second.

4.4 Memory Linking

Link related entries

Cluster repeated themes

Surface “this keeps coming up” insights

4.5 Consent & Control Module

Explicit user actions only

Easy deletion

No silent data collection

Exportable data (JSON)

5. Android Tech Stack (Locked for v1)
Language

Kotlin (Android app)

Python (local intelligence engine)

Android Core Libraries

Jetpack Compose — UI

ViewModel — state holder

StateFlow / Flow — reactive state

Room — SQLite database

WorkManager — daily/weekly summaries

DataStore — preferences

MediaRecorder — voice notes

BiometricPrompt — app lock (optional)

Architecture

Clean Architecture

Unidirectional data flow

Repository pattern

Adapter pattern (future-safe)

Command pattern (user actions)

Python Integration

Chaquopy — run Python on Android

pytest — test intelligence logic

Pure functions for:

Pattern detection

Trend analysis

Reflection selection

No ML training. No cloud dependency.

6. Data Architecture (v1)
Storage

Encrypted SQLite (Room)

Local audio files

Local text transcripts

Data Layers

Raw entries (immutable)

Tags & metadata

Derived insights

Reflections

Each layer is:

Auditable

Resettable

Exportable

7. UI Testing Philosophy (v1)

Test behavior, not visuals

Test state transitions

Test user intent flows

What We Test

Journal creation

Reflection display

Timeline updates

Deletion removes data

Consent blocks actions

What We Don’t Test

Fonts

Colors

Prompt wording

AI phrasing

8. Explicit Non-Goals (v1)

ReflectAI v1 will NOT include:

Wearable integration

Background audio

Emotion detection from voice

Location tracking

App usage tracking

Cloud sync

Predictive behavior modeling

These are future considerations only.

9. MVP Success Criteria

ReflectAI v1 is successful if:

User journals daily

Weekly reflections feel accurate

Patterns feel “noticed”

Trust is maintained

Data feels owned

Not if it feels “smart”.

10. Copilot Rule

If Copilot suggests:

Cloud services

Background capture

Autonomous actions

Over-engineering

→ Reject the suggestion.

This document overrides all others.

11. Next Locked Steps (Concrete)

Create repo + folders

Define Room entities

Build journal screen

Build timeline screen

Implement daily reflection

Add weekly digest

Add export/delete

No wearables. No shortcuts.

Final Note

ReflectAI v1 is a mirror, not a machine.

If a feature does not:

Increase clarity

Respect consent

Preserve agency

It does not belong.

If you want, next I can:

Generate the repo folder structure

Write Room schemas

Draft first ViewModel

Create initial tests

Write Copilot system prompt tied to this SoT

Just tell me what to lock in next.