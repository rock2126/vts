# VTS Antigravity project rules

Apply this file with the nearest `AGENTS.md` and the portable skills in `.agents/skills/`.

For every non-trivial request, first align on the goal, scope, constraints, and observable completion evidence. Read the real code, data shapes, tests, configuration, and relevant README before editing. Prefer a root-cause change over a patch chain.

Use macOS `zsh`. Preserve existing Java BladeX, UmiJS, Flutter, Cloudflare Worker, Python, Node, Docker Compose, auth, tenant, money, KYC, copy-trading, market-data, WebSocket, MQ, and deployment behavior. Never expose credentials or customer data.

Run the smallest deterministic check, add runtime or user-visible proof when appropriate, and report what remains unverified. When a correction repeats, improve the repository primitive, test, hook, or skill. Use `.agents/skills/agent-workflow` and `.agents/skills/verify-change` for the shared execution and evidence workflow.

Treat MCP and local agent configuration as security-sensitive. Keep production identities read-only and least-privileged, require human approval for writes and external side effects, and never run this financial workspace with unattended approval and network access. Validate the shared configuration with `python3 .github/scripts/validate-agent-config.py` before reporting completion.
