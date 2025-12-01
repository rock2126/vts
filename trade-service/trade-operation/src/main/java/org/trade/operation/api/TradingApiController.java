package org.trade.operation.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.utils.OrderByUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.OrderUtils;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.operation.dto.SymbolReqDTO;
import org.trade.operation.enums.PreferenceSymbolType;
import org.trade.operation.enums.RetentionDeal;
import org.trade.operation.enums.RetentionType;
import org.trade.operation.enums.StatSymbolOrderBy;
import org.trade.operation.service.*;
import org.trade.operation.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.operation.entity.StatUserEntity;
import org.trade.operation.vo.*;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@AllArgsConstructor
@RequestMapping("operationApi/trading")
@Api(value = "交易数据统计", tags = "交易数据统计")
public class TradingApiController {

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

	@GetMapping("/symbol")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "产品交易排名")
	public R<List<StatSymbolVO>> symbol(@ApiParam(value = "开始时间:yyyy-MM-dd", required = false) String startTime,
										 @ApiParam(value = "结束时间:yyyy-MM-dd", required = false) String endTime,
										@ApiParam(value = "排序", required = false) @RequestParam(name = "排序",required = false) StatSymbolOrderBy orderBy
										){
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if(orderBy != null){
			map.put("sort",orderBy.getSql());
		}else{
			map.put("sort", StatSymbolOrderBy.DEFAULTDESC.getSql());
		}
		return R.data(tradingService.findTrading(map));
	}

	@GetMapping("/profit")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "盈利商品排行")
	public R<List<StatProfitVO>> profit(@ApiParam(value = "开始时间:yyyy-MM-dd", required = false) String startTime,
										@ApiParam(value = "结束时间:yyyy-MM-dd", required = false) String endTime){

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		return R.data(tradingService.findProfit(map));
	}

	@GetMapping("/loss")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "亏损商品排行")
	public R<List<StatProfitVO>> loss(@ApiParam(value = "开始时间:yyyy-MM-dd", required = false) String startTime,
										@ApiParam(value = "结束时间:yyyy-MM-dd", required = false) String endTime){
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		return R.data(tradingService.findLoss(map));
	}



	@GetMapping("/statisticsDay")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "按日统计用户数据")
	public R<IPage<StatUserEntity>> statisticsDay(@ApiParam(value = "开始时间:yyyy-MM-dd", required = false) String startTime,
												 @ApiParam(value = "结束时间:yyyy-MM-dd", required = false) String endTime,
												 @ApiParam(value = "获取类型：10、天，20、月", required = true) int type,
												  Query query){
		Map map = new HashMap();
		DateUtil.formatDateStr(startTime,endTime,map);
//		if (StringUtils.isNotEmpty(startTime)) map.put("startDate",startTime);
//		if (StringUtils.isNotEmpty(endTime)) map.put("endDate",endTime);
		map.put("type",type);
		return R.data(statUserService.findStatUserByPage(Condition.getPage(query),map));
	}

	@GetMapping("/retention")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "统计用户留存率")
	public R<IPage<Map>> retention(@ApiParam(value = "开始时间:yyyy-MM-dd", required = false) String startTime,
								   @ApiParam(value = "结束时间:yyyy-MM-dd", required = false) String endTime,
								   @ApiParam(value = "渠道ID", required = false) String channelId,
								   @ApiParam(value = "时间类型", required = false) @RequestParam(name = "retentionType",required = false) RetentionType retentionType,
								   @ApiParam(value = "交易类型", required = false) @RequestParam(name = "dealType",required = false)  RetentionDeal dealType,
								   Query query){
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
			return R.data(pages);
		}else{
			 // 按月查询
			IPage<Map> pages = tradingService.findUserRetentionByPageMonth(Condition.getPage(query),map);
			return R.data(pages);
		}
	}


	@GetMapping("/moneyPosition")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "现金头寸报表")
	public R<List<StatMoneyPositionVO>> moneyPosition(SymbolReqDTO symbolReqDTO) {
		List<StatMoneyPositionVO> pages = tradingService.findMoneyPosition(symbolReqDTO.getSymbol());
		return R.data(pages);
	}



