-- Local Cregis integration: enable the configured TRC20 withdrawal channel.
-- Reuse the local USDT/USD test rate; do not enable an unconfigured channel.
-- This only enables customer applications. Admin approval still controls submission.
UPDATE payment_channel_config payout
JOIN payment_channel_config deposit ON deposit.id = 1002 AND deposit.is_deleted = 0
JOIN payment_exchange_rate rate ON rate.id = deposit.exchange_rate_id AND rate.exchange_ratio > 0
SET payout.exchange_rate_id = rate.id,
    payout.channel_exchange_rate = COALESCE(payout.channel_exchange_rate, deposit.channel_exchange_rate, rate.exchange_ratio),
    payout.user_exchange_difference_percentage = COALESCE(payout.user_exchange_difference_percentage, 0),
    payout.status = 1,
    payout.update_time = CURRENT_TIMESTAMP
WHERE payout.id = 2001 AND payout.is_deleted = 0
  AND payout.symbol = 'USDT' AND payout.base_currency = 'USD'
  AND payout.channel_no_value = '195'
  AND COALESCE(payout.channel_menchant_no, '') <> ''
  AND COALESCE(payout.channel_api_key, '') <> ''
  AND COALESCE(payout.channel_api_url, '') <> ''
  AND COALESCE(payout.channel_token_id, '') <> '';
