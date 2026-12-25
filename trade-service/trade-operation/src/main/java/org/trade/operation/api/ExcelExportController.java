package org.trade.operation.api;

import cn.idev.excel.EasyExcel;
import cn.idev.excel.util.ListUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.utils.OrderByUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.enums.BagOrderStatus;
import org.trade.operation.entity.StatUserEntity;
import org.trade.operation.entity.TradeBagOrderEntity;
import org.trade.operation.entity.TradeMoneyRecordsEntity;
import org.trade.operation.entity.TradeOrdersEntity;
import org.trade.operation.enums.RecordsType;
import org.trade.operation.enums.RetentionDeal;
import org.trade.operation.enums.RetentionType;
import org.trade.operation.enums.StatSymbolOrderBy;
import org.trade.operation.enums.UserTradingOrderByField;
import org.trade.operation.service.*;
import org.trade.operation.util.DateUtil;
import org.trade.operation.vo.*;
import org.trade.operation.vo.excel.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by lwb on 2024/11/1.
 * excel导出
 */
@RestController
@AllArgsConstructor
@RequestMapping("operationApi/excelExport")
@Tag(name = "导出excel")
public class ExcelExportController {

	@Autowired
	private ITradingService tradingService;

	@Autowired
	private IStatUserService statUserService;

	@Autowired
	private ITradeBagOrderService tradeBagOrderService;

	@Autowired
	private ITradeOrdersService tradeOrdersService;

	@Autowired
	private ITradeMoneyRecordsService tradeMoneyRecordsService;

	@Autowired
	private ITradeRecordsService tradeRecordsService;


