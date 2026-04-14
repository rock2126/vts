"""
Fuzz 测试：支付接口参数边界。
目标：非法金额、越界参数、特殊字符等输入都不应导致 500。
"""
import pytest
import requests
from hypothesis import given, settings, assume
from hypothesis import strategies as st

from tests.config import GATEWAY_URL, HTTP_TIMEOUT

pytestmark = [pytest.mark.fuzz, pytest.mark.integration]

PAYMENT = f"{GATEWAY_URL}/trade-payment/paymentApi"


# ─── 分页参数 Fuzz ────────────────────────────────────────────────────────────

class TestFuzzPaginationParams:
    """对分页接口注入随机 current/size，验证不返回 500。"""

    PAGEABLE_ENDPOINTS = [
        "/trade-payment/paymentApi/deposit/page",
        "/trade-payment/paymentApi/withdrawl/page",
        "/trade-crm/crmApi/client/page",
        "/trade-core/coreApi/account/page",
        "/trade-operation/operationApi/client/positions",
    ]

    @given(
        current=st.one_of(
            st.integers(min_value=-100, max_value=100000),
            st.text(min_size=0, max_size=10),
        ).map(str),
        size=st.one_of(
            st.integers(min_value=-100, max_value=100000),
            st.text(min_size=0, max_size=10),
        ).map(str),
    )
    @settings(max_examples=30, deadline=8000)
    def test_deposit_page_no_500(self, access_token_or_skip, current, size):
        """随机 current/size 不应触发 500。"""
        headers, token = access_token_or_skip
        resp = requests.get(
            f"{GATEWAY_URL}/trade-payment/paymentApi/deposit/page",
            params={"current": current, "size": size},
            headers=headers,
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500: current={current!r}, size={size!r}: {resp.text[:200]}"
        )


# ─── 金额字段 Fuzz ─────────────────────────────────────────────────────────────

class TestFuzzAmountFields:
    """对提交金额的接口注入边界金额值。"""

    @given(
        amount=st.one_of(
            st.decimals(min_value=-1e15, max_value=1e15, allow_nan=False, allow_infinity=False),
            st.integers(min_value=-10**18, max_value=10**18),
            st.text(min_size=0, max_size=30),  # 非数字
        ).map(str),
    )
    @settings(max_examples=30, deadline=8000)
    def test_deposit_submit_amount_no_500(self, access_token_or_skip, amount):
        """异常金额提交不应触发 500（期望 4xx 业务错误）。"""
        headers, _ = access_token_or_skip
        resp = requests.post(
            f"{GATEWAY_URL}/trade-payment/paymentClient/deposit/submit",
            json={"amount": amount, "channelId": 1},
            headers=headers,
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500: amount={amount!r}: {resp.text[:200]}"
        )


# ─── 查询字符串 Fuzz ───────────────────────────────────────────────────────────

class TestFuzzQueryStrings:
    """对查询接口注入特殊字符，验证 SQL 注入/XSS 防护。"""

    INJECTION_PAYLOADS = st.one_of(
        st.just("' OR '1'='1"),
        st.just("'; DROP TABLE blade_user; --"),
        st.just("<script>alert(1)</script>"),
        st.just("../../../etc/passwd"),
        st.just("\x00\x01\x02"),
        st.just("A" * 5000),
        st.text(
            alphabet=st.characters(blacklist_categories=("Cs",)),
            min_size=0, max_size=200,
        ),
    )

    @given(keyword=INJECTION_PAYLOADS)
    @settings(max_examples=30, deadline=8000)
    def test_crm_client_search_no_500(self, access_token_or_skip, keyword):
        """CRM 客户搜索注入特殊字符：不应 500，不应泄漏 stack trace。"""
        headers, _ = access_token_or_skip
        resp = requests.get(
            f"{GATEWAY_URL}/trade-crm/crmApi/client/page",
            params={"current": 1, "size": 10, "keyword": keyword},
            headers=headers,
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500: keyword={keyword!r}: {resp.text[:200]}"
        )
        # 确保没有数据库错误信息泄漏
        body = resp.text.lower()
        for leak in ("stack trace", "exception", "sqlexception", "syntax error"):
            assert leak not in body, (
                f"响应疑似泄漏 DB 错误 ({leak!r}): keyword={keyword!r}"
            )

    @given(keyword=INJECTION_PAYLOADS)
    @settings(max_examples=30, deadline=8000)
    def test_find_client_no_500(self, access_token_or_skip, keyword):
        """运营查询客户接口：不应 500。"""
        headers, _ = access_token_or_skip
        resp = requests.get(
            f"{GATEWAY_URL}/trade-operation/operationApi/client/findClient",
            params={"keyword": keyword},
            headers=headers,
            timeout=HTTP_TIMEOUT,
        )
        assert resp.status_code != 500, (
            f"服务器 500: keyword={keyword!r}: {resp.text[:200]}"
        )
