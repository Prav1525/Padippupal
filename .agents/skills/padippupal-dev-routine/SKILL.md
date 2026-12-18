---
name: padippupal-dev-routine
description: Repeatable local build, test, visual verification, and PR readiness routine for PadippuPal (Android + FastAPI backend + lesson visual tooling). Use whenever building, testing, or preparing a PR in Prav1525/Padippupal.
---
# PadippuPal Dev & Test Routine

Always read `AGENTS.md`, `TESTING_GUIDANCE.md`, and `.engineering/tasks/active-work.md` before code/config edits or builds.

## Verified Toolchain (installed by `.agents/setup-env.sh`)
- **JDK:** OpenJDK 17 (`JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64`)
- **Gradle:** 8.9 (`GRADLE_HOME=$HOME/.local/gradle-8.9`, matches AGP `8.7.3`)
- **Android SDK:** Platform 35 & Build Tools 35.0.0 (`ANDROID_HOME=/opt/android-sdk`)
- **Python:** 3.12+ with `backend/requirements.txt`, `Pillow`, and `requests`

## Fast Local Verification Ladder

Run the narrowest affected suite first, then the relevant regression suites:

1. **Android JVM unit tests (fast):**
   ```bash
   gradle --no-daemon testDebugUnitTest
   ```
2. **Android debug APK build:**
   ```bash
   gradle --no-daemon assembleDebug
   ls -lh app/build/outputs/apk/debug/app-debug.apk
   ```
   *(Optional custom backend URL: `gradle --no-daemon -PPADIPPUPAL_API_BASE_URL=https://... assembleDebug`)*
3. **Backend curriculum & tutor tests:**
   ```bash
   (cd backend && python3 -m pytest -q)
   ```
4. **Lesson visual & AutoPilot tooling tests:**
   ```bash
   python3 -m pytest -q tools/
   python3 tools/validate_web_image_manifest.py \
     --web-manifest assets/lesson-images/web-source-manifest.json \
     --authoring-manifest assets/lesson-images/authoring-manifest.json
   ```
5. **PR Investigation Guidance Gate (required for any code/config `.py/.kt/.kts/.json/.yml/.sh` PR):**
   Append a dated entry to `TEST_INVESTIGATION.md` and verify locally before pushing:
   ```bash
   BASE_SHA=$(git merge-base origin/main HEAD) HEAD_SHA=$(git rev-parse HEAD) \
     python3 .github/scripts/validate_investigation_ledger.py
   ```

## Git Hygiene & Approval Gates
- This repo has no `.gitignore` entries for `.gradle/`, `app/build/`, or `__pycache__/`; always stage specific files by path instead of `git add .`.
- Cloud dev VMs without `/dev/kvm` cannot run the Android emulator locally; use GitHub Actions (`android-ui-smoke.yml`, `android-production-image-smoke.yml`) for emulator verification and a physical Android phone for `docs/TUTOR_RELEASE_ACCEPTANCE.md`.
- Never merge PRs, deploy to Render, mutate production databases, or publish releases without explicit founder approval.