	@GetMapping("/symbol")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "导出产品交易排行")
	public void symbol(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
					   @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
					   @Parameter(description = "排序", required = false) @RequestParam(name = "排序",required = false) StatSymbolOrderBy orderBy,
										HttpServletResponse response) throws IOException {

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if(orderBy != null){
			map.put("sort",orderBy.getSql());
		}else{
			map.put("sort", StatSymbolOrderBy.DEFAULTDESC.getSql());
		}
		List<StatSymbolVO> list = tradingService.findTrading(map);
		// 转换为excel对象
		List<StatSymbolExcel> excelList = BeanUtil.copy(list, StatSymbolExcel.class);
		setFileName("产品交易排行",response);
		EasyExcel.write(response.getOutputStream(), StatSymbolExcel.class).sheet("Sheet1").doWrite(excelList);
	}


	@GetMapping("/profit")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "导出盈利商品排行")
	public void profit(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
										@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
										HttpServletResponse response) throws IOException {

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		List<StatProfitVO> list = tradingService.findProfit(map);

		// 转换为excel对象
		List<StatProfitExcel> excelList = BeanUtil.copy(list, StatProfitExcel.class);
		setFileName("盈利商品排行",response);

		EasyExcel.write(response.getOutputStream(), StatProfitExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/loss")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "导出亏损商品排行")
	public void loss(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
									  @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
					 			HttpServletResponse response) throws IOException {
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		List<StatProfitVO> list = tradingService.findLoss(map);

		// 转换为excel对象
		List<StatProfitExcel> excelList = BeanUtil.copy(list, StatProfitExcel.class);
		setFileName("亏损商品排行",response);

		EasyExcel.write(response.getOutputStream(), StatProfitExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/user")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "导出用户交易排名")
	public void user(@Parameter(description = "开户开始时间:yyyy-MM-dd", required = false) String regStartTime,
											@Parameter(description = "开户结束时间:yyyy-MM-dd", required = false) String regEndTime,
											@Parameter(description = "首入开始时间:yyyy-MM-dd", required = false) String fastAStartTime,
											@Parameter(description = "首入结束时间:yyyy-MM-dd", required = false) String fastAEndTime,
											@Parameter(description = "开户渠道ID", required = false) Long channelId,
											@Parameter(description = "用户ID", required = false) Long clientId,
											@Parameter(description = "用户Uid", required = false) String userUid,
											@Parameter(description = "排序字段", required = false) String orderByField,
											@Parameter(description = "排序方式", required = false) String orderBy,
					 						HttpServletResponse response) throws IOException {

		Map map = new HashMap();
		if(channelId != null) map.put("channelId",channelId);
		if(clientId != null) map.put("clientId",clientId);
		if(StringUtils.isNotEmpty(userUid)) map.put("userUid",userUid);
		try{
			if(StringUtils.isNotEmpty(regStartTime)){
				map.put("regStartTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",regStartTime+" 00:00:00"));
			}
			if(StringUtils.isNotEmpty(regEndTime)){
				map.put("regEndTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",regEndTime+" 23:59:59"));
			}
			if(StringUtils.isNotEmpty(fastAStartTime)){
				map.put("fastAStartTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",fastAStartTime+" 00:00:00"));
			}
			if(StringUtils.isNotEmpty(fastAEndTime)){
				map.put("fastAEndTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",fastAEndTime+" 23:59:59"));
			}
		}catch (Exception e){
			Assert.isTrue(false,"日期格式化错误。");
		}

		// 增加排序字段（严格白名单映射）
		if (StringUtils.isNotBlank(orderByField)) {
			UserTradingOrderByField allowedField = UserTradingOrderByField.resolve(orderByField);
			Assert.notNull(allowedField, "Invalid orderByField");

			OrderByUtil.OrderBy parsedOrderBy = OrderByUtil.OrderBy.parse(orderBy);
			map.put("orderByField", allowedField.getColumnAlias());
			map.put("orderBy", parsedOrderBy != null ? parsedOrderBy : OrderByUtil.OrderBy.DESC);
		}

		List<StatUserTradingVO> list = tradingService.findAllUserTrading(map);
		// 转换为excel对象
		List<StatUserTradingVO> excelList = BeanUtil.copy(list, StatUserTradingVO.class);
		setFileName("用户交易排名",response);

		EasyExcel.write(response.getOutputStream(), StatUserTradingVO.class).sheet("Sheet1").doWrite(excelList);
	}


	@GetMapping("/statisticsDay")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "导出日统计用户数据")
	public void statisticsDay(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
												  @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
												  @Parameter(description = "获取类型：10、天，20、月", required = true) int type,
							  		Query query,HttpServletResponse response) throws IOException {
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		map.put("type",type);

		List<StatUserEntity> list = statUserService.findStatUserByPage(Condition.getPage(query),map).getRecords();

		// 转换为excel对象
		List<StatUserExcel> excelList = BeanUtil.copy(list, StatUserExcel.class);
		setFileName("日统计用户数据",response);

		EasyExcel.write(response.getOutputStream(), StatUserExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/retention")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "导出用户留存率")
	public void retention(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
								   @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
								   @Parameter(description = "渠道ID", required = false) String channelId,
								   @Parameter(description = "时间类型", required = false) @RequestParam(name = "retentionType",required = false) RetentionType retentionType,
								   @Parameter(description = "交易类型", required = false) @RequestParam(name = "dealType",required = false) RetentionDeal dealType,
								   Query query,HttpServletResponse response) throws IOException {
		Map map = new HashMap();
		if (StringUtils.isNotEmpty(startTime)) map.put("startDate",startTime);
		if (StringUtils.isNotEmpty(endTime)) map.put("endDate",endTime);
		if (StringUtils.isNotEmpty(channelId)) map.put("channelId",channelId);
		if (dealType != null && dealType != RetentionDeal.REGIST) map.put("dealType",dealType.getType());

		// 默认按天进行查询
		if (retentionType == null){
			retentionType = RetentionType.DAY;
		}

		// 是否按天进行查询
		if(retentionType.getType().equals(RetentionType.DAY.getType())){
			int day = 15;
			List<String> list = new ArrayList<>();
			for(int i = 1;i<=day;i++){
				list.add(i+"");
			}
			map.put("listDays",list);

			IPage<Map> pages = tradingService.findUserRetentionByPage(Condition.getPage(query),map);
			setFileName("按日统计用户留存率",response);

			List<List<String>> listHead = ListUtils.newArrayList();
			List<String> head0 = ListUtils.newArrayList();
			head0.add("日期");
			List<String> head1 = ListUtils.newArrayList();
			head1.add("新增用户数");

			listHead.add(head0);
			listHead.add(head1);
			for(int i = 1;i<=day;i++){
				List<String> head2 = ListUtils.newArrayList();
				head2.add(i + "天");
				listHead.add(head2);
			}

			List<List<String>> listData = ListUtils.newArrayList();


			List<Map> listR = pages.getRecords();
			for(Map exMap : listR){
				List<String> headData0 = ListUtils.newArrayList();
				headData0.add(exMap.get("show_date_str").toString());

				try{
					headData0.add(exMap.get("reg_user").toString());
					for(int i = 1;i<=day;i++){
						String num = exMap.get("active_"+i+"_day").toString();
						if(num.equals("0")){
							continue;
						}
						headData0.add(num);
					}
				}catch (Exception e){
					e.printStackTrace();
				}
				listData.add(headData0);
			}
			EasyExcel.write(response.getOutputStream()).head(listHead).sheet("Sheet1").doWrite(listData);
		}else{

			// 按月查询
			IPage<Map> pages = tradingService.findUserRetentionByPageMonth(Condition.getPage(query),map);
			setFileName("按月统计用户留存率",response);

			List<List<String>> listHead = ListUtils.newArrayList();
			List<String> head0 = ListUtils.newArrayList();
			head0.add("日期");
			List<String> head1 = ListUtils.newArrayList();
			head1.add("新增用户数");

			listHead.add(head0);
			listHead.add(head1);
			for(int i = 1;i<=12;i++){
				List<String> head2 = ListUtils.newArrayList();
				head2.add(i + "月");
				listHead.add(head2);
			}

			List<List<String>> listData = ListUtils.newArrayList();


			List<Map> listR = pages.getRecords();
			for(Map exMap : listR){
				List<String> headData0 = ListUtils.newArrayList();
				headData0.add(exMap.get("show_date_str").toString());

				try{
					headData0.add(exMap.get("reg_user").toString());
					for(int i = 1;i<=12;i++){
						String num = exMap.get("active_"+i+"_month").toString();
						if(num.equals("0")){
							continue;
						}
						headData0.add(num);
					}
				}catch (Exception e){
					e.printStackTrace();
				}
				listData.add(headData0);
			}

			EasyExcel.write(response.getOutputStream()).head(listHead).sheet("Sheet1").doWrite(listData);
		}
	}

	@GetMapping("/channel")
	@ApiOperationSupport(order = 8)
	@Operation(summary = "统计渠道报表")
	public void channel(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
										   @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
										   @Parameter(description = "渠道ID", required = false)String channelId,
										   Query query,HttpServletResponse response) throws IOException {
		Map map = new HashMap();
		if (StringUtils.isNotEmpty(startTime)) map.put("startDate",startTime);
		if (StringUtils.isNotEmpty(endTime)) map.put("endDate",endTime);
		if (StringUtils.isNotEmpty(channelId)) map.put("channelId",channelId);
		IPage<StatChannelVO> pages = tradingService.findChannelByPage(Condition.getPage(query),map);

		// 转换为excel对象
		List<StatChannelExcel> excelList = BeanUtil.copy(pages.getRecords(), StatChannelExcel.class);
		setFileName("渠道报表",response);
		EasyExcel.write(response.getOutputStream(), StatChannelExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/statAccount")
	@ApiOperationSupport(order = 8)
	@Operation(summary = "客户管理数据统计")
	public void statAccount(@Parameter(description = "注册开始时间:yyyy-MM-dd", required = false) String startTime,
											   @Parameter(description = "注册结束时间:yyyy-MM-dd", required = false) String endTime,
											   @Parameter(description = "最后登录开始时间:yyyy-MM-dd", required = false) String lastLoginStartTime,
											   @Parameter(description = "最后登录结束时间:yyyy-MM-dd", required = false) String lastLoginEndTime,
											   @Parameter(description = "首入开始时间:yyyy-MM-dd", required = false) String fastAStartTime,
											   @Parameter(description = "首入结束时间:yyyy-MM-dd", required = false) String fastAEndTime,
											   @Parameter(description = "渠道ID", required = false)String channelId,
											   @Parameter(description = "用户UID", required = false)String userUid,
											   @Parameter(description = "用户ID", required = false)String clientId,
											   Query query,HttpServletResponse response) throws IOException {
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		try{
			if(StringUtils.isNotEmpty(lastLoginStartTime)){
				map.put("lastLoginStartTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",lastLoginStartTime+" 00:00:00"));
			}
			if(StringUtils.isNotEmpty(lastLoginEndTime)){
				map.put("lastLoginEndTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",lastLoginEndTime+" 23:59:59"));
			}
			if(StringUtils.isNotEmpty(fastAStartTime)){
				map.put("fastAStartTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",fastAStartTime+" 00:00:00"));
			}
			if(StringUtils.isNotEmpty(fastAEndTime)){
				map.put("fastAEndTime",DateUtil.getDate("yyyy-MM-dd HH:mm:ss",fastAEndTime+" 23:59:59"));
			}
		}catch (Exception e){
			Assert.isTrue(false,"日期格式化错误。");
		}
		if (StringUtils.isNotEmpty(channelId)) map.put("channelId",channelId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (StringUtils.isNotEmpty(userUid)) map.put("userUid",userUid);
		IPage<StatAccountVO> pages = tradingService.findStatAccount(Condition.getPage(query),map);

		// 转换为excel对象
		List<StatAccountExcel> excelList = BeanUtil.copy(pages.getRecords(), StatAccountExcel.class);
		setFileName("客户详情",response);
		EasyExcel.write(response.getOutputStream(), StatAccountExcel.class).sheet("Sheet1").doWrite(excelList);

	}

	@GetMapping("/positions")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "交易信息-持仓列表/成交历史")
	public void positions(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
												   @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
												   @Parameter(description = "交易状态", required = false) @RequestParam(required = false) BagOrderStatus status,
												   @Parameter(description = "账户类型", required = false)String accountGroupId,
												   @Parameter(description = "交易账号", required = false)String tradeAccountId,
												   @Parameter(description = "账户ID", required = false)String clientId,
												   Query query,HttpServletResponse response) throws IOException {
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (status != null){
			map.put("status",status.getCode());
		}

		IPage<TradeBagOrderEntity> pages = tradeBagOrderService.findBagOrderByPage(Condition.getPage(query),map);

		// 转换为excel对象
		List<TradeBagOrderExcel> excelList = ListUtils.newArrayList();
		for(TradeBagOrderEntity entity : pages.getRecords()){
			TradeBagOrderExcel orderExcel = BeanUtil.copyProperties(entity,TradeBagOrderExcel.class);
			orderExcel.setMode(entity.getMode() == null ? null:entity.getMode().getName());
			orderExcel.setBuySell(entity.getBuySell() == null ? null:entity.getBuySell().getName());
			orderExcel.setMarginType(entity.getMarginType() == null ? null:entity.getMarginType().getName());
			orderExcel.setStatus(entity.getStatus() == null ? null:entity.getStatus().getName());
			excelList.add(orderExcel);
		}

		if(status == BagOrderStatus.BAG){
			setFileName("持仓列表",response);
		}if(status == BagOrderStatus.FINISH){
			setFileName("仓位历史历史",response);
		}else{
			setFileName("持仓订单列表",response);
		}
		EasyExcel.write(response.getOutputStream(), TradeBagOrderExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/currentOrder")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "交易信息-当前委托")
	public void currentOrder(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													@Parameter(description = "账户类型", required = false)String accountGroupId,
													@Parameter(description = "交易账号", required = false)String tradeAccountId,
													@Parameter(description = "账号ID", required = false)String clientId,
													Query query,HttpServletResponse response) throws IOException {

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);

		IPage<TradeOrdersEntity> pages = tradeOrdersService.currentOrder(Condition.getPage(query),map);

		// 转换为excel对象
		List<TradeOrdersExcel> excelList = ListUtils.newArrayList();
		for(TradeOrdersEntity entity : pages.getRecords()){
			TradeOrdersExcel orderExcel = BeanUtil.copyProperties(entity,TradeOrdersExcel.class);

			orderExcel.setMode(entity.getMode() == null ? null:entity.getMode().getName());
			orderExcel.setBuySell(entity.getBuySell() == null ? null:entity.getBuySell().getName());
			orderExcel.setType(entity.getType() == null ? null:entity.getType().getName());
			orderExcel.setMarginType(entity.getMarginType() == null ? null:entity.getMarginType().getName());
			orderExcel.setStatus(entity.getStatus() == null ? null:entity.getStatus().getName());
			orderExcel.setInOut(entity.getInOut() == null ? null:entity.getInOut().getName());
			excelList.add(orderExcel);
		}

		setFileName("当前委托",response);
		EasyExcel.write(response.getOutputStream(), TradeOrdersExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/historyOrder")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "交易信息-历史委托")
	public void historyOrder(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													@Parameter(description = "账户类型", required = false)String accountGroupId,
													@Parameter(description = "交易账号", required = false)String tradeAccountId,
													@Parameter(description = "账号ID", required = false)String clientId,
													Query query,HttpServletResponse response) throws IOException {

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);


		IPage<TradeOrdersEntity> pages = tradeOrdersService.historyOrder(Condition.getPage(query),map);
		List<TradeOrdersExcel> excelList = ListUtils.newArrayList();
		for(TradeOrdersEntity entity : pages.getRecords()){
			TradeOrdersExcel orderExcel = BeanUtil.copyProperties(entity,TradeOrdersExcel.class);
			orderExcel.setMode(entity.getMode() == null ? null:entity.getMode().getName());
			orderExcel.setBuySell(entity.getBuySell() == null ? null:entity.getBuySell().getName());
			orderExcel.setType(entity.getType() == null ? null:entity.getType().getName());
			orderExcel.setMarginType(entity.getMarginType() == null ? null:entity.getMarginType().getName());
			orderExcel.setStatus(entity.getStatus() == null ? null:entity.getStatus().getName());
			orderExcel.setInOut(entity.getInOut() == null ? null:entity.getInOut().getName());
			excelList.add(orderExcel);
		}
		setFileName("历史委托",response);
		EasyExcel.write(response.getOutputStream(), TradeOrdersExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/moneyLog")
	@ApiOperationSupport(order = 15)
	@Operation(summary = "资金流水")
	public void moneyLog(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													  @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													  @Parameter(description = "账户类型", required = false)String accountGroupId,
													  @Parameter(description = "交易账号", required = false)String tradeAccountId,
													  @Parameter(description = "账号ID", required = false)String clientId,
													  @Parameter(description = "资金类型", required = false) @RequestParam(required = false,name = "recordsType") RecordsType recordsType,
													  Query query,HttpServletResponse response) throws IOException {
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (recordsType != null) map.put("recordsType",recordsType.getType());


		IPage<TradeMoneyRecordsEntity> pages = tradeMoneyRecordsService.findAllByMoneyByPage(Condition.getPage(query), map);
		List<TradeMoneyRecordsExcel> excelList = ListUtils.newArrayList();
		for(TradeMoneyRecordsEntity entity : pages.getRecords()){
			TradeMoneyRecordsExcel orderExcel = BeanUtil.copyProperties(entity,TradeMoneyRecordsExcel.class);
			orderExcel.setType(entity.getType() == null ? null:entity.getType().getName());
			excelList.add(orderExcel);
		}

		setFileName("资金流水",response);
		EasyExcel.write(response.getOutputStream(), TradeMoneyRecordsExcel.class).sheet("Sheet1").doWrite(excelList);
	}

	@GetMapping("/records")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "交易信息-历史成交")
	public void records(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
											@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
											@Parameter(description = "账户类型", required = false)String accountGroupId,
											@Parameter(description = "交易账号", required = false)String tradeAccountId,
											@Parameter(description = "账号ID", required = false)String clientId,
											Query query,HttpServletResponse response) throws IOException {

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);

		IPage<TradeRecordsVO> pages = tradeRecordsService.findRecordsByPage(Condition.getPage(query), map);
		List<TradeRecordsExcel> excelList = ListUtils.newArrayList();
		for(TradeRecordsVO entity : pages.getRecords()){
			TradeRecordsExcel orderExcel = BeanUtil.copyProperties(entity,TradeRecordsExcel.class);
			orderExcel.setMode(entity.getMode() == null ? null:entity.getMode().getName());
			orderExcel.setBuySell(entity.getBuySell() == null ? null:entity.getBuySell().getName());
			orderExcel.setInOut(entity.getInOut() == null ? null:entity.getInOut().getName());
			excelList.add(orderExcel);
		}

		setFileName("历史成交记录",response);
		EasyExcel.write(response.getOutputStream(), TradeRecordsExcel.class).sheet("Sheet1").doWrite(excelList);

	}

	private void setFileName(String fileName,HttpServletResponse response){
		try{
			// excel 导出
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");
			String fileNameEncoder = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileNameEncoder + ".xlsx");
		}catch (Exception e){
			Assert.isTrue(false,"excel filename exception.");
		}
	}

}