//	@GetMapping("/fristAUser")
//	@ApiOperationSupport(order = 18)
//	@ApiOperation(value = "首A用户明细")
//	public R<IPage<StatFristAUserVO>> fristAUser(@ApiParam(value = "开始时间:yyyy-MM-dd", required = false) String startTime,
//												  @ApiParam(value = "结束时间:yyyy-MM-dd", required = false) String endTime,
//												  @ApiParam(value = "开户渠道", required = false)String accountGroupId,
//												  @ApiParam(value = "交易账号", required = false)String tradeAccountId,
//												  Query query){
//		Map map = new HashMap();
//		DateUtil.formatDate(startTime,endTime,map);
//		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
//		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
//		return R.data(tradingService.findFristAUser(Condition.getPage(query),map));
//	}

	@GetMapping("/findCRMMoneyByDay")
	@ApiOperationSupport(order = 19)
	@ApiOperation(value = "按天查询首页CRM资金统计")
	public R<StatCrmMoneyVO> findCRMMoneyByDay(@ApiParam(value = "开始时间:yyyy-MM-dd，默认当天", required = false) String startTime,
											   @ApiParam(value = "结束时间:yyyy-MM-dd，默认当天", required = false) String endTime){
		Map map = new HashMap();
		// 默认当天
		if(StringUtils.isEmpty(startTime) && StringUtils.isEmpty(endTime)){
			startTime = DateUtil.getNowFormat("yyyy-MM-dd");
			endTime = startTime;
			DateUtil.formatDate(startTime,endTime,map);
		}else{
			DateUtil.formatDate(startTime,endTime,map);
		}
		return R.data(tradingService.findCrmMoney(map));
	}

	@GetMapping("/findCRMMoneyByMonth")
	@ApiOperationSupport(order = 20)
	@ApiOperation(value = "按月查询首页CRM资金统计")
	public R<StatCrmMoneyVO> findCRMMoneyByMonth(@ApiParam(value = "查询月份:yyyy-MM，默认当前月", required = false) @RequestParam(name = "month",required = false) String month){
		String fristDayStr = null;
		String lastDayStr = null;

		if(StringUtils.isEmpty(month)){
			//默认获取获取当前月的第一天和最后一天
			LocalDate firstMonth = LocalDate.now().withDayOfMonth(1);
			fristDayStr = firstMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
			LocalDate lastMonth = LocalDate.now().withDayOfMonth(firstMonth.lengthOfMonth());
			lastDayStr = lastMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		}else{
			Date date = DateUtil.getDate("yyyy-MM",month);
			if(date == null){
				Assert.isTrue(false,"参数异常。");
			}

			// 将Date对象转换为LocalDate对象
			LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

			int year = localDate.getYear(); // 获取年份
			int monthInt = localDate.getMonthValue(); // 获取月份

			// 获取指定年月的 YearMonth 对象
			YearMonth yearMonth = YearMonth.of(year, monthInt);

			// 获取该月的第一天
			fristDayStr = yearMonth.atDay(1).format(DateTimeFormatter.ISO_LOCAL_DATE);

			// 获取该月的最后一天
			lastDayStr = yearMonth.atEndOfMonth().format(DateTimeFormatter.ISO_LOCAL_DATE);

		}
		Map map = new HashMap();
		DateUtil.formatDate(fristDayStr,lastDayStr,map);
		return R.data(tradingService.findCrmMoney(map));
	}

	@GetMapping("/findGMVByDay")
	@ApiOperationSupport(order = 21)
	@ApiOperation(value = "按天查询首页CRM平台交易额")
	public R<List<Map>> findGMVByDay(@ApiParam(value = "开始时间:yyyy-MM-dd，默认当天", required = false) String startTime,
												@ApiParam(value = "结束时间:yyyy-MM-dd，默认当天", required = false) String endTime,
									 @ApiParam(value = "交易类型", required = false)@RequestParam(name = "preferenceSymbolType",required = false) PreferenceSymbolType preferenceSymbolType){
		Map map = new HashMap();
		// 默认当天
		if(StringUtils.isEmpty(startTime) && StringUtils.isEmpty(endTime)){
			startTime = DateUtil.getNowFormat("yyyy-MM-dd");
			endTime = startTime;
			DateUtil.formatDate(startTime,endTime,map);
		}else{
			DateUtil.formatDate(startTime,endTime,map);
		}
		if(preferenceSymbolType == null){
			map.put("preferenceSymbolType",PreferenceSymbolType.AMOUNT.getType());
		}else {
			map.put("preferenceSymbolType",preferenceSymbolType.getType());
		}
		return R.data(tradingService.findGMV(map));
	}

	@GetMapping("/findGMVByMonth")
	@ApiOperationSupport(order = 22)
	@ApiOperation(value = "按月查询首页CRM平台交易额")
	public R<List<Map>> findGMVByMonth(
		@ApiParam(value = "查询月份:yyyy-MM，默认当前月", required = false) @RequestParam(name = "month",required = false) String month,
			@ApiParam(value = "交易类型", required = false)@RequestParam(name = "preferenceSymbolType",required = false) PreferenceSymbolType preferenceSymbolType){

		String fristDayStr = null;
		String lastDayStr = null;
		if(StringUtils.isEmpty(month)){
			//默认获取获取当前月的第一天和最后一天
			LocalDate firstMonth = LocalDate.now().withDayOfMonth(1);
			fristDayStr = firstMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
			LocalDate lastMonth = LocalDate.now().withDayOfMonth(firstMonth.lengthOfMonth());
			lastDayStr = lastMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		}else{
			Date date = DateUtil.getDate("yyyy-MM",month);
			if(date == null){
				Assert.isTrue(false,"参数异常。");
			}

			// 将Date对象转换为LocalDate对象
			LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

			int year = localDate.getYear(); // 获取年份
			int monthInt = localDate.getMonthValue(); // 获取月份

			// 获取指定年月的 YearMonth 对象
			YearMonth yearMonth = YearMonth.of(year, monthInt);

			// 获取该月的第一天
			fristDayStr = yearMonth.atDay(1).format(DateTimeFormatter.ISO_LOCAL_DATE);

			// 获取该月的最后一天
			lastDayStr = yearMonth.atEndOfMonth().format(DateTimeFormatter.ISO_LOCAL_DATE);

		}

		Map map = new HashMap();
		DateUtil.formatDate(fristDayStr,lastDayStr,map);

		if(preferenceSymbolType == null){
			map.put("preferenceSymbolType",PreferenceSymbolType.AMOUNT.getType());
		}else {
			map.put("preferenceSymbolType",preferenceSymbolType.getType());
		}
		return R.data(tradingService.findGMV(map));
	}

	@GetMapping("/findCloseMoney")
	@ApiOperationSupport(order = 22)
	@ApiOperation(value = "平台结算资金")
	public R<List<StatCloseMoneyVO>> findCloseMoney(@ApiParam(value = "结束时间:yyyy-MM-dd", required = true) @RequestParam(name = "startTime") String startTime,
													 @ApiParam(value = "显示天数", required = true) @RequestParam(name = "size") int size) throws Exception{

		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = simpleDateFormat.parse(startTime);
		return R.data(tradingService.findCloseMoney(date,size));
	}

	@GetMapping("/findCrmTradingLine")
	@ApiOperationSupport(order = 23)
	@ApiOperation(value = "首页CRM平仓开仓交易量图表")
	public R<List<StatCrmTradingVO>> findCrmTradingLine(@ApiParam(value = "结束时间:yyyy-MM-dd", required = true) @RequestParam(name = "startTime") String startTime,
													 @ApiParam(value = "显示天数", required = true) @RequestParam(name = "size") int size) throws Exception{
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = simpleDateFormat.parse(startTime);
		return R.data(tradingService.findCrmTrading(date,size));
	}

	@GetMapping("/findCrmMoneyLine")
	@ApiOperationSupport(order = 24)
	@ApiOperation(value = "首页CRM运营数据图表")
	public R<List<StatCrmMoneyLineVO>> findCrmMoneyLine(@ApiParam(value = "结束时间:yyyy-MM-dd", required = true) @RequestParam(name = "startTime") String startTime,
														 @ApiParam(value = "显示天数", required = true) @RequestParam(name = "size") int size) throws Exception{
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = simpleDateFormat.parse(startTime);
		return R.data(tradingService.findCrmMoneyLineVO(date,size));
	}

	@GetMapping("/findChannelUser")
	@ApiOperationSupport(order = 25)
	@ApiOperation(value = "查询渠道明细")
	public R<IPage<ChannelUserVO>> findChannelUser(@ApiParam(value = "注册开始时间:yyyy-MM-dd", required = false) String startTime,
													@ApiParam(value = "注册结束时间:yyyy-MM-dd", required = false) String endTime,
												    @ApiParam(value = "最后登录开始时间:yyyy-MM-dd", required = false) String lastLoginStartTime,
												    @ApiParam(value = "最后登录结束时间:yyyy-MM-dd", required = false) String lastLoginEndTime,
												    @ApiParam(value = "首入开始时间:yyyy-MM-dd", required = false) String fastAStartTime,
												    @ApiParam(value = "首入结束时间:yyyy-MM-dd", required = false) String fastAEndTime,
													@ApiParam(value = "渠道ID", required = false)String channelId,
													@ApiParam(value = "账号ID", required = false)String clientId,
													@ApiParam(value = "是否完成KYC", required = false)Boolean isKycAuth,
													Query query){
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
		if (isKycAuth != null) map.put("isKycAuth",isKycAuth);
		if (clientId != null) map.put("account",clientId);
		return R.data(tradingService.findChannelUser(Condition.getPage(query),map));
	}

	@GetMapping("/findStatAllMoney")
	@ApiOperationSupport(order = 26)
	@ApiOperation(value = "查询汇总用户余额")
	public R<BigDecimal> findStatAllMoney(){
		return R.data(tradingService.findStatAllMoney());
	}

	@GetMapping("/findStatAllOrderMargin")
	@ApiOperationSupport(order = 27)
	@ApiOperation(value = "查询汇总用户持仓保证金")
	public R<BigDecimal> findStatAllOrderMargin(){
		return R.data(tradingService.findStatAllOrderMargin());
	}

	@GetMapping("/findAllClientGroup")
	@ApiOperationSupport(order = 29)
	@ApiOperation(value = "查询所有渠道")
	public R<List<StatCrmClientGroup>> findAllClientGroup(){
		return R.data(tradingService.findAllClientGroup());
	}

}
