package org.springblade.plugin.license.util;

import com.alibaba.fastjson.JSONObject;
import org.springblade.plugin.license.vo.LicenseTypeProp;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springblade.system.vo.DictVO;

import java.util.*;
import java.util.stream.Collectors;

/**
 * License 字典工具类
 */
public class LicenseDictUtil {

	/**
	 * 根据类型获取字典的子节点
	 *
	 * @param dictList
	 * @param licType
	 * @return
	 */
	public static DictVO GetLicenseDictByType(List<Dict> dictList, String licType) {
		// 根据类型获取当前类型字典节点
		DictVO dict = dictList.stream()
				.filter(dictItem -> dictItem.getDictKey().equals(licType))
				.map(dictItem -> Objects.requireNonNull(BeanUtil.copy(dictItem, DictVO.class)))
				.findAny().get();
		// 获取当前节点的子节点
		List<DictVO> childrenList = dictList.stream()
				.filter(dictItem -> dictItem.getParentId().longValue() == dict.getId().longValue())
				.map(dictItem -> BeanUtil.copy(dictItem, DictVO.class))
				.collect(Collectors.toList());
		dict.setChildren(childrenList);
		return dict;
	}

	/**
	 * 获取授权属性列表
	 * @param licType
	 * @return
	 */
	public static List<LicenseTypeProp> authorizationInfoByLicType(String licType) {
		List<Dict> dictList = DictCache.getList(AppConstant.LIC_DICT_KEY);
		// 过滤出当前授权类型的字典信息
		List<DictVO> dictVOList = Func.toStrList(licType).stream()
				.map(item -> LicenseDictUtil.GetLicenseDictByType(dictList, item)).collect(Collectors.toList());

		// 格式化 lic 字符串为 JSON 对象
		JSONObject licJsonObj = JSONObject.parseObject(LicenseManage.getCurrentLicense());

		// 遍历 dictVOList , 组装 KEY value结构
		List<LicenseTypeProp> list = new ArrayList<>();
		dictVOList.forEach(dictVO -> {
			Map<String, Object> propsMap = new HashMap<>();
			// 遍历字典属性，组装key/value信息
			dictVO.getChildren().forEach(item -> {
				String prop = JSONObject.parseObject(item.getDictKey()).getString("prop");
				propsMap.put(prop, licJsonObj.get(prop));
			});
			list.add(new LicenseTypeProp(dictVO.getDictKey(), propsMap));
		});
		return list;
	}
}
