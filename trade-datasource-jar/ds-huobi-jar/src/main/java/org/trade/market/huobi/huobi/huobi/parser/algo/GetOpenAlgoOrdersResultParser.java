package org.trade.market.huobi.huobi.huobi.parser.algo;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.trade.market.huobi.huobi.model.algo.GetOpenAlgoOrdersResult;
import org.trade.market.huobi.huobi.huobi.parser.HuobiModelParser;

import java.util.List;

public class GetOpenAlgoOrdersResultParser implements HuobiModelParser<GetOpenAlgoOrdersResult> {

  @Override
  public GetOpenAlgoOrdersResult parse(JSONObject json) {
    return GetOpenAlgoOrdersResult.builder()
        .list(new AlgoOrderParser().parseArray(json.getJSONArray("data")))
        .nextId(json.getLong("nextId"))
        .build();
  }

  @Override
  public GetOpenAlgoOrdersResult parse(JSONArray json) {
    return null;
  }

  @Override
  public List<GetOpenAlgoOrdersResult> parseArray(JSONArray jsonArray) {
    return null;
  }
}
