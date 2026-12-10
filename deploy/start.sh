#!/usr/bin/env sh
set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
cd "$SCRIPT_DIR"

if [ ! -f .env ]; then
  echo "Missing $SCRIPT_DIR/.env. Copy .env.example to .env and set the secrets." >&2
  exit 1
fi

docker compose up -d --build --remove-orphans
docker compose ps
