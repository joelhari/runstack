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

"$SCRIPT_DIR/copy-to-pi.sh" "$SSH_HOST" "$REMOTE_DIR"

if ! ssh "$SSH_HOST" "test -f '$REMOTE_DIR/.env'"; then
  echo "Deployment copied, but $REMOTE_DIR/.env does not exist on the Pi." >&2
  echo "Create it from .env.example, set its secrets, then run this command again." >&2
  exit 1
fi

ssh "$SSH_HOST" "cd '$REMOTE_DIR' && ./start.sh"
echo "Runstack is deployed to $SSH_HOST:$REMOTE_DIR"
