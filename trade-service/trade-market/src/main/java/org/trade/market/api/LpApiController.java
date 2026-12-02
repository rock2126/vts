package org.trade.market.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.service.IQuoteSourceService;
import org.trade.market.service.IQuoteSourceMarketService;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;

import java.util.List;

/**
 * A-Book 对冲订单接口（内部 Feign 调用，不需要权限拦截）
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("tradeMarket/hedge")
@Tag(name = "A-Book 对冲订单")
public class LpApiController extends BladeController {

    private final IQuoteSourceService quoteSourceService;

    @PostMapping("/submit")
    @Operation(summary = "发送对冲订单到 LP")
    public R<String> submitHedge(@RequestBody HedgeOrderVO vo) {
        if (vo.getOrderId() == null || vo.getQty() == null || vo.getQty().signum() <= 0 || vo.getSymbol() == null || vo.getSymbol().isBlank()
                || !("BUY".equals(vo.getBuySell()) || "SELL".equals(vo.getBuySell()))) {
            return R.fail("Invalid hedge order id, symbol, quantity or side");
        }
        log.info("HedgeApiController.submitHedge: orderId={} quoteSource={} symbol={} side={} qty={} price={}",
                vo.getOrderId(), vo.getQuoteSourceCode(), vo.getSymbol(), vo.getBuySell(), vo.getQty(), vo.getPrice());

        QueryWrapper<QuoteSourceEntity> qw = new QueryWrapper<>();
        qw.eq("code", vo.getQuoteSourceCode()).last("limit 1");
        QuoteSourceEntity quoteSource = quoteSourceService.getOne(qw);
        if (quoteSource == null) {
            log.error("HedgeApiController: quoteSource not found for code={}", vo.getQuoteSourceCode());
            return R.fail("quoteSource not found: " + vo.getQuoteSourceCode());
        }

        if (quoteSource.getStatus() != org.trade.market.enums.UsableStatus.ENABLE) return R.fail("Hedge quoteSource disabled");
        IQuoteSourceMarketService quoteSourceMarketService = quoteSourceService.getQuoteSourceMarketService(quoteSource.getQuoteSourceType());
        String clOrdId = quoteSourceMarketService.placeOrder(vo);
        if (clOrdId == null) {
            return R.fail("placeOrder failed — LP not connected or error");
        }
        return R.data(clOrdId);
    }

    @PostMapping("/cancel")
    @Operation(summary = "撤销对冲挂单（OrderCancelRequest 35=F）")
    public R<Boolean> cancelHedge(@RequestBody HedgeCancelVO vo) {
        log.info("HedgeApiController.cancelHedge: orderId={} quoteSource={} clOrdId={}",
                vo.getOrderId(), vo.getQuoteSourceCode(), vo.getClOrdId());

        QueryWrapper<QuoteSourceEntity> qw = new QueryWrapper<>();
        qw.eq("code", vo.getQuoteSourceCode()).last("limit 1");
        QuoteSourceEntity quoteSource = quoteSourceService.getOne(qw);
        if (quoteSource == null) {
            log.error("HedgeApiController.cancelHedge: quoteSource not found for code={}", vo.getQuoteSourceCode());
            return R.fail("quoteSource not found: " + vo.getQuoteSourceCode());
        }

        IQuoteSourceMarketService quoteSourceMarketService = quoteSourceService.getQuoteSourceMarketService(quoteSource.getQuoteSourceType());
        boolean sent = quoteSourceMarketService.cancelOrder(vo);
        return R.data(sent);
    }

    @GetMapping("/symbols")
    @Operation(summary = "查询 LP 可交易品种列表（来自 SecurityList 35=y，登录时自动获取）")
    public R<List<String>> quoteSourceSymbols(@RequestParam String quoteSourceCode) {
        QueryWrapper<QuoteSourceEntity> qw = new QueryWrapper<>();
        qw.eq("code", quoteSourceCode).last("limit 1");
        QuoteSourceEntity quoteSource = quoteSourceService.getOne(qw);
        if (quoteSource == null) {
            return R.fail("quoteSource not found: " + quoteSourceCode);
        }
        IQuoteSourceMarketService quoteSourceMarketService = quoteSourceService.getQuoteSourceMarketService(quoteSource.getQuoteSourceType());
        // 若配置了 symbolSource，则从关联的行情源读取品种列表（例如 onezero5 → onezero4）
        String symbolKey = quoteSource.getSymbolSource() != null ? quoteSource.getSymbolSource() : quoteSourceCode;
        return R.data(quoteSourceMarketService.querySymbols(symbolKey));
    }
}
