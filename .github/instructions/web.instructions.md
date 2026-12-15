---
description: VTS UmiJS and React web application conventions
applyTo: 'vts-client/**/*.{ts,tsx,js,jsx},vts-crm-manager/**/*.{ts,tsx,js,jsx},vts-agent-client/**/*.{ts,tsx,js,jsx}'
---

# Web rules

- Read the target app's `package.json`, request wrapper, route configuration, access model, and nearest page before editing.
- Use the app's existing service and request modules. Keep URL calls out of page components.
- Use typed props, parameters, responses, and form values. Avoid new `any` types.
- Follow the local UmiJS, ProTable, ProForm, MobX, ahooks, Ant Design, and permission patterns already in the target app.
- Treat amounts and backend identifiers as strings. Use the existing precision helper or `big.js` for calculations.
- Preserve blob export, auth headers, error redirects, tenant context, WebSocket cleanup, and environment-specific configuration.
- Do not put credentials or private tokens into tracked `.env` files or browser storage.
- Run the narrowest package script that covers the change, then inspect the diff.
