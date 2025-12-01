
package org.trade.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.activity.dto.FirstDepositOrderDTO;
import org.trade.activity.dto.MyActivityListDTO;
import org.trade.activity.entity.FirstDepositConfigEntity;
import org.trade.activity.entity.FirstDepositOrderEntity;
import org.trade.activity.vo.FirstDepositOrderVO;
import org.trade.activity.vo.MyActivityListVO;


public interface FirstDepositOrderMapper extends BaseMapper<FirstDepositOrderEntity> {


	IPage<FirstDepositOrderVO> selectOrderPage(IPage page, @Param("dto") FirstDepositOrderDTO firstDepositOrderDTO);

	IPage<MyActivityListVO> myActivityPage(IPage page, @Param("dto") MyActivityListDTO myActivityListDTO);

	FirstDepositOrderEntity selectByUserId(@Param("userId") Long userId);
}
