package org.springblade.plugin.email.utils;

import freemarker.template.Configuration;
import freemarker.template.Template;
import lombok.SneakyThrows;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.IResultCode;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RegexUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.email.cache.EmailCache;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.model.*;
import org.springblade.system.cache.ParamCache;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static org.springblade.plugin.email.constant.EmailConstant.*;

/**
 * @author Ricky
 * @description
 * @since 2020/3/17 16:53
 */
public class MailUtils {
	/**
	 * 收件人最大个数
	 */
	private static final int TO_MAX_SIZE = 100;

	public static String[]  processToCcBccName(String address){
		String[] addresses = Func.toStrArray(StringPool.SEMICOLON, address);
		int length = addresses.length;
		String[] res = new String[length];
		for (int i = 0; i < length; i++){
			res[i] = processAddress(addresses[i]);
		}
		return res;
	}

	public static String processAddress(String address){
		String[] data = Func.split(address, StringPool.AT);
		String temp = StringUtil.builder().append(data[0]).append(StringPool.LEFT_CHEV).append(address).append(StringPool.RIGHT_CHEV).toString();
		return temp;
	}

	public static String processComAddress(String address){
		String[] addresses = Func.toStrArray(StringPool.SEMICOLON, address);
		if (Func.isEmpty(addresses)){
			return StringPool.EMPTY;
		}
		int length = addresses.length;
		List<ComAddressee> comAddresseeList = new ArrayList<>(length);
		for (int i = 0; i < length; i++){
			String[] data = Func.split(addresses[i], StringPool.AT);
			comAddresseeList.add(ComAddressee.builder().name(data[0]).email(addresses[i]).build());
		}
		if (Func.isNotEmpty(comAddresseeList)){
			return JsonUtil.toJson(comAddresseeList);
		}
		return StringPool.EMPTY;
	}

	public static void checkEmail(MailRequest mailRequest) {
		String[] toS= Func.requireNotNull(Func.toStrArray(StringPool.SEMICOLON, mailRequest.getTo()));
		String[] ccS = Func.requireNotNull(Func.toStrArray(StringPool.SEMICOLON, mailRequest.getCc()));

		//校验收件人、抄送人
		validateToCcBcc(toS, MailResultCode.TOO_LENGTH_VALID_ERROR, MailResultCode.TOO_FORMAT_VALID_ERROR);
		validateToCcBcc(ccS, MailResultCode.CC_LENGTH_VALID_ERROR, MailResultCode.CC_FORMAT_VALID_ERROR);
	}

	/**
	 * 校验收件人、抄送人
	 */
	private static void validateToCcBcc(String[] data, IResultCode lengthCode, IResultCode formatCode){
		int size = data.length;
		//人数校验
		if (size > TO_MAX_SIZE){
			throw new ServiceException(lengthCode);
		}
		//格式校验
		for(int index = 0; index < size; index ++){
			if(!RegexUtil.match(RegexUtil.EMAIL, data[index].trim())){
				throw new ServiceException(formatCode);
			}
		}
	}


	/**
	 * 参数校验
	 */
	public static void validateStrategyParam(StrategyRequest strategyRequest){
		if (Func.isBlank(strategyRequest.getTenantId())) {
			throw new ServiceException("邮件发送参数：TenantId不能为空");
		}

		if (Func.isBlank(strategyRequest.getCode())) {
			throw new ServiceException("邮件发送参数：code不能为空");
		}

		if (Func.isEmpty(strategyRequest.getTemplateModel())) {
			throw new ServiceException("邮件发送参数：templateModel不能为空");
		}
	}


	/**
	 * 参数校验
	 */
	public static void validateTemplateParam(TemplateRequest templateRequest){
		if (Func.isBlank(templateRequest.getTenantId())) {
			throw new ServiceException("邮件发送参数：TenantId不能为空");
		}

		if (Func.isBlank(templateRequest.getCode())) {
			throw new ServiceException("邮件发送参数：code不能为空");
		}

		if (Func.isEmpty(templateRequest.getTemplateModel())) {
			throw new ServiceException("邮件发送参数：templateModel不能为空");
		}
	}


	/**
	 * 格式化邮箱信息
	 */
	public static String processUser(String userId) {
		List<EmailPlatAddress> receivers = EmailCache.getReceiverByIds(userId);
		StringBuilder sb = new StringBuilder();
		if (Func.isNotEmpty(receivers)) {
			Iterator<EmailPlatAddress> it = receivers.iterator();
			while (it.hasNext()) {
				EmailPlatAddress platAddress = it.next();
				String[] groupElement = Func.split(platAddress.getGroupElement(), StringPool.COMMA);
				if (Func.isNotEmpty(groupElement)){
					for (int i = 0; i < groupElement.length; i++) {
						if (i == 0) {
							sb.append(groupElement[i]);
						} else {
							sb.append(StringPool.COMMA).append(groupElement[i]);
						}
					}
					if (it.hasNext()) {
						sb.append(StringPool.COMMA);
					}
				}
			}
		}
		return sb.toString();
	}

	/**
	 * 格式化模版数据
	 */
	@SneakyThrows
	public static String processContent(String templateId, StrategyRequest request){
		return processTemplateContent(templateId, request.getTemplateModel());
	}

	/**
	 * 格式化模版数据
	 */
	@SneakyThrows
	public static String processTemplateContent(String templateId, Map<String, Object> templateModel){
		Configuration configuration = new Configuration(Configuration.VERSION_2_3_28);
		//模版路径
		String path = Func.toStr(ParamCache.getValue(MAIL_POLICY_PATH), MAIL_DEFAULT_PATH);
		File folder = new File(path);

		if (!folder.exists() && !folder.isDirectory()) {
			throw new ServiceException("邮件发送失败，模版路径不存在，请先创建邮件模版");
		}
		configuration.setDirectoryForTemplateLoading(new File(path));
		String tempName = StringUtil.builder(templateId, StringPool.DOT, FTL_FILE_TYPE).toString();
		String content = FreeMarkerTemplateUtils.processTemplateIntoString(configuration.getTemplate(tempName), templateModel);
		return content;
	}
}
