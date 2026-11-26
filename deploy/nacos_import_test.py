#!/usr/bin/env python3
"""
导入 vts-test Nacos 配置

用法:
  python3 nacos_import_test.py
  python3 nacos_import_test.py --nacos http://127.0.0.1:8848

使用场景:
  首次启动 docker-compose_test.yml 后运行一次，将 vts-test namespace 配置全部导入。
"""
import urllib.request
import urllib.parse
import json
import os
import sys

NACOS = "http://127.0.0.1:8848"
NS = "vts-test"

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

# Create the test namespace when it does not exist yet.
namespace_request = urllib.request.Request(f"{NACOS}/nacos/v1/console/namespaces")
with open_url(namespace_request) as response:
    namespaces = json.loads(response.read())
if not any(item.get("namespace") == NS for item in namespaces.get("data", [])):
    namespace_data = urllib.parse.urlencode({
        "customNamespaceId": NS,
        "namespaceName": "VTS Test",
        "namespaceDesc": "Test environment",
    }).encode()
    namespace_request = urllib.request.Request(
        f"{NACOS}/nacos/v1/console/namespaces",
        data=namespace_data,
        method="POST",
    )
    with open_url(namespace_request) as response:
        if response.read().decode().strip() != "true":
            raise RuntimeError("Failed to create the vts-test Nacos namespace")

# blade.yaml 是共享配置（所有 profile 读取），上传到 vts-test 命名空间
# 其余 *-test.yaml 是 test 专用配置
configs = [
    ("blade.yaml",               "yaml", os.path.join(NACOS_DIR, "blade.yaml")),
    ("blade-test.yaml",          "yaml", os.path.join(NACOS_DIR, "blade-test.yaml")),
    ("blade-resource-test.yaml", "yaml", os.path.join(NACOS_DIR, "blade-resource-test.yaml")),
    ("blade-swagger-test.yaml",  "yaml", os.path.join(NACOS_DIR, "blade-swagger-test.yaml")),
    # Gateway route config（内容为 JSON，dataId 为 .yaml 后缀匹配 bootstrap）
    ("blade-gateway-test.json",  "json", os.path.join(NACOS_DIR, "routes", "blade-gateway-test.json")),
    # trade-websocket Netty WS server config
    ("trade-websocket-test.yaml","yaml", os.path.join(NACOS_DIR, "trade-websocket-test.yaml")),
    # trade-listener WebSocket client config
    ("trade-listener-test.yaml", "yaml", os.path.join(NACOS_DIR, "trade-listener-test.yaml")),
    # blade-email OSS (Cloudflare R2 S3)
    ("blade-email-test.yaml",    "yaml", os.path.join(NACOS_DIR, "blade-email-test.yaml")),
    # blade-message message type + RabbitMQ
    ("blade-message-test.yaml",  "yaml", os.path.join(NACOS_DIR, "blade-message-test.yaml")),
    ("trade-activity-test.yaml", "yaml", os.path.join(NACOS_DIR, "trade-activity-test.yaml")),
    ("trade-agent-test.yaml",    "yaml", os.path.join(NACOS_DIR, "trade-agent-test.yaml")),
]

for dataId, typ, path in configs:
    with open(path, 'r') as f:
        content = f.read()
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

# 验证
print()
req = urllib.request.Request(f"{NACOS}/nacos/v1/console/namespaces")
with open_url(req) as r:
    ns_data = json.loads(r.read())
for ns in ns_data.get("data", []):
    if ns["namespace"] == NS:
        print(f"vts-test configCount: {ns['configCount']}")
