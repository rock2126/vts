package org.springblade.plugin.message.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springblade.plugin.message.entity.MessageTemplateEntity;
import org.springblade.plugin.message.entity.MessageTemplateLanguageEntity;
import org.springblade.plugin.message.params.MessageParams;
import org.springblade.plugin.message.service.impl.SendMessageServiceImpl;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SendMessageServiceTest {
    private SendMessageServiceImpl service;
    private IMessageService messages;
    private MessageTemplateEntity template;

    @BeforeEach
    void setup() {
        service = new SendMessageServiceImpl();
        messages = mock(IMessageService.class);
        IMessageTemplateService templates = mock(IMessageTemplateService.class);
        IMessageTemplateLanguageService languages = mock(IMessageTemplateLanguageService.class);
        RedisTemplate redis = mock(RedisTemplate.class);
        when(redis.opsForValue()).thenReturn(mock(ValueOperations.class));
        template = new MessageTemplateEntity();
        template.setSendSwitch(true);
        MessageTemplateLanguageEntity language = new MessageTemplateLanguageEntity();
        language.setTemplateId(12L);
        language.setTitle("成交通知");
        language.setContent("{symbol} {tradeVolume}");
        when(languages.getTemplate("delegated", "zh-TW")).thenReturn(language);
        when(templates.getById(12L)).thenReturn(template);
        ReflectionTestUtils.setField(service, "messageService", messages);
        ReflectionTestUtils.setField(service, "messageTemplateService", templates);
        ReflectionTestUtils.setField(service, "messageTemplateLanguageService", languages);
        ReflectionTestUtils.setField(service, "redisTemplate", redis);
    }

    private TemplateMessageVO request() {
        return new TemplateMessageVO(123L, "delegated", "{\"symbol\":\"USDCAD\",\"tradeVolume\":0.01}");
    }

    @Test
    void tradeNotificationIsRenderedAndSentOnlyOnce() {
        assertTrue(service.sendTemplateMsg(request()));
        verify(messages).sendMessage(argThat((MessageParams p) ->
            "USDCAD 0.01".equals(p.getContent()) && Long.valueOf(123).equals(p.getReceiveUser())));
        verifyNoMoreInteractions(messages);
    }

    @Test
    void failedSendPropagatesToQueueConsumerBeforeAcknowledgement() {
        when(messages.sendMessage(any())).thenThrow(new IllegalStateException("transport unavailable"));
        assertThrows(IllegalStateException.class, () -> service.sendTemplateMsg(request()));
    }

    @Test
    void disabledTemplateDoesNotSend() {
        template.setSendSwitch(false);
        assertFalse(service.sendTemplateMsg(request()));
        verifyNoInteractions(messages);
    }
}
