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
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.service.IDatasourceService;
import org.trade.market.service.IDsMarketService;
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

    private final IDatasourceService datasourceService;

    @PostMapping("/submit")
    @Operation(summary = "发送对冲订单到 LP")
    public R<String> submitHedge(@RequestBody HedgeOrderVO vo) {
        log.info("HedgeApiController.submitHedge: orderId={} datasource={} symbol={} side={} qty={} price={}",
                vo.getOrderId(), vo.getDatasource(), vo.getSymbol(), vo.getBuySell(), vo.getQty(), vo.getPrice());

        QueryWrapper<DatasourceEntity> qw = new QueryWrapper<>();
        qw.eq("code", vo.getDatasource()).last("limit 1");
        DatasourceEntity ds = datasourceService.getOne(qw);
        if (ds == null) {
            log.error("HedgeApiController: datasource not found for code={}", vo.getDatasource());
            return R.fail("datasource not found: " + vo.getDatasource());
        }

        IDsMarketService dsMarketService = datasourceService.getDsMarketService(ds.getDsType());
        String clOrdId = dsMarketService.placeOrder(vo);
        if (clOrdId == null) {
            return R.fail("placeOrder failed — LP not connected or error");
        }
        return R.data(clOrdId);
    }

    @PostMapping("/cancel")
    @Operation(summary = "撤销对冲挂单（OrderCancelRequest 35=F）")
    public R<Boolean> cancelHedge(@RequestBody HedgeCancelVO vo) {
        log.info("HedgeApiController.cancelHedge: orderId={} datasource={} clOrdId={}",
                vo.getOrderId(), vo.getDatasource(), vo.getClOrdId());

        QueryWrapper<DatasourceEntity> qw = new QueryWrapper<>();
        qw.eq("code", vo.getDatasource()).last("limit 1");
        DatasourceEntity ds = datasourceService.getOne(qw);
        if (ds == null) {
            log.error("HedgeApiController.cancelHedge: datasource not found for code={}", vo.getDatasource());
            return R.fail("datasource not found: " + vo.getDatasource());
        }

        IDsMarketService dsMarketService = datasourceService.getDsMarketService(ds.getDsType());
        boolean sent = dsMarketService.cancelOrder(vo);
        return R.data(sent);
    }

    @GetMapping("/symbols")
    @Operation(summary = "查询 LP 可交易品种列表（来自 SecurityList 35=y，登录时自动获取）")
    public R<List<String>> dsSymbols(@RequestParam String datasource) {
        QueryWrapper<DatasourceEntity> qw = new QueryWrapper<>();
        qw.eq("code", datasource).last("limit 1");
        DatasourceEntity ds = datasourceService.getOne(qw);
        if (ds == null) {
            return R.fail("datasource not found: " + datasource);
        }
        IDsMarketService dsMarketService = datasourceService.getDsMarketService(ds.getDsType());
        // 若配置了 symbolSource，则从关联的行情数据源读取品种列表（例如 onezero5 → onezero4）
        String symbolKey = ds.getSymbolSource() != null ? ds.getSymbolSource() : datasource;
        return R.data(dsMarketService.querySymbols(symbolKey));
    }
}
