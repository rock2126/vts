"""
从 Redis 提取验证码（protostuff 编码）。

Redis 中存储的值格式（protostuff 序列化 String）：
  \\n\\x07J\\x05<5chars>\\n
实际验证码 = 去除尾部 \\n 后最后 5 个字节。
"""
import subprocess
from tests.config import REDIS_HOST, REDIS_PORT, REDIS_PASSWORD, CAPTCHA_KEY_PREFIX

try:
    import redis as redis_lib
    _REDIS_PY = True
except ImportError:
    _REDIS_PY = False


def _decode_protostuff(raw: bytes) -> str:
    """从 protostuff 包装字节中提取纯字符串（最后 5 个非换行字节）。"""
    return raw.rstrip(b"\n").decode("latin-1")[-5:]


def read_captcha_from_redis(captcha_key: str) -> str:
    """通过 captchaKey 从 Redis 读取验证码明文。"""
    full_key = f"{CAPTCHA_KEY_PREFIX}{captcha_key}"
    if _REDIS_PY:
        r = redis_lib.Redis(
            host=REDIS_HOST, port=REDIS_PORT, password=REDIS_PASSWORD,
            db=0, decode_responses=False,
        )
        raw = r.get(full_key)
        if raw is None:
            raise KeyError(f"Redis 中未找到 captcha key: {full_key}")
        return _decode_protostuff(raw)
    else:
        result = subprocess.run(
            ["docker", "exec", "vts-redis", "redis-cli",
             "-a", REDIS_PASSWORD, "--no-auth-warning", "--raw", "get", full_key],
            capture_output=True,
        )
        if not result.stdout.strip():
            raise KeyError(f"Redis 中未找到 captcha key: {full_key}")
        return _decode_protostuff(result.stdout)
