# PadippuPal Project Roadmap

**Baseline:** `Prav1525/Padippupal` @ `main@910179c` (2026-12-18)  
**Reconciled against:** [README.md](README.md), [PROJECT_CHARTER.md](PROJECT_CHARTER.md), [PROJECT_STATUS.md](PROJECT_STATUS.md), [.engineering/KNOWN_ISSUES.md](.engineering/KNOWN_ISSUES.md), [docs/CONCEPT_MASTERY.md](docs/CONCEPT_MASTERY.md), [docs/LIVE_TEACHING_DESIGN.md](docs/LIVE_TEACHING_DESIGN.md), [docs/EXAM_MASTER_SPEC.md](docs/EXAM_MASTER_SPEC.md), [docs/TUTOR_RELEASE_ACCEPTANCE.md](docs/TUTOR_RELEASE_ACCEPTANCE.md), and [assets/lesson-images/production-alignment-audit-2026-11-10.md](assets/lesson-images/production-alignment-audit-2026-11-10.md).

> **Approval & truth boundary:** This roadmap organizes planned engineering phases; it does not imply roadmap items are shipped. Every PR merge, production deployment, production database write, and public APK release requires explicit founder approval per [PROJECT_CHARTER.md](PROJECT_CHARTER.md) and [AGENTS.md](AGENTS.md).

```mermaid
flowchart LR
  P0["Phase 0: Foundation & PR Triage"] --> P1["Phase 1: Modularization & Fast Tests"]
  P1 --> P2["Phase 2: Class 6 Learner-Ready Gate"]
  P2 --> P3["Phase 3: Concept Mastery, PDF & Diary"]
  P3 --> P4["Phase 4: Curriculum Rights, Voice & Scale"]
  P4 --> P5["Phase 5: Multi-Board, Multi-Class & Parent View"]
```

---

## Phase 0 — Immediate Foundation & Open PR Triage

**Goal:** Lock in fast repeatable builds, clear open PR backlog, and land already-fixed diagram alignments cleanly.

1. **Merge Dev Environment Setup (`PR #406`):** Verify exact-head CI passes on `chore/dev-environment-setup` so every new cloud session auto-bootstraps JDK 17, Gradle 8.9, and Python suites.
2. **Add `.gitignore` Hygiene:** Ignore `.gradle/`, `app/build/`, `__pycache__/`, `.pytest_cache/`, and local SQLite files so build/test runs keep `git status` clean.
3. **Triage Open PRs (`#23`, `#259`, `#398`):** Rebase and re-verify active PRs worth keeping (`#259` Gemini image quota retry, `#23` diary-planner date dedupe, `#398` draft Termux Codex executor) or close any superseded work with founder approval.
4. **Promote PR `#396` Replacement PNGs (Separate Founder Approval):** Stage/promote the 12 alignment-fixed Class 6 diagrams via `replace-flagged-lesson-images.yml` and verify via `android-production-image-smoke.yml`.

**Exit gate:** Clean `main` with automated cloud setup, zero stale conflicting PRs, and 12/12 flagged diagram alignment defects resolved in production.

---

## Phase 1 — Modularization & Fast Testability

**Goal:** Reduce regression risk in the two monolithic hotspots before building major new features.

1. **Split `app/src/main/java/com/padippupal/app/TutorScreen.kt` (~3,022 lines) incrementally:**
   - Extract session storage (`TutorSessionStore.kt`), API client & parsers (`TutorApiClient.kt`), speech/playback controller (`TutorSpeechController.kt`), and inline visual/module UI components (`TutorVisuals.kt`).
   - Add fast JVM unit tests (`gradle --no-daemon testDebugUnitTest`) for each extracted unit while preserving user-visible lesson behavior.
2. **Split `backend/app.py` (~4,563 lines) into FastAPI `APIRouter` modules:**
   - Extract database adapter (`db.py`) and domain routers (`routes/tutor.py`, `routes/curriculum.py`, `routes/planner.py`, `routes/admin_lessons.py`) with 100% route/schema compatibility verified by the existing pytest suite.
3. **Migrate FastAPI `@app.on_event` hooks to `lifespan`** to eliminate startup/shutdown deprecation warnings.

**Exit gate:** Core tutor/API files stay modular and maintainable; all JVM unit, backend pytest, APK, and emulator smoke checks stay green.

---

## Phase 2 — Class 6 Learner-Ready Release Gate (MVP Ship)

