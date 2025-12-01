package org.trade.mt5.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 交易账号
 */
@Data
public class TradeAccount {

    private Long login; // 用户的登录。
    private String group; // 用户组。
    private Long registration; // 用户记录创建日期。
    private Long lastAccess; //上次使用账户连接的日期。
    private String lastIP; //用户上次从该IP地址被连接至服务器。
    private String name; //客户的名字。废弃的字段。
    private String firstName; // 客户的名字。
    private String lastName; // 客户的姓氏。
    private String middleName; // 客户的中间名。
    private String country; // 客户的居住国家。
    private String city; // 客户的居住城市。
    private String state; // 用户的居住州（地区）。
    private String address; // 用户的地址。
    private String phone; // 用户的电话号码。
    private String email; // 用户的电子邮件地址。
    private String idCard; // 用户的身份证件号码。
    private String status; //客户的状态。
    private BigDecimal balance; // 客户的当前结余。
    private String mqid; // 用户的MetaQuotesID。

}
