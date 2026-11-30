package org.trade.core.service;

import io.protostuff.runtime.RuntimeSchema;
import org.junit.jupiter.api.Test;
import org.trade.core.entity.BagOrderEntity;
import static org.junit.jupiter.api.Assertions.*;

class PositionCacheCompatibilityTest {
    @Test void addingPaidCommissionPreservesLegacyProtostuffFieldNumbers() {
        var schema=RuntimeSchema.getSchema(BagOrderEntity.class);
        assertEquals(19,schema.getFieldNumber("handlingFees"));
        assertEquals(20,schema.getFieldNumber("interestFees"));
        assertEquals(22,schema.getFieldNumber("status"));
        assertEquals(24,schema.getFieldNumber("conf"));
        assertEquals(25,schema.getFieldNumber("createTime"));
        assertEquals(27,schema.getFieldNumber("finishTime"));
        assertEquals(28,schema.getFieldNumber("paidHandlingFees"));
    }
}
