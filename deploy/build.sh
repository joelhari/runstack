#!/usr/bin/env sh
set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROJECT_DIR=$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)

cd "$PROJECT_DIR/backend"
./gradlew clean build

mkdir -p "$SCRIPT_DIR/backend"
JAR_PATH=
for CANDIDATE in "$PROJECT_DIR"/backend/build/libs/*.jar; do
  case "$CANDIDATE" in
    *-plain.jar) continue ;;
  esac
  if [ -n "$JAR_PATH" ]; then
    echo "Multiple executable backend JARs found in backend/build/libs" >&2
    exit 1
  fi
  JAR_PATH=$CANDIDATE
done

if [ -z "$JAR_PATH" ]; then
  echo "No executable backend JAR found in backend/build/libs" >&2
  exit 1
fi

cp "$JAR_PATH" "$SCRIPT_DIR/backend/backend.jar"

cd "$PROJECT_DIR/frontend"
npm ci
npm run build

mkdir -p "$SCRIPT_DIR/frontend/dist"
rm -rf "$SCRIPT_DIR/frontend/dist"/*
cp -R "$PROJECT_DIR/frontend/dist/runstack/browser"/. \
  "$SCRIPT_DIR/frontend/dist/"

echo "Deployment bundle built in $SCRIPT_DIR"
