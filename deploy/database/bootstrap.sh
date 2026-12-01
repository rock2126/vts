#!/bin/sh
# Initialize a fresh MySQL container using all schema, seed data and ordered migrations.
set -eu
HERE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
exec python3 "$HERE/manage.py" init "$@"
