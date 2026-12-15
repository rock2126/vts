#!/bin/zsh
set -euo pipefail

input=$(cat)

python3 -c '
import json
import re
import sys

try:
    event = json.loads(sys.stdin.read())
except Exception:
    print("{}")
    raise SystemExit(0)

name = event.get("toolName", event.get("tool_name", ""))
args = event.get("toolArgs", event.get("tool_input", {}))
if isinstance(args, str):
    try:
        args = json.loads(args)
    except Exception:
        args = {"command": args}
if not isinstance(args, dict):
    args = {}

command = args.get("command", args.get("cmd", ""))
if not isinstance(command, str):
    command = json.dumps(args, ensure_ascii=False)

shell_tool = str(name).lower() in {"bash", "zsh", "shell", "run_in_terminal", "execute"}
patterns = [
    r"\bgit\s+reset\s+.*--hard\b",
    r"\bgit\s+push\s+.*(?:--force|-f)\b",
    r"\bgit\s+clean\s+.*-f\b",
    r"\bgit\s+branch\s+.*-D\b",
    r"\brm\s+.*(?:-r.*-f|-f.*-r|--recursive.*--force|--force.*--recursive)\b",
    r"\bsudo\b",
    r"\bdocker\s+(?:compose\s+.*down|rm\s+-f|system\s+prune|volume\s+(?:rm|prune))\b",
    r"\bmake\s+(?:clean-all|docker-clean)\b",
    r"\b(?:drop\s+table|truncate\s+(?:table\s+)?|delete\s+from)\b",
    r"\b(?:mysql|psql)\b.*\b(?:drop|truncate)\b",
]

if shell_tool and any(re.search(pattern, command, re.IGNORECASE) for pattern in patterns):
    reason = "High-risk command requires confirmation: " + " ".join(command.split())[:240]
    print(json.dumps({
        "permissionDecision": "ask",
        "permissionDecisionReason": reason,
    }, ensure_ascii=False))
else:
    print("{}")
' <<< "$input"
