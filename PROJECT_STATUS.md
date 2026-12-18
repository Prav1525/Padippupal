# PadippuPal Project Status

**Snapshot date:** 2026-12-18
**Default branch:** `main`
**Main commit at inspection:** `52166ff` (after PR #396 merge)
**Repository:** https://github.com/Prav1525/Padippupal

> Dated handoff only, not a live dashboard. Re-fetch GitHub, CI and deployed environments before relying on this snapshot.

## Verified repository facts
- Android client: Kotlin + Jetpack Compose (`compileSdk 35`, JDK 17, Gradle 8.9).
- Backend: Python FastAPI under `backend/` (`backend/app.py` plus syllabus synthesis, lesson visuals, lesson image ingestion, Exam Master, and translation helpers).
- Tutor UI and inline module-by-module lesson presentation are primarily in `app/src/main/java/com/padippupal/app/TutorScreen.kt`, with isolated pure mappers/validators in `LessonImageMapping.kt`, `LiveLessonModuleMapping.kt`, and `AllOnesTopicValidator.kt`.
- Standalone Kokoro CPU TTS prototype lives in `kokoro-space/` (isolated from the Android app and Render backend).
- Existing mandatory engineering rules: `AGENTS.md` and `TESTING_GUIDANCE.md`.
- Existing regression and incident records: `.github/testing-regression-checklist.md`, `docs/TESTING_ERRORS.md`, `docs/TEST_FAILURE_REGISTER.md`, and `TEST_INVESTIGATION.md`.
- Active CI workflows cover Android debug APK build, Android UI emulator smoke, Android production lesson-image acceptance, backend curriculum-engine tests, deployed API smoke (including read-only production image audit), lesson image ingestion/renderer tests, investigation-guidance validation, and PadippuPal AutoPilot / Proceed coordination.
- Product documentation explicitly distinguishes prototype/roadmap capability from verified shipped capability. See `README.md`, `docs/CONCEPT_MASTERY.md`, `docs/LIVE_TEACHING_DESIGN.md`, and `docs/SYNTHESIS_VISUAL_MAPPING.md`.

## Current GitHub snapshot
- `main`: `52166ff` (PR #396 merged; PR #403 repo hygiene landing next).
- Recent merged PRs on `main`:
  - **#396**: Correct lesson diagram label clipping and safe margins (batch 1, renderer source verified; production PNG staging remains separate).
  - **#309**: Fix live tutor scrolling and module-by-module lesson layout.
  - **#305**: Fix clipped tutor images and align approved lesson diagrams.
  - **#296**: Verify production lesson image delivery end to end.
  - **#292**: Render all lesson images mapped to the same teaching step.
  - **#283 / #276 / #274 / #264 / #261**: Repeatable lesson visual curation pipeline, coverage audit, and protected class-wide PNG/URL lesson image ingestion.
- **Remaining open PRs after 2026-12-18 triage (51 superseded/obsolete PRs closed with founder approval):**
  - **#398** *(Draft, `feat/local-codex-executor`)* — Connect PadippuPal Proceed to local Termux Codex executor.
  - **#259** *(Open, `fix/gemini-quota-auto-retry`, conflicting)* — Retry automatic Gemini image generation after quota throttling.
  - **#23** *(Open, `feature/diary-planner-date-dedupe`, mergeable)* — Make diary-to-planner imports date-safe and idempotent.

## Current priorities
1. **Modularization & testability:** Incrementally split `TutorScreen.kt` (~3,022 lines) and `backend/app.py` (~4,563 lines) and expand fast unit test coverage.
2. **Learner-facing milestones:** Offline caching for approved lessons/visuals, audio caching, Class 6 Tamil/Tanglish & missing visuals, and closing the concept-mastery/revision-PDF loop.
3. **Production visual promotion (separate approval):** Stage/promote updated replacement PNGs from PR #396 via `replace-flagged-lesson-images.yml` when authorized.

## Approval and safety constraints
- No PR merges without explicit founder approval.
- No production deployment, production database write, destructive action or public release without explicit founder approval.
- Preserve unrelated PRs and branches unless founder approves closing/cleaning them.
- Never commit API keys, access tokens, production connection strings or private learner data.
- Before code/test/build/deploy actions, read `AGENTS.md` and `TESTING_GUIDANCE.md`; consult relevant incident records and exact current evidence.

## Resume procedure
1. Read `PROJECT_CHARTER.md` and `.engineering/README.md`.
2. Re-fetch `main`, active branch, PRs and relevant workflow runs.
3. Read mandatory guidance and the relevant known-issue/task record.
4. Reconcile this snapshot against actual state.
5. Continue only the active objective in `.engineering/tasks/active-work.md`.