**Goal:** Make **CBSE Class 6 Science & Mathematics** reliable for daily student use on a real Android phone.

1. **Offline & Latency Resilience (Android):** Cache approved chapter outlines, lesson blueprints, mapped PNGs, and recent TTS audio locally; handle flaky networks and Render cold starts gracefully without losing active sessions.
2. **Class 6 Language & Visual Polish:** Complete/verify Class 6 Science Tamil/Tanglish translation coverage, close remaining Class 6 Math/Science visual gaps, and audit/replace repeated diagrams flagged in [assets/lesson-images/production-alignment-audit-2026-11-10.md](assets/lesson-images/production-alignment-audit-2026-11-10.md).
3. **Live Teaching Playback Controls:** Implement reliable pause/resume, student interruption/barge-in (stop queued audio, answer in-chapter follow-up, resume at current segment), and clear next-day session handling per [docs/LIVE_TEACHING_DESIGN.md](docs/LIVE_TEACHING_DESIGN.md).
4. **Target-Phone Acceptance Pass:** Complete and record every check in [docs/TUTOR_RELEASE_ACCEPTANCE.md](docs/TUTOR_RELEASE_ACCEPTANCE.md) on a physical Android phone.

**Exit gate:** Class 6 Science & Math pass full target-phone acceptance and qualify for a founder-approved APK release (`android.yml` `publish_release`).

---

## Phase 3 — Concept Mastery Loop, Revision PDFs & Diary OCR

**Goal:** Complete the end-to-end learning loop in [docs/CONCEPT_MASTERY.md](docs/CONCEPT_MASTERY.md): *Diary / Chapter → Understand → Check → Reteach → Printable Revision Pack*.

1. **Diagnostic Concept Mastery & Adaptive Reteaching:** Add post-concept application/misconception checks, diagnose wrong answers, support "Explain it another way" reteaching, and verify mastery with follow-up checks.
2. **Print-Ready A4 Revision Packs & Exam Master Expansion:** Upgrade `RevisionPdfScreen` to export real reviewed chapter notes, diagrams, key terms, novel questions, answer keys, and revision checklists; expand `backend/exam_master.py` with verified 80:20 source tracking and Class 6 Math coverage.
3. **Diary Camera / OCR → Planner Pipeline:** Confirm root cause of the `DocumentsUI` image-picker issue tracked in [TESTING_GUIDANCE.md](TESTING_GUIDANCE.md), then complete diary OCR (`/diary/parse`) → automatic chapter matching → date-safe, idempotent planner tasks.

**Exit gate:** Learners can capture a diary note, match the chapter, master concepts with misconception reteaching, and export verified A4 revision + Exam Master PDFs.

---

## Phase 4 — Curriculum Rights, Voice Upgrade & Backend Scaling

**Goal:** Resolve copyright/provenance, voice-sync, and backend scaling constraints before broader rollout.

1. **Curriculum Provenance & Rights Clearance:** Complete legal/permission review for official CBSE/NCERT and Tamil Nadu State Board sources in [backend/source_registry.json](backend/source_registry.json) (or formalize an original-content + official-syllabus-metadata licensing boundary).
2. **Backend Durability & Security Hardening:** Replace the in-process ingestion worker with a durable job queue and object storage (`KI-007`), audit admin vs. learner auth boundaries, and formalize Postgres migrations.
3. **Voice & Audio Evolution (Post-Reliability):** Evaluate graduating `kokoro-space/` or adding Gemini Live only after Phase 2–3 core flows are stable; add word-level karaoke highlighting only when real provider alignment timestamps exist.

**Exit gate:** Production backend supports durable multi-instance operation, clear curriculum licensing, and predictable voice latency/cost.

---

## Phase 5 — Multi-Board, Multi-Class & Parent Experience

**Goal:** Scale PadippuPal beyond Class 6 CBSE into a multi-year companion across Tamil Nadu and CBSE learners.

1. **Tamil Nadu State Board (Samacheer Kalvi) & Classes 7–10:** Onboard structured, term-aware syllabus catalogs, chapter syntheses, translations, and visuals through the repeatable curation pipeline.
2. **Persistent Learning History & Personalized Planning:** Track mastered vs. weak concepts per student profile to guide study priority and daily plans.
3. **Parent Progress View & Verified Exam Blueprints:** Surface chapter mastery and printable practice scores for parents, and assemble cited Tamil Nadu school term-exam blueprints for Exam Master.
