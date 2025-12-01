package org.trade.payment.dto;

import lombok.Data;
import org.trade.payment.entity.ReceiveResource;

@Data
public class ReceiveResouceDTO extends ReceiveResource {

	private String startTime;

	private String endTime;

	private String address;

}
