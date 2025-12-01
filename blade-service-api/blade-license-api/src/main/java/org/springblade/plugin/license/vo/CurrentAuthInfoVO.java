package org.springblade.plugin.license.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.license.entity.CurrentAuthInfo;

@Data
@EqualsAndHashCode(callSuper = true)
public class CurrentAuthInfoVO extends CurrentAuthInfo {
	private static final long serialVersionUID = 1L;

}
