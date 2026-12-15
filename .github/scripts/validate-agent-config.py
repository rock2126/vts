#!/usr/bin/env python3
"""Validate portable agent configuration without third-party dependencies."""

from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
GITHUB = ROOT / ".github"
PORTABLE = ROOT / ".agents" / "skills"

REQUIRED_ROOTS = [ROOT / "AGENTS.md", ROOT / "GEMINI.md", GITHUB / "copilot-instructions.md"]
OBSOLETE_PATHS = [
    GITHUB / "hooks" / "scripts" / "check-destructive.sh",
    GITHUB / "skills" / "ops-old",
    GITHUB / "skills" / "k8s-ops",
    GITHUB / "skills" / "new-feature",
]
SECRET_ASSIGNMENT = re.compile(
    r"^\s*(?:MYSQL_PASS|TUNNEL_PASSWORD|CLICKHOUSE_PASSWORD|REDIS_URL|"
    r"ALIBABA_CLOUD_ACCESS_KEY_ID|ALIBABA_CLOUD_ACCESS_KEY_SECRET|"
    r"GEMINI_API_KEY|OPENAI_API_KEY|OPENROUTER_API_KEY)\s*=",
    re.IGNORECASE | re.MULTILINE,
)


def fail(message: str) -> None:
    print(f"agent-config: {message}", file=sys.stderr)
    raise SystemExit(1)


def front_matter(path: Path) -> dict[str, str]:
    text = path.read_text(encoding="utf-8")
    if not text.startswith("---\n"):
        fail(f"missing front matter: {path.relative_to(ROOT)}")
    end = text.find("\n---\n", 4)
    if end < 0:
        fail(f"unterminated front matter: {path.relative_to(ROOT)}")
    values: dict[str, str] = {}
    for line in text[4:end].splitlines():
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        if ":" not in line:
            fail(f"invalid front matter line in {path.relative_to(ROOT)}: {line}")
        key, value = line.split(":", 1)
        values[key.strip()] = value.strip().strip('"\'')
    if not values.get("description"):
        fail(f"missing description: {path.relative_to(ROOT)}")
    return values


def validate() -> None:
    for path in REQUIRED_ROOTS:
        if not path.is_file():
            fail(f"missing required root rule: {path.relative_to(ROOT)}")

    for path in OBSOLETE_PATHS:
        if path.exists():
            fail(f"obsolete customization remains: {path.relative_to(ROOT)}")

    front_matter_files = (
        list((GITHUB / "agents").glob("*.agent.md"))
        + list((GITHUB / "prompts").glob("*.prompt.md"))
        + list((GITHUB / "instructions").glob("*.instructions.md"))
        + list((GITHUB / "skills").glob("*/SKILL.md"))
        + list(PORTABLE.glob("*/SKILL.md"))
    )
    for path in front_matter_files:
        metadata = front_matter(path)
        if "/skills/" in path.as_posix():
            expected = path.parent.name
            if metadata.get("name") != expected:
                fail(f"skill name does not match directory: {path.relative_to(ROOT)}")

    for source in (GITHUB / "skills").glob("*/SKILL.md"):
        destination = PORTABLE / source.parent.name / "SKILL.md"
        if not destination.is_file():
            fail(f"portable skill missing: {destination.relative_to(ROOT)}")
        if source.read_bytes() != destination.read_bytes():
            fail(f"skill copies differ: {source.relative_to(ROOT)} and {destination.relative_to(ROOT)}")

    hook_config = GITHUB / "hooks" / "safety-checks.json"
    if not hook_config.is_file():
        fail("missing hook configuration")
    try:
        hook_data = json.loads(hook_config.read_text(encoding="utf-8"))
    except json.JSONDecodeError as error:
        fail(f"invalid hook JSON: {error}")
    if hook_data.get("version") != 1 or not hook_data.get("hooks", {}).get("preToolUse"):
        fail("hook configuration must define version 1 preToolUse")

    tracked_candidates = [
        ROOT / "AGENTS.md",
        ROOT / "GEMINI.md",
        GITHUB / "copilot-instructions.md",
        *GITHUB.glob("**/*.md"),
        *PORTABLE.glob("**/*.md"),
    ]
    for path in tracked_candidates:
        if path.is_file() and SECRET_ASSIGNMENT.search(path.read_text(encoding="utf-8")):
            fail(f"possible credential assignment in agent configuration: {path.relative_to(ROOT)}")

    print(f"agent-config: validated {len(front_matter_files)} front-matter files and synchronized skills")


if __name__ == "__main__":
    try:
        validate()
    except UnicodeDecodeError as error:
        fail(f"non-UTF-8 configuration: {error}")
