package org.trade.market.huobi.huobi.huobi.parser.account;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.trade.market.huobi.huobi.model.crossmargin.GeneralRepayLoanResult;
import org.trade.market.huobi.huobi.huobi.parser.HuobiModelParser;

import java.util.List;

public class GeneralRepayLoanResultParser implements HuobiModelParser<GeneralRepayLoanResult> {
    @Override
    public GeneralRepayLoanResult parse(JSONObject json) {
        return json.toJavaObject(GeneralRepayLoanResult.class);
    }

    @Override
    public GeneralRepayLoanResult parse(JSONArray json) {
        return null;
    }

    @Override
    public List<GeneralRepayLoanResult> parseArray(JSONArray jsonArray) {
        return jsonArray.toJavaList(GeneralRepayLoanResult.class);
    }
}
