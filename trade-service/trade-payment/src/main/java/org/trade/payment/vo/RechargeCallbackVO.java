package org.trade.payment.vo;

import lombok.Data;

@Data
public class RechargeCallbackVO {

	private String chain_id;
	private String pid;
	private String cid;
	private String token_id;
	private String currency;
	private String address;
	private String amount;
	private String status;
	private String txid;
	private String block_height;
	private String block_time;
	private String memo;
	private String nonce;
	private String timestamp;
}
