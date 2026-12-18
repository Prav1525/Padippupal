# Active work handoff

**Last updated:** 2026-12-18
**Rule:** Live GitHub evidence supersedes historical notes. One canonical trigger and one shared state; no parallel agents or ledgers.

## Repair generation state

This block is the durable, machine-readable repair counter for the active work handoff. Keep exactly one block. Carry it forward across commits/branches for the same failure chain; do not reset an open chain.

<!-- padippupal-repair-state:start -->
{"schema_version":1,"max_generations":5,"chains":[]}
<!-- padippupal-repair-state:end -->

## Repo hygiene & PR #396 readiness — completed objective (2026-12-18)

- **State:** DONE (pending PR #403 merge on exact-head green CI).
- **Completed with founder approval:**
  - Merged PR #396 (`fix/lesson-image-content-alignment-batch-1`, `bf9547e` -> `main@52166ff`) after fixing `tea_filter` label/border collision (visually verified via 1080×720 PNG render), appending ledger evidence, and passing 7/7 CI checks.
  - Removed 3 completed, unreferenced one-off workflows (`diagnose-polaris-image.yml`, `ingest-polaris-image.yml`, `pending-upload-smoke-once.yml`) while retaining `replace-flagged-lesson-images.yml`.
  - Closed 51 superseded/obsolete PRs, leaving only active/reviewable PRs open (`#398`, `#259`, `#23`).
- **Safety:** No production database writes, no deployments, and no public releases.
- **Next action:** Choose the next approved engineering priority (incremental modularization of `TutorScreen.kt` / `backend/app.py`, PR `#23` / `#259` review, or next learner-facing milestone).

## Historical handoff notes (superseded by live `main@3559faf`)

- **2026-11-10 merges on `main`:** PR #309 (live tutor scrolling & module-by-module lesson layout), PR #305 (clipped tutor images & approved diagram alignment), PR #296 (production lesson image delivery emulator acceptance), PR #292 (render all paired step images), and PR #283/#276/#274/#264/#261 (lesson visual curation & protected ingestion pipeline).
- **2026-11-03 notes (archived):** Unified engineering agent PR #186 and main-push Proceed monitoring (`fix/main-push-proceed-monitoring`) are already integrated on `main`. Older Beyond Earth PRs (#59, #168, #182) remain open for founder triage against the newer merged pipeline.

## Resume checklist
- Re-fetch `main` and working branch heads; do not assume this handoff is current.
- Re-fetch active PR state and latest checks for its exact head SHA.
- Re-read `AGENTS.md` and `TESTING_GUIDANCE.md` before edits/tests/builds/deploys.
- For tutor/UI tests, re-read `.github/testing-regression-checklist.md` and `docs/TESTING_ERRORS.md`.
- Inspect failure logs/artifacts before retrying; do not repeat an unchanged failed approach.
- Update this file with exact evidence and one next action.
