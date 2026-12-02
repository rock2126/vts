#!/bin/sh
# Initialize a fresh MySQL container from the versioned schema and configuration baseline.
set -eu
HERE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
exec python3 "$HERE/manage.py" init "$@"
