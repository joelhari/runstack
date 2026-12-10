#!/usr/bin/env sh
set -eu

if [ "$#" -lt 1 ] || [ "$#" -gt 2 ]; then
  echo "Usage: $0 <ssh-host> [remote-directory]" >&2
  echo "Example: $0 pi@raspberrypi.local /home/pi/runstack" >&2
  exit 1
fi

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
SSH_HOST=$1
REMOTE_DIR=${2:-runstack}

"$SCRIPT_DIR/build.sh"

ssh "$SSH_HOST" "mkdir -p '$REMOTE_DIR'"
scp -r \
  "$SCRIPT_DIR/backend" \
  "$SCRIPT_DIR/frontend" \
  "$SCRIPT_DIR/docker-compose.yml" \
  "$SCRIPT_DIR/start.sh" \
  "$SCRIPT_DIR/.env.example" \
  "$SSH_HOST:$REMOTE_DIR/"

echo "Copied deployment bundle to $SSH_HOST:$REMOTE_DIR"
echo "On the Pi: cd '$REMOTE_DIR' && cp .env.example .env && edit .env && ./start.sh"
