"""Import the repository's dev or test configuration into its Nacos namespace."""
import argparse
import json
from pathlib import Path
from urllib.parse import urlencode
from urllib.request import ProxyHandler, Request, build_opener

CONFIG_ROOT = Path(__file__).resolve().parents[1] / "docs" / "nacos"
PROFILES = {
    "dev": ("VTS Development", "Local development"),
    "test": ("VTS Test", "Test environment"),
}


def read_configs(profile, root):
    services = ["blade", "blade-resource", "blade-swagger", "trade-websocket",
                "trade-listener", "blade-email", "blade-message", "trade-activity", "trade-agent"]
    if profile == "dev":
        services[1:1] = ["blade-admin", "blade-gateway"]
    files = [root / "blade.yaml", *(root / f"{name}-{profile}.yaml" for name in services),
             root / "routes" / f"blade-gateway-{profile}.json"]
    return {file.name: file.read_text(encoding="utf-8") for file in files}


def import_configs(profile, address, root=CONFIG_ROOT, opener=None):
    name, description = PROFILES[profile]
    namespace = f"vts-{profile}"
    configs = read_configs(profile, root)
    opener = opener or build_opener(ProxyHandler({}))
    base = address.rstrip("/") + "/nacos/v1"

    def request(path, form=None):
        data = None if form is None else urlencode(form).encode()
        with opener.open(Request(base + path, data=data), timeout=15) as response:
            return response.read().decode("utf-8")

    def namespace_exists():
        namespaces = json.loads(request("/console/namespaces"))["data"]
        return any(item["namespace"] == namespace for item in namespaces)

    if not namespace_exists():
        result = request("/console/namespaces", {
            "customNamespaceId": namespace, "namespaceName": name, "namespaceDesc": description,
        })
        if result.strip() != "true" and not namespace_exists():
            raise RuntimeError(f"Failed to create namespace {namespace}")

    for data_id, content in configs.items():
        key = {"tenant": namespace, "dataId": data_id, "group": "DEFAULT_GROUP"}
        result = request("/cs/configs", {**key, "type": data_id.rsplit(".", 1)[1], "content": content})
        if result.strip() != "true":
            raise RuntimeError(f"Publish failed for {namespace}/{data_id}")
        if request("/cs/configs?" + urlencode(key)) != content:
            raise RuntimeError(f"Readback mismatch for {namespace}/{data_id}")
        print(f"  [OK] {data_id}")
    print(f"{namespace}: verified {len(configs)} configurations")


def main(profile):
    parser = argparse.ArgumentParser(description=f"Import vts-{profile} configurations")
    parser.add_argument("--nacos", default="http://127.0.0.1:8848")
    import_configs(profile, parser.parse_args().nacos)
