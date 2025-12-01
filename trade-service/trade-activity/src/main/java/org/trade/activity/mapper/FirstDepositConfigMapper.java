
package org.trade.activity.mapper;

import org.trade.activity.entity.FirstDepositConfigEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.trade.activity.vo.FirstDepositConfigVO;


public interface FirstDepositConfigMapper extends BaseMapper<FirstDepositConfigEntity> {


	FirstDepositConfigVO firstDepositConfigQuery();
}
