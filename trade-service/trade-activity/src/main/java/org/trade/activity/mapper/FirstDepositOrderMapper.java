
package org.trade.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.trade.activity.dto.FirstDepositOrderDTO;
import org.trade.activity.dto.MyActivityListDTO;
import org.trade.activity.entity.FirstDepositConfigEntity;
import org.trade.activity.entity.FirstDepositOrderEntity;
import org.trade.activity.vo.FirstDepositOrderVO;
import org.trade.activity.vo.MyActivityListVO;


public interface FirstDepositOrderMapper extends BaseMapper<FirstDepositOrderEntity> {


	IPage<FirstDepositOrderVO> selectOrderPage(IPage page, @Param("dto") FirstDepositOrderDTO firstDepositOrderDTO);

	IPage<MyActivityListVO> myActivityPage(IPage page, @Param("dto") MyActivityListDTO myActivityListDTO);

	@Select("SELECT * FROM activity_first_deposit_order WHERE user_id = #{userId} LIMIT 1 FOR UPDATE")
	FirstDepositOrderEntity lockByUserId(@Param("userId") Long userId);

	@Select("SELECT COUNT(*) FROM activity_first_deposit_credit WHERE money_record_id = #{id}")
	int creditExists(@Param("id") long id);

	@Insert("INSERT INTO activity_first_deposit_credit (money_record_id, activity_order_no) VALUES (#{id}, #{orderNo})")
	int recordCredit(@Param("id") long id, @Param("orderNo") String orderNo);

	FirstDepositOrderEntity selectByUserId(@Param("userId") Long userId);
}
