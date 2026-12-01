-- USD/USD is an identity rate. Preserve the configured bank fees and real account resources.
INSERT INTO payment_exchange_rate
  (id, currency_name, currency_code, base_currency, exchange_ratio, currency_symbol, remark, create_time, is_deleted)
SELECT 2436242951109581200, 'US Dollar', 'USD', 'USD', 1, 'USD', 'Local USD/USD identity rate', CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM payment_exchange_rate
  WHERE currency_code='USD' AND base_currency='USD' AND exchange_ratio=1 AND is_deleted=0);

UPDATE payment_channel_config channel
JOIN payment_exchange_rate rate ON rate.currency_code='USD' AND rate.base_currency='USD'
  AND rate.exchange_ratio=1 AND rate.is_deleted=0
SET channel.exchange_rate_id=rate.id,
    channel.channel_exchange_rate=COALESCE(channel.channel_exchange_rate, 1),
    channel.user_exchange_difference_percentage=COALESCE(channel.user_exchange_difference_percentage, 0),
    channel.update_time=CURRENT_TIMESTAMP
WHERE channel.id=1003 AND channel.symbol='USD' AND channel.base_currency='USD' AND channel.is_deleted=0;
