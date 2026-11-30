package org.trade.websocket.mq;

import com.alibaba.fastjson.JSON;
import org.springblade.common.constant.MarketQuoteMq;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.trade.websocket.service.IMarketService;

@Component
public class MarketQuoteConsumer {
    private final IMarketService market;

    public MarketQuoteConsumer(IMarketService market) { this.market = market; }

    @RabbitListener(queues = "#{marketQuoteQueue.name}", containerFactory = "marketQuoteListenerFactory", ackMode = "AUTO")
    public void receive(Message message) {
        var timestamp = message.getMessageProperties().getTimestamp();
        if (timestamp == null || System.currentTimeMillis() - timestamp.getTime() > MarketQuoteMq.TTL_MS)
            return;
        String type = message.getMessageProperties().getType();
        try {
            if (MarketQuoteMq.PRICE.equals(type)) {
                SymbolPriceDTO price = JSON.parseObject(message.getBody(), SymbolPriceDTO.class);
                if (price == null || price.getPriceData() == null || price.getDatasource() == null)
                    throw new IllegalArgumentException("Missing quote fields");
                market.sendPriceWs(price);
            } else if (MarketQuoteMq.DEPTH.equals(type)) {
                SymbolDepthDTO depth = JSON.parseObject(message.getBody(), SymbolDepthDTO.class);
                if (depth == null || depth.getDatasource() == null || depth.getAsks() == null || depth.getBids() == null)
                    throw new IllegalArgumentException("Missing depth fields");
                market.sendDepthWs(depth);
            } else {
                throw new IllegalArgumentException("Unknown quote message type");
            }
        } catch (RuntimeException failure) {
            throw new AmqpRejectAndDontRequeueException("Invalid market quote message", failure);
        }
    }
}
