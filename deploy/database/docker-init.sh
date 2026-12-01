#!/bin/sh
set -eu
# MySQL invokes this bind-mounted wrapper from docker-entrypoint-initdb.d.
exec /opt/vts-database/init.sh
