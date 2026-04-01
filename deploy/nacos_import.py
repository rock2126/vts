#!/usr/bin/env python3
import urllib.request
import urllib.parse
import json

NACOS = "http://127.0.0.1:8848"
NS = "vts-dev"

# 1) No auth needed (NACOS_AUTH_ENABLE=false)
print("Auth disabled, uploading directly...")

# 2) Upload configs
configs = [
    ("blade.yaml", "yaml", "/Users/jong-un/vts-projects/docs/nacos/blade.yaml"),
    ("blade-dev.yaml", "yaml", "/Users/jong-un/vts-projects/docs/nacos/blade-dev.yaml"),
    # Gateway looks for blade-gateway-dev.yaml; upload .json content under the .yaml dataId
    ("blade-gateway-dev.yaml", "json", "/Users/jong-un/vts-projects/docs/nacos/routes/blade-gateway-dev.json"),
    # trade-websocket Netty WS server config
    ("trade-websocket-dev.yaml", "yaml", "/Users/jong-un/vts-projects/docs/nacos/trade-websocket-dev.yaml"),
    # trade-listener WebSocket client config
    ("trade-listener-dev.yaml", "yaml", "/Users/jong-un/vts-projects/docs/nacos/trade-listener-dev.yaml"),
]

for dataId, typ, path in configs:
    with open(path, 'r') as f:
        content = f.read()
    # Nacos v1 API uses 'tenant' (not 'namespaceId') in the POST body for namespace
    data = urllib.parse.urlencode({
        "tenant": NS,
        "dataId": dataId,
        "group": "DEFAULT_GROUP",
        "type": typ,
        "content": content,
    }).encode()
    req = urllib.request.Request(f"{NACOS}/nacos/v1/cs/configs", data=data, method="POST")
    with urllib.request.urlopen(req) as r:
        resp = r.read().decode()
    print(f"{dataId}: {resp}")

# 3) Verify
req = urllib.request.Request(f"{NACOS}/nacos/v1/console/namespaces")
with urllib.request.urlopen(req) as r:
    ns_data = json.loads(r.read())
for ns in ns_data.get("data", []):
    if ns["namespace"] == NS:
        print(f"\nvts-dev configCount: {ns['configCount']}")
