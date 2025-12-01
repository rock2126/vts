package org.trade.payment.enums;

public enum NumberType {

	D("D", "充值币订单号"),
	BD("W", "提现订单"),
	W("W", "提现订单");


    private final String code;
    private final String info;

    NumberType(String code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public String getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
