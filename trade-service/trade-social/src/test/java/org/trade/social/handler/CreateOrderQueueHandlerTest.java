package org.trade.social.handler;

import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.trade.core.entity.OrdersEntity;
import org.trade.social.service.IApplicationService;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreateOrderQueueHandlerTest {
    @Test void producerDateAndIsoDateBothDispatchAndAcknowledgeExactlyOnce() throws Exception {
        for (String date : new String[]{"2026-11-30 15:14:15", "2026-11-30T07:14:15Z"}) {
            IApplicationService app=mock(IApplicationService.class); Channel channel=mock(Channel.class);
            CreateOrderQueueHandler handler=new CreateOrderQueueHandler();
            var field=CreateOrderQueueHandler.class.getDeclaredField("applicationService");field.setAccessible(true);field.set(handler,app);
            MessageProperties props=new MessageProperties();props.setDeliveryTag(3L);
            String json="{\"id\":\"9007199254740993\",\"inOut\":\"IN\",\"finishTime\":\""+date+"\"}";
            handler.createOrderHandlerManualAck(json,new Message(json.getBytes(StandardCharsets.UTF_8),props),channel);
            ArgumentCaptor<OrdersEntity> order=ArgumentCaptor.forClass(OrdersEntity.class);
            verify(app).bagOrderHandler(order.capture());assertNotNull(order.getValue().getFinishTime());
            assertEquals(9007199254740993L,order.getValue().getId());
            verify(channel,times(1)).basicAck(3L,false);verifyNoMoreInteractions(channel);
        }
    }

    @Test void nullMessageAcknowledgesAndReturnsWithoutDereferencingIt() throws Exception {
        Channel channel=mock(Channel.class);MessageProperties props=new MessageProperties();props.setDeliveryTag(4L);
        new CreateOrderQueueHandler().createOrderHandlerManualAck("null",new Message(new byte[0],props),channel);
        verify(channel,times(1)).basicAck(4L,false);verifyNoMoreInteractions(channel);
    }
    @Test void unfilledCancellationIsAcknowledgedButAnExecutedOrderWithoutDirectionIsNot() throws Exception {
        var handler = new CreateOrderQueueHandler();
        var channel = mock(Channel.class);
        var props = new MessageProperties();
        props.setDeliveryTag(7L);
        var message = new Message(new byte[0], props);
        handler.createOrderHandlerManualAck("{\"status\":\"CANCEL\",\"tradingVolume\":0}", message, channel);
        verify(channel).basicAck(7L, false);
        assertThrows(IllegalArgumentException.class, () -> handler.createOrderHandlerManualAck(
            "{\"status\":\"CANCEL\",\"tradingVolume\":0.5}", message, channel));
        verifyNoMoreInteractions(channel);
    }
}
