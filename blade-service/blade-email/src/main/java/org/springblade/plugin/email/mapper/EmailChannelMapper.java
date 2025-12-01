package org.springblade.plugin.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.springblade.plugin.email.dto.EmailChannelDTO;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.vo.EmailChannelVO;

import java.util.List;

public interface EmailChannelMapper extends BaseMapper<EmailChannel>{

	List<EmailChannelVO> selectEmailChannelPage(IPage page, @Param("dto") EmailChannelDTO emailSendRecordDTO);

	@Update("UPDATE blade_email_channel SET status = 1 WHERE status = 2 AND id NOT IN (#{id})")
	void updateStatusToDisabled(@Param("id") Long id);
}
