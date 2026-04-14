"""
压力测试辅助：登录获取 access_token。
"""
import os
import requests
import redis as _redis

from tests.config import (
    ADMIN_USERNAME, ADMIN_PASSWORD_MD5, TENANT_ID,
    BASIC_AUTH, REDIS_HOST, REDIS_PORT, REDIS_PASSWORD, REDIS_DB,
    CAPTCHA_KEY_PREFIX, HTTP_TIMEOUT,
)


def _read_captcha(key: str) -> str:
    r = _redis.Redis(
        host=REDIS_HOST, port=REDIS_PORT,
        password=REDIS_PASSWORD, db=REDIS_DB,
        decode_responses=True,
    )
    full_key = f"{CAPTCHA_KEY_PREFIX}{key}"
    code = r.get(full_key)
    if not code:
        raise RuntimeError(f"Redis 中未找到验证码 key: {full_key}")
    return code


def login_and_get_token(host: str) -> str:
    """获取 access_token，供压力测试复用。"""
    captcha_resp = requests.get(
        f"{host}/blade-auth/oauth/captcha", timeout=HTTP_TIMEOUT
    )
    captcha_resp.raise_for_status()
    data = captcha_resp.json()
    key = data.get("key") or data.get("data", {}).get("key")
    code = _read_captcha(key)

    token_resp = requests.post(
        f"{host}/blade-auth/oauth/token",
        data={
            "grant_type": "captcha",
            "tenant_id": TENANT_ID,
            "username": ADMIN_USERNAME,
            "password": ADMIN_PASSWORD_MD5,
        },
        headers={
            "Authorization": BASIC_AUTH,
            "Content-Type": "application/x-www-form-urlencoded",
            "Captcha-Key": key,
            "Captcha-Code": code,
        },
        timeout=HTTP_TIMEOUT,
    )
    token_resp.raise_for_status()
    token = token_resp.json().get("access_token")
    if not token:
        raise RuntimeError(f"登录失败: {token_resp.text[:300]}")
    return token
