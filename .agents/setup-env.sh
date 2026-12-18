#!/usr/bin/env bash
set -euo pipefail

# Idempotent, non-interactive cloud environment setup for PadippuPal.
# Matches CI toolchain versions: JDK 17, Gradle 8.9, Android SDK 35, Python 3.12+.

# Allow ~/.bashrc exports to load in non-interactive shells.
sed -i '/case \$- in/,/esac/d' "$HOME/.bashrc" 2>/dev/null || true

# 1. OpenJDK 17 (matches README.md and .github/workflows/android.yml)
if [ ! -d /usr/lib/jvm/java-17-openjdk-amd64 ]; then
  sudo apt-get update -qq
  sudo DEBIAN_FRONTEND=noninteractive apt-get install -y -qq openjdk-17-jdk unzip curl
fi

# 2. Gradle 8.9 (matches AGP 8.7.3 and .github/workflows/android.yml)
GRADLE_HOME="$HOME/.local/gradle-8.9"
if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$HOME/.local"
  tmpzip="$(mktemp /tmp/gradle-8.9-XXXXXX.zip)"
  curl -fsSL "https://services.gradle.org/distributions/gradle-8.9-bin.zip" -o "$tmpzip"
  unzip -qo "$tmpzip" -d "$HOME/.local"
  rm -f "$tmpzip"
fi

# 3. Persist PATH and SDK/JDK/Gradle variables idempotently in ~/.bashrc
ANDROID_SDK_DIR="${ANDROID_HOME:-/opt/android-sdk}"
for line in \
  'export JAVA_HOME="/usr/lib/jvm/java-17-openjdk-amd64"' \
  "export ANDROID_HOME=\"${ANDROID_SDK_DIR}\"" \
  "export ANDROID_SDK_ROOT=\"${ANDROID_SDK_DIR}\"" \
  'export GRADLE_HOME="$HOME/.local/gradle-8.9"' \
  'export PATH="$GRADLE_HOME/bin:$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"'
do
  grep -qxF "$line" "$HOME/.bashrc" 2>/dev/null || echo "$line" >> "$HOME/.bashrc"
done

export JAVA_HOME="/usr/lib/jvm/java-17-openjdk-amd64"
export ANDROID_HOME="${ANDROID_SDK_DIR}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_DIR}"
export GRADLE_HOME="$HOME/.local/gradle-8.9"
export PATH="$GRADLE_HOME/bin:$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"

# 4. Python dependencies for backend curriculum engine and lesson visual tooling
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
python3 -m pip install -q --disable-pip-version-check \
  -r "$REPO_ROOT/backend/requirements.txt" \
  Pillow requests

echo "PadippuPal environment ready:"
java -version 2>&1 | head -n 1
gradle -v | awk '/^Gradle / {print; exit}'
python3 --version
python3 -m pytest --version
