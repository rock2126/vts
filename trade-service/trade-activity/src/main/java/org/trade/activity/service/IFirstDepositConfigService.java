
package org.trade.activity.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.activity.dto.FirstDepositConfigDTO;
import org.trade.activity.entity.FirstDepositConfigEntity;
import org.trade.activity.entity.FirstDepositOrderEntity;
import org.trade.activity.vo.FirstDepositConfigVO;

public interface IFirstDepositConfigService  extends IService<FirstDepositConfigEntity> {

	FirstDepositConfigVO firstDepositConfigQuery();

	Boolean saveOrUpdate(FirstDepositConfigDTO firstDepositConfigDTO);
}
