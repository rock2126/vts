package org.trade.mt5.vo;

import lombok.Data;
import org.trade.mt5.enums.EnDealAction;
import org.trade.mt5.enums.EnDealEntry;
import org.trade.mt5.enums.EnDealReason;

import java.math.BigDecimal;

/**
 * 交易记录
 */
@Data
public class TradeRecord {

    private String deal; // 交易单号。
    private String externalID; // 外部交易系统中的交易 ID。
    private Long login; // 交易所属客户的登录。
    private Long order; // 订单的单号，因其执行了交易。
    private EnDealAction action; // 由交易执行的操作类型。以EnDealAction枚举值传递。
    private EnDealEntry entry; // 交易方向。以EnDealEntry枚举值传递。
    private Integer digits; // 交易价格中的小数位数。
    private Integer digitsCurrency; // 已执行交易的客户入金货币的小数位数。
    private BigDecimal contractSize; // 交易执行所针对的交易品种的合约大小。
    private Long time; // 从 1970 年 1 月 1 日开始经过的秒计交易执行的时间。
    private String symbol; // 交易执行所针对的交易品种。
    private BigDecimal price; // 交易的价格。
    private BigDecimal priceSL; // 交易的“止损”价位。根据发起对应交易的订单的“止损”价位来设置进入和逆转交易的“止损”价位。平仓时对应持仓的“止损”值被用于退出交易。
    private BigDecimal priceTP; // 交易的“止盈”价位。根据发起这些交易的订单的“止盈”价位来设置进入和逆转交易的“止盈”价位。平仓时对应持仓的“止盈”值被用于退出交易。
    private Integer volume; // 交易量。一单位相当于 1/10000 手，例如，10500表示1.05手。
    private BigDecimal profit; // 来自交易的利润。
    private BigDecimal value; // 以客户入金货币表示的交易价值。
    private BigDecimal storage; // 交易的库存费大小。
    private BigDecimal commission; // 为交易收取的手续费金额。
    private BigDecimal rateProfit; // 交易利润货币到客户组入金货币的汇率。
    private BigDecimal rateMargin; // 交易预付款货币到客户的入金货币的汇率。
    private Long positionID; // 交易的持仓识别符（单号）。
    private BigDecimal pricePosition; // 由该交易平仓的价格。
    private Integer volumeClosed; // 由交易平仓的持仓量。
    private BigDecimal tickValue; // 交易的报价价格。
    private BigDecimal tickSize; // 交易的报价大小。
    private Long timeMsc; // 毫秒计交易的时间。
    private EnDealReason reason; // 执行交易的原因。以EnDealReason枚举值传递。

}
