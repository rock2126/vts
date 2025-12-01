
package org.trade.payment.mapper;

import org.trade.payment.entity.RechargeAddressEntity;
import org.trade.payment.vo.RechargeAddressVO;
import org.trade.payment.excel.RechargeAddressExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户充值地址表 Mapper 接口
 *
 * @author BladeX
 * @since 2024-12-11
 */
public interface RechargeAddressMapper extends BaseMapper<RechargeAddressEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param rechargeAddress
	 * @return
	 */
	List<RechargeAddressVO> selectRechargeAddressPage(IPage page, RechargeAddressVO rechargeAddress);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<RechargeAddressExcel> exportRechargeAddress(@Param("ew") Wrapper<RechargeAddressEntity> queryWrapper);

}
