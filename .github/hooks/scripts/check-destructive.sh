#!/usr/bin/env bash
# .github/hooks/scripts/check-destructive.sh
# PreToolUse hook: intercepts destructive shell commands and requests user confirmation.
# Receives tool input JSON on stdin, outputs permission decision JSON to stdout.

set -euo pipefail

input=$(cat)

tool=$(echo "$input" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('tool',''))" 2>/dev/null || echo "")

# Only intercept terminal/shell commands
if [[ "$tool" != "run_in_terminal" && "$tool" != "execute" ]]; then
  exit 0
fi

command=$(echo "$input" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('toolInput',{}).get('command',''))" 2>/dev/null || echo "")

# Destructive patterns to intercept
PATTERNS=(
  # Git destructive
  "git.*reset.*--hard"
  "git.*push.*--force"
  "git.*clean.*-f"
  # File system
  "rm -rf"
  # Database
  "drop table"
  "DROP TABLE"
  "truncate"
  "TRUNCATE"
  # Docker Compose: stopping/removing environments
  "docker.compose.*down"
  "docker-compose.*down"
  "docker rm -f"
  "docker rmi"
  # Make: deep clean or full env teardown
  "make clean-all"
  "make docker-clean"
  # MySQL direct destructive operations
  "mysql.*-e.*drop"
  "mysql.*-e.*truncate"
)

reason=""
for pattern in "${PATTERNS[@]}"; do
  if echo "$command" | grep -qiE "$pattern"; then
    reason="⚠️  检测到高风险命令: $(echo "$command" | head -c 200)"
    break
  fi
done

if [[ -n "$reason" ]]; then
  python3 -c "
import json, sys
print(json.dumps({
  'hookSpecificOutput': {
    'hookEventName': 'PreToolUse',
    'permissionDecision': 'ask',
    'permissionDecisionReason': sys.argv[1]
  }
}))
" "$reason"
fi
