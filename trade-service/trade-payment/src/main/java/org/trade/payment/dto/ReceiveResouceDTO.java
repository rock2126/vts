package org.trade.payment.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.payment.entity.ReceiveResource;

@Data
@EqualsAndHashCode(callSuper = false)
public class ReceiveResouceDTO extends ReceiveResource {

	private String startTime;

	private String endTime;

	private String address;

}
