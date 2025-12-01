package org.trade.payment.conf;


import io.jsonwebtoken.lang.Assert;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.DictBiz;
import org.springblade.system.feign.IDictBizClient;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.trade.payment.common.ShareDataService;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements ApplicationRunner {
	@Resource
	private  IDictBizClient dictBizClient;

	@Resource
	private ShareDataService shareDataService;

	@Override
	public void run(ApplicationArguments args) throws Exception {
		try{
			R<List<DictBiz>> dictBizListR = dictBizClient.getList("payment_channel_type");
			List<DictBiz> dictBizList = dictBizListR.getData();
			for(DictBiz dictBiz:dictBizList){
				shareDataService.putData(dictBiz.getDictKey(),dictBiz.getDictValue());
			}
		}catch (Exception e){
		}
	}

}
