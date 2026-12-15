---
name: web-development
description: Implement or review VTS UmiJS web features in vts-client, vts-crm-manager, or vts-agent-client.
---

# VTS web development

1. Read the target `package.json`, request wrapper, route/access model, service module, and nearest page.
2. Preserve UmiJS, React, Ant Design, Pro Components, MobX, ahooks, i18n, auth, export, and environment conventions.
3. Keep network calls in request/service modules. Use typed request and response models.
4. Treat money and large identifiers as strings and use the existing precision utility.
5. Preserve loading, error, permission, pagination, blob download, and WebSocket cleanup behavior.
6. Run the narrowest `pnpm` lint, typecheck, test, or build command.

Do not add dependencies or expose credentials without a direct requirement. Keep the diff scoped.
