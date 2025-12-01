package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.operation.mapper.ClientMapper;
import org.trade.operation.mapper.TradingMapper;
import org.trade.operation.service.IClientService;
import org.trade.operation.vo.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
public class ClientServiceImpl implements IClientService {

	@Autowired
	private ClientMapper clientMapper;

	@Autowired
	private TradingMapper tradingMapper;

	@Override
	public UserClientInfoVO findClient(String clientId) {
		return clientMapper.findClient(clientId);
	}

	@Override
	public List<StatAccountVO> findAccount(Map map) {
		return tradingMapper.findStatAccount(null, map);
	}

	@Override
	public IPage<StatUserAccountVO> findUserAccount(IPage<StatUserAccountVO> page, Map map) {
		return page.setRecords(clientMapper.findUserAccount(page,map));
	}

	@Override
	public UserDealHourVO userDealHour(String clientId) {
		List<Map> mapList = clientMapper.userDealHour(clientId);
		UserDealHourVO hourVO = new UserDealHourVO();

		List<String> hourArr = new ArrayList<>();
		hourArr.add("00~01");//		hourArr.add("01");
		hourArr.add("02~03");//		hourArr.add("03");
		hourArr.add("04~05");//		hourArr.add("05");
		hourArr.add("06~07");//		hourArr.add("07");
		hourArr.add("08~09");//		hourArr.add("09");
		hourArr.add("10~11");//		hourArr.add("11");
		hourArr.add("12~13");//		hourArr.add("13");
		hourArr.add("14~15");//		hourArr.add("15");
		hourArr.add("16~17");//		hourArr.add("17");
		hourArr.add("18~19");//		hourArr.add("19");
		hourArr.add("20~21");//		hourArr.add("21");
		hourArr.add("22~23");//		hourArr.add("23");

		List<Integer> hourCountArr = new ArrayList<>();
		for(int i = 0;i<hourArr.size();i++){
			hourCountArr.add(0);
		}

		for(Map map : mapList) {
			String hour = map.get("hour").toString();
			switch (hour) {
				case "00":
				case "01":
					hourCountArr.set(0,hourCountArr.get(0)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "02":
				case "03":
					hourCountArr.set(1,hourCountArr.get(1)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "04":
				case "05":
					hourCountArr.set(2,hourCountArr.get(2)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "06":
				case "07":
					hourCountArr.set(3,hourCountArr.get(3)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "08":
				case "09":
					hourCountArr.set(4,hourCountArr.get(4)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "10":
				case "11":
					hourCountArr.set(5,hourCountArr.get(5)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "12":
				case "13":
					hourCountArr.set(6,hourCountArr.get(6)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "14":
				case "15":
					hourCountArr.set(7,hourCountArr.get(7)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "16":
				case "17":
					hourCountArr.set(8,hourCountArr.get(8)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "18":
				case "19":
					hourCountArr.set(9,hourCountArr.get(9)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "20":
				case "21":
					hourCountArr.set(10,hourCountArr.get(10)+Integer.parseInt(map.get("hourCount").toString()));
					break;
				case "22":
				case "23":
					hourCountArr.set(11,hourCountArr.get(11)+Integer.parseInt(map.get("hourCount").toString()));
					break;
			}
		}


//		for(String hour : hourArr){
//			boolean isNull = true;
//			for(Map map : mapList){
//				String mapHour = map.get("hour").toString();
//				if(mapHour.equals(hour)){
//					if(map.get("hourCount") == null){
//						hourCountArr.add(0);
//					}else{
//						hourCountArr.add(Integer.parseInt(map.get("hourCount").toString()));
//					}
//					isNull = false;
//					break;
//				}
//			}
//			if(isNull){
//				// 如果没有匹配到就默认增加0
//				hourCountArr.add(0);
//			}
//		}

		hourVO.setHourArr(hourArr);
		hourVO.setHourCountArr(hourCountArr);
		return hourVO;
	}

	@Override
	public List<Map> findOrderBySymbol(Map map) {
		return this.clientMapper.findOrderBySymbol(map);
	}

	@Override
	public AccountCloseMinisVO findOrderCloseMinis(Map map) {
		List<Integer> listClose = clientMapper.findOrderCloseMinis(map);
		int min5 = 0;
		int min15 = 0;
		int min30 = 0;
		int hour1 = 0;
		int hour6 = 0;
		int day1 = 0;
		int day3 = 0;
		int dayMore = 0;

		for(Integer min : listClose){
			if(min <= 300){
				min5++;
			}else  if(min <= 900){
				min15++;
			}else if(min <= 1800){
				min30++;
			}else if(min <= 3600){
				hour1++;
			}else if(min <= 21600){
				hour6++;
			}else if(min <= 86400){
				day1++;
			}else if(min <= 259200){
				day3++;
			}else{
				dayMore++;
			}
		}
		AccountCloseMinisVO accountSymbolVO = new AccountCloseMinisVO();

		List<String> minis = new ArrayList<>();
		List<Integer> minisCount = new ArrayList<>();

		minis.add("min5");
		minisCount.add(min5);

		minis.add("min15");
		minisCount.add(min15);

		minis.add("min30");
		minisCount.add(min30);

		minis.add("hour1");
		minisCount.add(hour1);

		minis.add("hour6");
		minisCount.add(hour6);

		minis.add("day1");
		minisCount.add(day1);

		minis.add("day3");
		minisCount.add(day3);

		minis.add("dayMore");
		minisCount.add(dayMore);

		accountSymbolVO.setMinis(minis);
		accountSymbolVO.setMinisCount(minisCount);
		return accountSymbolVO;
	}

	@Override
	public IPage<UserIncominInfo> findUserIncoinInfo(IPage<UserIncominInfo> page, Map map) {
		return page.setRecords(clientMapper.findUserIncoinInfo(page,map));
	}
}
