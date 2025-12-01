package org.trade.market.huobi.huobi.huobi.parser.algo;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.trade.market.huobi.huobi.model.algo.AlgoOrder;
import org.trade.market.huobi.huobi.huobi.parser.HuobiModelParser;

import java.util.List;

public class AlgoOrderParser implements HuobiModelParser<AlgoOrder> {

  @Override
  public AlgoOrder parse(JSONObject json) {
    return json.toJavaObject(AlgoOrder.class);
  }

  @Override
  public AlgoOrder parse(JSONArray json) {
    return null;
  }

  @Override
  public List<AlgoOrder> parseArray(JSONArray jsonArray) {
    return jsonArray.toJavaList(AlgoOrder.class);
  }
}
