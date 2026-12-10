#!/usr/bin/env sh
# Lightweight Gradle 8.13 bootstrapper for this assessment archive.
# Downloads the pinned distribution once, then reuses the local installation.
set -eu
VERSION="8.13"
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/marketinsights-distributions"
INSTALL="$BASE/gradle-$VERSION"
BIN="$INSTALL/bin/gradle"
if [ ! -x "$BIN" ]; then
  mkdir -p "$BASE"
  ARCHIVE="$BASE/gradle-$VERSION-bin.zip"
  URL="https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -fL "$URL" -o "$ARCHIVE"
  elif command -v wget >/dev/null 2>&1; then
    wget -O "$ARCHIVE" "$URL"
  else
    echo "curl or wget is required to download Gradle $VERSION" >&2
    exit 1
  fi
  command -v unzip >/dev/null 2>&1 || {
    echo "unzip is required to extract Gradle $VERSION" >&2
    exit 1
  }
  unzip -q -o "$ARCHIVE" -d "$BASE"
  rm -f "$ARCHIVE"
fi
exec "$BIN" "$@"
