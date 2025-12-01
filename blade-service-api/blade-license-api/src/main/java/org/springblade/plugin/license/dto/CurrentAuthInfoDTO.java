package org.springblade.plugin.license.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.license.entity.CurrentAuthInfo;

@Data
@EqualsAndHashCode(callSuper = true)
public class CurrentAuthInfoDTO extends CurrentAuthInfo {
	private static final long serialVersionUID = 1L;

}
