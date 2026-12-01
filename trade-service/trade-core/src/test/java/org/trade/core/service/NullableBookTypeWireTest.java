package org.trade.core.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.Test;
import org.springblade.core.tool.jackson.BladeBeanSerializerModifier;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.enums.BookType;
import static org.junit.jupiter.api.Assertions.*;

class NullableBookTypeWireTest {
    @Test void inheritedBookTypeRemainsNullUnderPlatformNullToEmptyConversion() throws Exception {
        ObjectMapper mapper=new ObjectMapper();
        mapper.registerModule(new SimpleModule().setSerializerModifier(new BladeBeanSerializerModifier()));
        assertTrue(mapper.readTree(mapper.writeValueAsString(new SymbolsEntity())).get("bookType").isNull());
        assertTrue(mapper.readTree(mapper.writeValueAsString(new AccountGroupEntity())).get("bookType").isNull());
        SymbolsEntity symbol=new SymbolsEntity();symbol.setBookType(BookType.A_BOOK);
        assertEquals("A_BOOK",mapper.readTree(mapper.writeValueAsString(symbol)).get("bookType").asText());
    }
}
