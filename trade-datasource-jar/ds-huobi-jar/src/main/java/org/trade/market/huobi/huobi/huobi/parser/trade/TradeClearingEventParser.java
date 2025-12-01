package org.trade.market.huobi.huobi.huobi.parser.trade;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.trade.market.huobi.huobi.model.trade.TradeClearingEvent;
import org.trade.market.huobi.huobi.huobi.parser.HuobiModelParser;

import java.util.List;

public class TradeClearingEventParser implements HuobiModelParser<TradeClearingEvent> {

  @Override
  public TradeClearingEvent parse(JSONObject json) {
    return TradeClearingEvent.builder()
        .action(json.getString("action"))
        .topic(json.getString("ch"))
        .tradeClearing(new TradeClearingParser().parse(json.getJSONObject("data")))
        .build();
  }

  @Override
  public TradeClearingEvent parse(JSONArray json) {
    return null;
  }

  @Override
  public List<TradeClearingEvent> parseArray(JSONArray jsonArray) {
    return null;
  }
}
