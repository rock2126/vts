package org.springblade.common.log;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContentLog {


	private String platform;
	private String sender;
	private String description;
	private String params;
	private String response;
}
