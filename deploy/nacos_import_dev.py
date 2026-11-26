#!/usr/bin/env python3
"""
导入 vts-dev Nacos 配置

用法:
  python3 nacos_import.py
  python3 nacos_import.py --nacos http://127.0.0.1:8848
"""
import urllib.request
import urllib.parse
import json
import os
import sys

NACOS = "http://127.0.0.1:8848"
NS = "vts-dev"

# 解析可选参数 --nacos <addr>
for i, arg in enumerate(sys.argv[1:]):
    if arg == "--nacos" and i + 1 < len(sys.argv) - 1:
        NACOS = sys.argv[i + 2]

# 脚本所在目录 (deploy/) 的上级即项目根目录
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
NACOS_DIR = os.path.join(ROOT, "docs", "nacos")

# Keep local Nacos calls independent of the host proxy configuration.
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))


def open_url(request):
    return opener.open(request)

print(f"Nacos: {NACOS}  Namespace: {NS}")
print("Auth disabled, uploading directly...\n")

# Create the development namespace when it does not exist yet.
namespace_request = urllib.request.Request(f"{NACOS}/nacos/v1/console/namespaces")
with open_url(namespace_request) as response:
    namespaces = json.loads(response.read())
if not any(item.get("namespace") == NS for item in namespaces.get("data", [])):
    namespace_data = urllib.parse.urlencode({
        "customNamespaceId": NS,
        "namespaceName": "VTS Development",
        "namespaceDesc": "Local development",
    }).encode()
    namespace_request = urllib.request.Request(
        f"{NACOS}/nacos/v1/console/namespaces",
        data=namespace_data,
        method="POST",
    )
    with open_url(namespace_request) as response:
        if response.read().decode().strip() != "true":
            raise RuntimeError("Failed to create the vts-dev Nacos namespace")

# Upload configs
configs = [
    ("blade.yaml",              "yaml", os.path.join(NACOS_DIR, "blade.yaml")),
    ("blade-dev.yaml",          "yaml", os.path.join(NACOS_DIR, "blade-dev.yaml")),
    ("blade-admin-dev.yaml",    "yaml", os.path.join(NACOS_DIR, "blade-admin-dev.yaml")),
    ("blade-gateway-dev.yaml",  "yaml", os.path.join(NACOS_DIR, "blade-gateway-dev.yaml")),
    ("blade-resource-dev.yaml", "yaml", os.path.join(NACOS_DIR, "blade-resource-dev.yaml")),
    ("blade-swagger-dev.yaml",  "yaml", os.path.join(NACOS_DIR, "blade-swagger-dev.yaml")),
    # DynamicRouteServiceListener fetches blade-gateway-dev.json via raw Nacos API
    ("blade-gateway-dev.json",  "json", os.path.join(NACOS_DIR, "routes", "blade-gateway-dev.json")),
    # trade-websocket Netty WS server config
    ("trade-websocket-dev.yaml","yaml", os.path.join(NACOS_DIR, "trade-websocket-dev.yaml")),
    # trade-listener WebSocket client config
    ("trade-listener-dev.yaml", "yaml", os.path.join(NACOS_DIR, "trade-listener-dev.yaml")),
    # blade-email OSS (Cloudflare R2 S3)
    ("blade-email-dev.yaml",    "yaml", os.path.join(NACOS_DIR, "blade-email-dev.yaml")),
    # blade-message message type
    ("blade-message-dev.yaml",  "yaml", os.path.join(NACOS_DIR, "blade-message-dev.yaml")),
    ("trade-activity-dev.yaml", "yaml", os.path.join(NACOS_DIR, "trade-activity-dev.yaml")),
    ("trade-agent-dev.yaml",    "yaml", os.path.join(NACOS_DIR, "trade-agent-dev.yaml")),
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
    with open_url(req) as r:
        resp = r.read().decode()
    status = "OK" if resp.strip() == "true" else f"WARN({resp.strip()})"
    print(f"  [{status}] {dataId}")

# Verify
print()
req = urllib.request.Request(f"{NACOS}/nacos/v1/console/namespaces")
with open_url(req) as r:
    ns_data = json.loads(r.read())
for ns in ns_data.get("data", []):
    if ns["namespace"] == NS:
        print(f"vts-dev configCount: {ns['configCount']}")
