package org.trade.websocket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.websocket.entity.ClientInfo;
import org.trade.websocket.vo.ClientInfoVO;

import java.util.List;

/**
 * Websocket 客户端信息 Mapper 接口
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface ClientInfoMapper extends BaseMapper<ClientInfo> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param clientInfoVO
	 * @return
	 */
	List<ClientInfoVO> selectLicensePage(IPage page, ClientInfoVO clientInfoVO);

}
