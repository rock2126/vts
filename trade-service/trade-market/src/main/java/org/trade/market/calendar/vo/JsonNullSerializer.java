package org.trade.market.calendar.vo;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * Writes a real JSON null.
 * BladeX globally serializes null numbers as -1; economic calendar values must keep null
 * semantics ("not published / no forecast"), so nullable numeric fields opt out via
 * {@code @JsonSerialize(nullsUsing = JsonNullSerializer.class)}.
 */
public class JsonNullSerializer extends JsonSerializer<Object> {

	@Override
	public void serialize(Object value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
		gen.writeNull();
	}
}
