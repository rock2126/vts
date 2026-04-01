package org.trade.social.constants;

public interface BaseEnum<T> {
	T getValue();

	default boolean eq(T value) {
		return this.getValue().equals(value);
	}
}
