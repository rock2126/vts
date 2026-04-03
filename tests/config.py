# ── 网关 & 服务直连 ──────────────────────────────────────────
GATEWAY_URL = "http://localhost:8000"
AUTH_DIRECT_URL = "http://localhost:8100"   # blade-auth 直连（fallback）

# ── OAuth2 客户端 ─────────────────────────────────────────────
CLIENT_ID = "trade-pc-manager"
CLIENT_SECRET = "trade-pc-manager-secret"
# Base64("trade-pc-manager:trade-pc-manager-secret")
BASIC_AUTH = "Basic dHJhZGUtcGMtbWFuYWdlcjp0cmFkZS1wYy1tYW5hZ2VyLXNlY3JldA=="

# ── 管理员账户 ────────────────────────────────────────────────
ADMIN_USERNAME = "admin"
ADMIN_PASSWORD_MD5 = "dc483e80a7a0bd9ef71d8cf973673924"  # md5("a123456")
TENANT_ID = "000000"

# ── Redis ─────────────────────────────────────────────────────
REDIS_HOST = "localhost"
REDIS_PORT = 6379
REDIS_PASSWORD = "blade"
REDIS_DB = 0
CAPTCHA_KEY_PREFIX = "blade:auth::blade:captcha:"

# ── WebSocket ─────────────────────────────────────────────────
WS_URL = "ws://localhost:19109/websocketServer"

# ── 超时 ──────────────────────────────────────────────────────
HTTP_TIMEOUT = 10
WS_TIMEOUT = 5
