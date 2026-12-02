
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springblade.core.test.BladeBootTest;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.plugin.email.EmailApplication;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.model.StrategyRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author Ricky
 * @since 2021/6/3 10:41
 */
@EnabledIfSystemProperty(named = "vts.delivery.integration", matches = "true")
@SpringBootTest(classes = EmailApplication.class)
@BladeBootTest(appName = "blade-email", profile = "dev", enableLoader = true)
public class DemoTest {

	@Autowired
	private MailBuilder mailBuilder;

	@Test
	public void contextLoads() {

		Map<String, Object> templateModel = new ConcurrentHashMap<>();
		templateModel.put("resultList", JsonUtil.parse("[{\n" + "\"info1\":\"11\",\n" + "\"info2\":\"22\",\n"
			+ "\"info3\":\"33\"}]", List.class));

		StrategyRequest request = new StrategyRequest();
		request.setTenantId("000000");
		request.setCode("code_test");
		request.setTemplateModel(templateModel);

		mailBuilder.getSenderServiceByTenantId("000000").sendEmailByStrategy(request);
	}
}
