-- ================================================================
-- VTS 外汇配置基础数据
-- Version: 1.0
-- Usage: docker exec -i vts-mysql mysql -uroot -proot bladex < vts_forex_config_data.sql
-- ================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ================================================================
-- 1. 交易账户组 (trade_account_group)
--    fund_transfer: '10'=允许划转, '20'=禁止划转
--    order_mode:    '10'=净额(NETTING), '20'=锁仓(LOCKED_POSITION)
--    usable_advance_charge: '10'=不计算浮动盈亏, '20'=计算浮动盈亏
--    status:        '1'=启用, '0'=禁用
--    is_simulate:   0=真实账户, 1=模拟账户
-- ================================================================
INSERT INTO trade_account_group
  (group_code, group_name, currency_unit, currency_decimal,
   fund_transfer, order_mode, default_deposit, usable_history,
   usable_advance_charge, add_advance_charge, compel_close_ratio,
   enable_connect, enable_trade, enable_isolated, enable_qphbcfjy,
   is_simulate, status, synopsis, remark, is_deleted)
VALUES
  -- 标准帐户：STP + MT5，建议，支持跟单，最低50 USD
  ('stp_mt5_real', '标准帐户', 'USD', 2,
   '10', '10', 0.00000000, 30,
   '20', 100, 50,
   1, 1, 0, 0,
   0, '1',
   '[{"language":"zh-CN","name":"标准帐户","remark":"最热门！适合所有交易者的理想帐户","tag":"建议","abbr":"STP","platform":"MT5","list":[{"title":"最低入金金额","content":"50 USD"},{"title":"点差","content":"0.20 起"},{"title":"杠杆比例","content":"1:200"},{"title":"手续费","content":"无手续费"}]},{"language":"en-US","name":"Standard Account","remark":"The most popular account, ideal for all traders","tag":"Recommended","abbr":"STP","platform":"MT5","list":[{"title":"Min. Deposit","content":"50 USD"},{"title":"Spread","content":"From 0.20"},{"title":"Leverage","content":"1:200"},{"title":"Commission","content":"No Commission"}]},{"language":"zh-TW","name":"標準帳戶","remark":"最熱門！適合所有交易者的理想帳戶","tag":"建議","abbr":"STP","platform":"MT5","list":[{"title":"最低入金金額","content":"50 USD"},{"title":"點差","content":"0.20 起"},{"title":"槓桿比例","content":"1:200"},{"title":"手續費","content":"無手續費"}]}]',
   '标准STP账户，MT5平台', 0),

  -- 经典帐户：NEO + MT4，稳定
  ('neo_mt4_real', '经典帐户', 'USD', 2,
   '10', '10', 0.00000000, 30,
   '20', 100, 50,
   0, 1, 0, 0,
   0, '1',
   '[{"language":"zh-CN","name":"经典帐户","remark":"新上线！使用经典MT4交易账户","tag":"稳定","abbr":"NEO","platform":"MT4","list":[{"title":"最低入金金额","content":"50 USD"},{"title":"点差","content":"0.20 起"},{"title":"杠杆比例","content":"1:200"},{"title":"手续费","content":"无手续费"}]},{"language":"en-US","name":"Classic Account","remark":"New! Classic MT4 trading account","tag":"Stable","abbr":"NEO","platform":"MT4","list":[{"title":"Min. Deposit","content":"50 USD"},{"title":"Spread","content":"From 0.20"},{"title":"Leverage","content":"1:200"},{"title":"Commission","content":"No Commission"}]},{"language":"zh-TW","name":"經典帳戶","remark":"新上線！使用經典MT4交易賬戶","tag":"穩定","abbr":"NEO","platform":"MT4","list":[{"title":"最低入金金額","content":"50 USD"},{"title":"點差","content":"0.20 起"},{"title":"槓桿比例","content":"1:200"},{"title":"手續費","content":"無手續費"}]}]',
   '经典NEO账户，MT4平台', 0),

  -- 裸点账户：RAW + MT5，专业，最低 2000 USD（限时开放 0 USD）
  ('raw_mt5_real', '裸点账户', 'USD', 2,
   '10', '10', 0.00000000, 30,
   '20', 100, 50,
   0, 1, 0, 0,
   0, '1',
   '[{"language":"zh-CN","name":"裸点账户","remark":"适合专业投资者的低成本账户","tag":"专业","abbr":"RAW","platform":"MT5","list":[{"title":"最低入金金额","content":"限时开放"},{"title":"点差","content":"0.00 起"},{"title":"杠杆比例","content":"1:200"},{"title":"手续费","content":"最高3.50USD"}]},{"language":"en-US","name":"Raw Account","remark":"Low-cost account for professional traders","tag":"Professional","abbr":"RAW","platform":"MT5","list":[{"title":"Min. Deposit","content":"Limited Offer"},{"title":"Spread","content":"From 0.00"},{"title":"Leverage","content":"1:200"},{"title":"Commission","content":"Up to $3.50"}]},{"language":"zh-TW","name":"裸點賬戶","remark":"適合專業投資者的低成本賬戶","tag":"專業","abbr":"RAW","platform":"MT5","list":[{"title":"最低入金金額","content":"限時開放"},{"title":"點差","content":"0.00 起"},{"title":"槓桿比例","content":"1:200"},{"title":"手續費","content":"最高3.50USD"}]}]',
   '裸点RAW账户，MT5平台', 0),

  -- 美分帐户 MT5：USC + MT5
  ('usc_mt5_real', '美分帐户', 'USC', 2,
   '10', '10', 0.00000000, 30,
   '20', 100, 50,
   0, 1, 0, 0,
   0, '1',
   '[{"language":"zh-CN","name":"美分帐户","remark":"采用微手数的标准帐户","abbr":"USC","platform":"MT5","list":[{"title":"最低入金金额","content":"50 USD"},{"title":"点差","content":"0.20 起"},{"title":"杠杆比例","content":"1:200"},{"title":"手续费","content":"无手续费"}]},{"language":"en-US","name":"Cent Account","remark":"Standard account with micro lots","abbr":"USC","platform":"MT5","list":[{"title":"Min. Deposit","content":"50 USD"},{"title":"Spread","content":"From 0.20"},{"title":"Leverage","content":"1:200"},{"title":"Commission","content":"No Commission"}]},{"language":"zh-TW","name":"美分帳戶","remark":"採用微手數的標準帳戶","abbr":"USC","platform":"MT5","list":[{"title":"最低入金金額","content":"50 USD"},{"title":"點差","content":"0.20 起"},{"title":"槓桿比例","content":"1:200"},{"title":"手續費","content":"無手續費"}]}]',
   '美分USC账户，MT5平台', 0),

  -- 美分帐户 MT4：USC + MT4
  ('usc_mt4_real', '美分帐户(MT4)', 'USC', 2,
   '10', '10', 0.00000000, 30,
   '20', 100, 50,
   0, 1, 0, 0,
   0, '1',
   '[{"language":"zh-CN","name":"美分帐户","remark":"采用微手数的标准帐户","abbr":"USC","platform":"MT4","list":[{"title":"最低入金金额","content":"50 USD"},{"title":"点差","content":"0.20 起"},{"title":"杠杆比例","content":"1:500"},{"title":"手续费","content":"无手续费"}]},{"language":"en-US","name":"Cent Account","remark":"Standard account with micro lots","abbr":"USC","platform":"MT4","list":[{"title":"Min. Deposit","content":"50 USD"},{"title":"Spread","content":"From 0.20"},{"title":"Leverage","content":"1:500"},{"title":"Commission","content":"No Commission"}]},{"language":"zh-TW","name":"美分帳戶","remark":"採用微手數的標準帳戶","abbr":"USC","platform":"MT4","list":[{"title":"最低入金金額","content":"50 USD"},{"title":"點差","content":"0.20 起"},{"title":"槓桿比例","content":"1:500"},{"title":"手續費","content":"無手續費"}]}]',
   '美分USC账户，MT4平台', 0),

  -- 标准模拟账户（Demo）
  ('stp_mt5_demo', '标准帐户(模拟)', 'USD', 2,
   '10', '10', 10000.00000000, 30,
   '20', 100, 50,
   1, 1, 0, 0,
   1, '1',
   '[{"language":"zh-CN","name":"标准帐户","remark":"最热门！适合所有交易者的理想帐户","abbr":"STP","platform":"MT5","list":[{"title":"模拟资金","content":"10,000 USD"},{"title":"点差","content":"0.20 起"},{"title":"杠杆比例","content":"1:200"},{"title":"手续费","content":"无手续费"}]},{"language":"en-US","name":"Standard Account","remark":"The most popular account, ideal for all traders","abbr":"STP","platform":"MT5","list":[{"title":"Virtual Funds","content":"10,000 USD"},{"title":"Spread","content":"From 0.20"},{"title":"Leverage","content":"1:200"},{"title":"Commission","content":"No Commission"}]},{"language":"zh-TW","name":"標準帳戶","remark":"最熱門！適合所有交易者的理想帳戶","abbr":"STP","platform":"MT5","list":[{"title":"模擬資金","content":"10,000 USD"},{"title":"點差","content":"0.20 起"},{"title":"槓桿比例","content":"1:200"},{"title":"手續費","content":"無手續費"}]}]',
   '标准模拟账户，MT5平台', 0);

-- ================================================================
-- 2. 账户组品种配置 (trade_account_group_symbols)
--    将所有45个品种关联到每个账户组
--    status: '1'=启用
-- ================================================================
INSERT INTO trade_account_group_symbols
  (account_group_id, symbols, symbol_conf_id, is_default, sort, status, is_deleted)
SELECT
  ag.id,
  ts.symbol,
  ts.symbol_conf_id,
  1,
  ts.sort_order,
  '1',
  0
FROM trade_account_group ag
CROSS JOIN (
  SELECT symbol, symbol_conf_id,
         ROW_NUMBER() OVER (ORDER BY FIELD(classify,'Forex','Commodities','Crypto','Indices'), symbol) AS sort_order
  FROM trade_symbols
  WHERE is_deleted = 0
) ts
WHERE ag.group_code IN ('stp_mt5_real', 'neo_mt4_real', 'raw_mt5_real', 'usc_mt5_real', 'usc_mt4_real', 'stp_mt5_demo');

-- ================================================================
-- 3. 行情数据源配置 (market_datasource)
--    ds_type:        'mt5'|'primexm'|'binance'|'onezero'
--    connect_status: '10'=连接中, '20'=断开
--    status:         '1'=启用, '0'=禁用
-- ================================================================
INSERT INTO market_datasource
  (name, code, ds_type, connect_status, symbols, conf_info, sort, status, remark, is_deleted)
VALUES
  -- MT5 行情源（主要行情源，覆盖外汇/商品/指数/加密货币）
  (
    'MT5行情源',
    'mt51',
    'mt5',
    '20',
    'EURUSD,GBPUSD,USDJPY,AUDUSD,USDCHF,USDCAD,NZDUSD,EURJPY,GBPJPY,EURGBP,EURCHF,EURAUD,GBPAUD,GBPCHF,AUDJPY,AUDNZD,CADJPY,NZDJPY,USDCNH,USDHKD,XAUUSD,XAGUSD,USOIL,UKOIL,BTCUSD,ETHUSD,LTCUSD,DOGEUSD,XRPUSD,HK50,NAS100,DOWJ30,SPX500,JP225,DAX40,CNA50,TSLA.NAS,NVDA.NAS,MSFT.NAS,GOOG.NAS,AAPL.NAS,AMZN.NAS',
    '{"host":"mt5.example.com","port":443,"login":"12345","password":"placeholder_please_update"}',
    1,
    '1',
    'MT5主行情源，启用后请在管理后台更新conf_info中的真实连接参数',
    0
  ),
  -- PrimeXM 行情源（外汇/商品行情源）
  (
    'PrimeXM行情源',
    'primexm2',
    'primexm',
    '20',
    'EURUSD,GBPUSD,USDJPY,AUDUSD,USDCHF,USDCAD,NZDUSD,EURJPY,GBPJPY,EURGBP,EURCHF,EURAUD,GBPAUD,GBPCHF,AUDJPY,AUDNZD,CADJPY,NZDJPY,USDCNH,USDHKD,XAUUSD,XAGUSD,USOIL,UKOIL',
    '{"host":"fix.primexm.com","port":5000,"senderCompId":"CLIENT_PLEASE_UPDATE","targetCompId":"PRIMEXM","password":"placeholder_please_update"}',
    2,
    '1',
    'PrimeXM行情源（外汇+商品），启用后请在管理后台更新conf_info中的真实连接参数',
    0
  ),
  -- Binance 行情源（加密货币，无需配置）
  (
    'Binance行情源',
    'binance3',
    'binance',
    '20',
    'BTC,ETH,LTC,DOGE,SOL',
    NULL,
    3,
    '1',
    'Binance加密货币行情源，无需配置，启用后自动订阅',
    0
  ),
  -- OneZero 行情源（FIX 4.4 Taker API，外汇/商品行情）
  (
    'OneZero行情源',
    'onezero4',
    'onezero',
    '20',
    'EURUSD,GBPUSD,USDJPY,AUDUSD,USDCHF,USDCAD,NZDUSD,EURJPY,GBPJPY,EURGBP,EURCHF,EURAUD,GBPAUD,GBPCHF,AUDJPY,AUDNZD,CADJPY,NZDJPY,USDCNH,USDHKD,XAUUSD,XAGUSD,USOIL,UKOIL',
    '{"host":"taker-conformance-uat.onezero.com","port":10319,"username":"Decode_UAT_Q","password":"8MthBADRzr","senderCompId":"Decode_UAT_Q","targetCompId":"Onezero_UAT_Q","resetOnLogon":"Y","ssl":"Y"}',
    4,
    '1',
    'OneZero FIX 4.4 Taker行情源（外汇+商品），UAT环境，sslVersion=TLSv1.2',
    0
  );

-- ================================================================
-- 4. 行情品种配置 (market_symbol)
--    data_source_code: 对应 market_datasource.code
--    price_precision:  报价小数位数
--    status:           '1'=启用
-- ================================================================
INSERT INTO market_symbol
  (data_source_code, symbol, name, base_currency, quote_currency, price_precision, status)
VALUES
  -- === 外汇主要品种 ===
  ('mt51', 'EURUSD',  'EUR/USD',  'EUR', 'USD', 5, '1'),
  ('mt51', 'GBPUSD',  'GBP/USD',  'GBP', 'USD', 5, '1'),
  ('mt51', 'USDJPY',  'USD/JPY',  'USD', 'JPY', 3, '1'),
  ('mt51', 'AUDUSD',  'AUD/USD',  'AUD', 'USD', 5, '1'),
  ('mt51', 'USDCHF',  'USD/CHF',  'USD', 'CHF', 5, '1'),
  ('mt51', 'USDCAD',  'USD/CAD',  'USD', 'CAD', 5, '1'),
  ('mt51', 'NZDUSD',  'NZD/USD',  'NZD', 'USD', 5, '1'),
  ('mt51', 'EURJPY',  'EUR/JPY',  'EUR', 'JPY', 3, '1'),
  ('mt51', 'GBPJPY',  'GBP/JPY',  'GBP', 'JPY', 3, '1'),
  ('mt51', 'EURGBP',  'EUR/GBP',  'EUR', 'GBP', 5, '1'),
  ('mt51', 'EURCHF',  'EUR/CHF',  'EUR', 'CHF', 5, '1'),
  ('mt51', 'EURAUD',  'EUR/AUD',  'EUR', 'AUD', 5, '1'),
  ('mt51', 'GBPAUD',  'GBP/AUD',  'GBP', 'AUD', 5, '1'),
  ('mt51', 'GBPCHF',  'GBP/CHF',  'GBP', 'CHF', 5, '1'),
  ('mt51', 'AUDJPY',  'AUD/JPY',  'AUD', 'JPY', 3, '1'),
  ('mt51', 'AUDNZD',  'AUD/NZD',  'AUD', 'NZD', 5, '1'),
  ('mt51', 'CADJPY',  'CAD/JPY',  'CAD', 'JPY', 3, '1'),
  ('mt51', 'NZDJPY',  'NZD/JPY',  'NZD', 'JPY', 3, '1'),
  ('mt51', 'USDCNH',  'USD/CNH',  'USD', 'CNH', 4, '1'),
  ('mt51', 'USDHKD',  'USD/HKD',  'USD', 'HKD', 5, '1'),
  -- === 贵金属/商品 ===
  ('mt51', 'XAUUSD',  'Gold/USD',  'XAU', 'USD', 2, '1'),
  ('mt51', 'XAGUSD',  'Silver/USD','XAG', 'USD', 3, '1'),
  ('mt51', 'USOIL',   'WTI Crude Oil',  'USD', 'USD', 2, '1'),
  ('mt51', 'UKOIL',   'Brent Crude Oil','USD', 'USD', 2, '1'),
  -- === 加密货币 ===
  ('mt51', 'BTCUSD',   'Bitcoin/USD',    'BTC',  'USD', 2, '1'),
  ('mt51', 'ETHUSD',   'Ethereum/USD',   'ETH',  'USD', 2, '1'),
  ('mt51', 'LTCUSD',   'Litecoin/USD',   'LTC',  'USD', 2, '1'),
  ('mt51', 'DOGEUSD',  'Dogecoin/USD',   'DOGE', 'USD', 5, '1'),
  ('mt51', 'XRPUSD',   'Ripple/USD',     'XRP',  'USD', 5, '1'),
  -- === 股指 ===
  ('mt51', 'HK50',   'Hang Seng 50',  'HKD', 'USD', 0, '1'),
  ('mt51', 'NAS100', 'Nasdaq 100',    'USD', 'USD', 1, '1'),
  ('mt51', 'DOWJ30', 'Dow Jones 30',  'USD', 'USD', 0, '1'),
  ('mt51', 'SPX500', 'S&P 500',       'USD', 'USD', 2, '1'),
  ('mt51', 'JP225',  'Nikkei 225',    'JPY', 'USD', 0, '1'),
  ('mt51', 'DAX40',  'DAX 40',        'EUR', 'USD', 2, '1'),
  ('mt51', 'CNA50',  'China A50',     'CNH', 'USD', 0, '1'),
  -- === 美股 ===
  ('mt51', 'TSLA.NAS', 'Tesla',        'USD', 'USD', 2, '1'),
  ('mt51', 'NVDA.NAS', 'NVIDIA',       'USD', 'USD', 2, '1'),
  ('mt51', 'MSFT.NAS', 'Microsoft',    'USD', 'USD', 2, '1'),
  ('mt51', 'GOOG.NAS', 'Alphabet',     'USD', 'USD', 2, '1'),
  ('mt51', 'AAPL.NAS', 'Apple',        'USD', 'USD', 2, '1'),
  ('mt51', 'AMZN.NAS', 'Amazon',       'USD', 'USD', 2, '1');

-- 初始化后将美股排序调整到列表最后
UPDATE trade_symbols
SET sort_num = CASE symbol
  WHEN 'TSLA.NAS' THEN 308
  WHEN 'NVDA.NAS' THEN 309
  WHEN 'MSFT.NAS' THEN 310
  WHEN 'GOOG.NAS' THEN 311
  WHEN 'AAPL.NAS' THEN 312
  WHEN 'AMZN.NAS' THEN 313
END
WHERE symbol IN ('TSLA.NAS','NVDA.NAS','MSFT.NAS','GOOG.NAS','AAPL.NAS','AMZN.NAS');

-- ================================================================
-- 5. CRM客户组 (crm_client_group)
--    kyc_auth:      '0'=无认证, '10'=上传信息审核
--    register_way:  '10'=手机, '20'=邮箱
--    account_group_id: 关联的交易账户组ID（与trade_account_group.id对应）
--    status:        1=启用, 0=禁用
-- ================================================================
INSERT INTO crm_client_group
  (tenant_id, group_name, code, account_group_id, kyc_auth,
   register_way, pay_way, withdrawal_way,
   withdrawal_limit_count, withdrawal_limit_money, withdrawal_limit_cycle,
   status, remark, create_time, is_deleted)
SELECT
  '000000',
  ag.map_group_name,
  ag.map_code,
  CAST(tg.id AS CHAR),
  ag.map_kyc_auth,
  ag.map_register_way,
  ag.map_pay_way,
  ag.map_withdrawal_way,
  5,
  50000.00000000,
  30,
  1,
  ag.map_remark,
  NOW(),
  0
FROM trade_account_group tg
JOIN (
  SELECT 'stp_mt5_real'  AS group_code, 'Standard客户组'   AS map_group_name, 'STANDARD'  AS map_code, '10' AS map_kyc_auth, '20' AS map_register_way, 'usdt_trc20,bank_wire' AS map_pay_way, 'usdt_trc20_wd' AS map_withdrawal_way, '标准STP账户客户组' AS map_remark
  UNION ALL
  SELECT 'neo_mt4_real',  'Classic客户组',    'NEO',      '10', '20', 'usdt_trc20,bank_wire', 'usdt_trc20_wd', '经典NEO账户客户组'
  UNION ALL
  SELECT 'raw_mt5_real',  'Raw客户组',        'RAW',      '10', '20', 'usdt_trc20,bank_wire', 'usdt_trc20_wd', '裸点RAW账户客户组'
  UNION ALL
  SELECT 'usc_mt5_real',  'Cent MT5客户组',   'USC_MT5',  '10', '20', 'usdt_trc20,bank_wire', 'usdt_trc20_wd', '美分账户MT5客户组'
  UNION ALL
  SELECT 'usc_mt4_real',  'Cent MT4客户组',   'USC_MT4',  '10', '20', 'usdt_trc20,bank_wire', 'usdt_trc20_wd', '美分账户MT4客户组'
  UNION ALL
  SELECT 'stp_mt5_demo',  'Demo体验组',       'DEMO',     '0',  '20', 'usdt_trc20',           NULL,            '模拟账户体验组，无需KYC，不支持出金'
) ag ON tg.group_code = ag.group_code;

-- ================================================================
-- 6. 支付渠道配置 (payment_channel_config)
--    funds_type:      1=入金, 2=出金
--    payment_type:    1=OTC支付, 2=链上支付
--    collection_type: 1=储值模式, 2=订单模式
--    status:          1=启用, 0=禁用
--
--    注意：id 使用手动指定（非AUTO_INCREMENT，应用层用Snowflake生成）
--    这里用小整数便于识别，不与Snowflake冲突
-- ================================================================
INSERT INTO payment_channel_config
  (id, funds_type, channel_no, channel_name, channel_reveal_name,
   payment_type, channel_type, collection_type,
   symbol, base_currency,
   channel_sort,
   user_single_least_fee, user_single_fixed_fee, user_trade_percentage_fee,
   user_exchange_difference_percentage,
   channel_single_fixed_fee, channel_trade_percentage_fee, channel_single_least_fee,
   channel_settlement_currency,
   single_amount_min, single_amount_max,
   status, notice, explanation,
   channel_no_value, is_deleted)
VALUES
  -- USDT TRC20 入金
  (
    1001,
    1,                             -- 入金
    'usdt_trc20',                  -- channel_no
    'USDT TRC20',                  -- channel_name
    'USDT (TRC20)',                -- channel_reveal_name
    2,                             -- 链上支付
    'CHAIN',                       -- channel_type
    1,                             -- 储值模式
    'USDT',                        -- symbol
    'USD',                         -- base_currency
    1,                             -- channel_sort
    5.000000,                      -- 最低手续费 $5
    0.000000,                      -- 固定手续费
    0.000000,                      -- 百分比手续费
    NULL,                          -- 汇差百分比
    0.000000,                      -- 渠道固定手续费
    0.000000,                      -- 渠道百分比手续费
    0.000000,                      -- 渠道最低手续费
    'USDT',                        -- 结算货币
    50.00000000,                   -- 最低单笔金额 $50
    100000.00000000,               -- 最高单笔金额 $100,000
    1,                             -- 启用
    '请使用TRC20网络转账，其他网络不予受理',
    'USDT TRC20链上入金，到账快速，手续费低。最低入金$50，最高$100,000。',
    'TXXX_PLEASE_UPDATE_WITH_REAL_ADDRESS',  -- 收款地址（需更新）
    0
  ),
  -- USDT ERC20 入金
  (
    1002,
    1,                             -- 入金
    'usdt_erc20',
    'USDT ERC20',
    'USDT (ERC20)',
    2,                             -- 链上支付
    'CHAIN',
    1,                             -- 储值模式
    'USDT',
    'USD',
    2,
    15.000000,                     -- 最低手续费 $15（Gas费较高）
    0.000000,
    0.000000,
    NULL,
    0.000000,
    0.000000,
    0.000000,
    'USDT',
    50.00000000,
    100000.00000000,
    1,
    '请使用ERC20网络转账，Gas费较高建议使用TRC20',
    'USDT ERC20链上入金。最低入金$50，最高$100,000。',
    '0xXXX_PLEASE_UPDATE_WITH_REAL_ADDRESS',
    0
  ),
  -- 银行电汇入金
  (
    1003,
    1,                             -- 入金
    'bank_wire',
    '银行电汇',
    'Bank Wire Transfer',
    1,                             -- OTC支付
    'OTC',
    2,                             -- 订单模式
    'USD',
    'USD',
    3,
    0.000000,
    25.000000,                     -- 固定手续费 $25
    0.000000,
    NULL,
    20.000000,                     -- 渠道固定手续费 $20
    0.000000,
    0.000000,
    'USD',
    1000.00000000,                 -- 最低 $1,000
    5000000.00000000,              -- 最高 $5,000,000
    1,
    '银行电汇通常需要1-3个工作日到账',
    '请联系客服获取银行账户信息',
    'PLEASE_CONTACT_SUPPORT_FOR_BANK_DETAILS',
    0
  ),
  -- USDT TRC20 出金
  (
    2001,
    2,                             -- 出金
    'usdt_trc20_wd',
    'USDT TRC20出金',
    'USDT Withdrawal (TRC20)',
    2,                             -- 链上支付
    'CHAIN',
    1,                             -- 储值模式
    'USDT',
    'USD',
    1,
    5.000000,                      -- 最低手续费 $5
    0.000000,
    0.000000,
    NULL,
    0.000000,
    0.000000,
    0.000000,
    'USDT',
    50.00000000,
    50000.00000000,                -- 最高单笔出金 $50,000
    1,
    '出金请确保填写正确的TRC20地址，地址错误导致的损失平台不承担',
    'USDT TRC20出金，1-24小时处理。最低出金$50，最高$50,000。',
    NULL,
    0
  );

-- ================================================================
-- 7. 国家信息 (blade_country)
-- ================================================================
INSERT IGNORE INTO `blade_country` VALUES (4,'AF','AFGHANISTAN','阿富汗','阿富汗','93',NULL,NULL),(8,'AL','ALBANIA','阿尔巴尼亚','阿爾巴尼亞','355',NULL,NULL),(10,'AQ','ANTARCTICA','南极洲','南極洲','0',NULL,NULL),(12,'DZ','ALGERIA','阿尔及利亚','阿爾及利亞','213',NULL,NULL),(16,'AS','AMERICAN SAMOA','美属萨摩亚','美屬薩摩亞','684',NULL,NULL),(20,'AD','ANDORRA','安道尔','安道爾','376',NULL,NULL),(24,'AO','ANGOLA','安哥拉','安哥拉','244',NULL,NULL),(28,'AG','ANTIGUA AND BARBUDA','安提瓜和巴布达','安提瓜和巴布達','1268',NULL,NULL),(31,'AZ','AZERBAIJAN','阿塞拜疆','亞塞拜然','994',NULL,NULL),(32,'AR','ARGENTINA','阿根廷','阿根廷','54',NULL,NULL),(36,'AU','AUSTRALIA','澳大利亚','澳洲','61',NULL,NULL),(40,'AT','AUSTRIA','奥地利','奧地利','43',NULL,NULL),(44,'BS','BAHAMAS','巴哈马','巴哈馬','1242',NULL,NULL),(48,'BH','BAHRAIN','巴林','巴林','973',NULL,NULL),(50,'BD','BANGLADESH','孟加拉国','孟加拉','880',NULL,NULL),(51,'AM','ARMENIA','亚美尼亚','亞美尼亞','374',NULL,NULL),(52,'BB','BARBADOS','巴巴多斯','巴貝多','1246',NULL,NULL),(56,'BE','BELGIUM','比利时','比利時','32',NULL,NULL),(60,'BM','BERMUDA','百慕大群岛','百慕達','1441',NULL,NULL),(64,'BT','BHUTAN','不丹','不丹','0',NULL,NULL),(68,'BO','BOLIVIA, PLURINATIONAL STATE OF','玻利维亚','玻利維亞','591',NULL,NULL),(70,'BA','BOSNIA AND HERZEGOVINA','波斯尼亚和黑塞哥维那','波赫','0',NULL,NULL),(72,'BW','BOTSWANA','博茨瓦纳','波札那','267',NULL,NULL),(74,'BV','BOUVET ISLAND','布韦岛','布威島','0',NULL,NULL),(76,'BR','BRAZIL','巴西','巴西','55',NULL,NULL),(84,'BZ','BELIZE','伯利兹','貝里斯','501',NULL,NULL),(85,'HK','Hong Kong','中国香港','中国香港','852',NULL,''),(86,'IO','BRITISH INDIAN OCEAN TERRITORY','英属印度洋领地','英屬印度洋地區','0',NULL,NULL),(90,'SB','SOLOMON ISLANDS','所罗门群岛','所羅門群島','677',NULL,NULL),(92,'VG','VIRGIN ISLANDS, BRITISH','维尔京群岛（英属）','英屬維爾京群島','0',NULL,NULL),(96,'BN','BRUNEI DARUSSALAM','文莱','汶萊','673',NULL,NULL),(100,'BG','BULGARIA','保加利亚','保加利亞','359',NULL,NULL),(104,'MM','MYANMAR','缅甸','緬甸','95',NULL,NULL),(108,'BI','BURUNDI','布 隆迪','蒲隆地','257',NULL,NULL),(112,'BY','BELARUS','白俄罗斯','白俄羅斯','375',NULL,NULL),(116,'KH','CAMBODIA','柬埔寨','柬埔寨','855',NULL,NULL),(120,'CM','CAMEROON','喀麦隆','喀麥隆','237',NULL,NULL),(124,'CA','CANADA','加拿大','加拿大','1',NULL,NULL),(132,'CV','CAPE VERDE','佛得角','維德角','0',NULL,NULL),(136,'KY','CAYMAN ISLANDS','开曼群岛','_曼群島','1345',NULL,NULL),(140,'CF','CENTRAL AFRICAN REPUBLIC','中非共和国','中非','236',NULL,NULL),(144,'LK','SRI LANKA','斯里兰卡','斯里蘭卡','94',NULL,NULL),(148,'TD','CHAD','乍得','查德','235',NULL,NULL),(152,'CL','CHILE','智利','智利','56',NULL,NULL),(156,'CN','CHINA','中国','大陸','86',NULL,NULL),(162,'CX','CHRISTMAS ISLAND','圣诞岛','聖誕島','0',NULL,NULL),(166,'CC','COCOS (KEELING) ISLANDS','科科斯群岛（基灵群岛）','可可斯群島','0',NULL,NULL),(170,'CO','COLOMBIA','哥伦比亚','哥倫比亞','57',NULL,NULL),(174,'KM','COMOROS','科摩罗','葛摩','0',NULL,NULL),(175,'YT','MAYOTTE','马约特岛','美亞特','0',NULL,NULL),(178,'CG','CONGO','刚果','剛果','242',NULL,NULL),(180,'CD','CONGO, THE DEMOCRATIC REPUBLIC OF THE','刚果民主共和国','民主剛果','0',NULL,NULL),(184,'CK','COOK ISLANDS','库克群岛','庫克群島','682',NULL,NULL),(188,'CR','COSTA RICA','哥斯达黎加','哥斯大黎加','506',NULL,NULL),(191,'HR','CROATIA','克罗地亚','克羅 地亞','0',NULL,NULL),(192,'CU','CUBA','古巴','古巴','53',NULL,NULL),(196,'CY','CYPRUS','塞浦路斯','塞普勒斯','357',NULL,NULL),(203,'CZ','CZECH REPUBLIC','捷克共和国','捷克','420',NULL,NULL),(204,'BJ','BENIN','贝宁','貝南','229',NULL,NULL),(208,'DK','DENMARK','丹麦','丹麥','45',NULL,NULL),(212,'DM','DOMINICA','多米尼加','多米尼克','0',NULL,NULL),(214,'DO','DOMINICAN REPUBLIC','多米尼加共和国','多明尼加','1890',NULL,NULL),(218,'EC','ECUADOR','厄瓜多尔','厄瓜多','593',NULL,NULL),(222,'SV','EL SALVADOR','萨尔瓦多','薩爾瓦多','503',NULL,NULL),(226,'GQ','EQUATORIAL GUINEA','赤道几内亚','赤道幾內亞','0',NULL,NULL),(231,'ET','ETHIOPIA','埃 塞俄比亚','衣索比亞','251',NULL,NULL),(232,'ER','ERITREA','厄立特里亚','厄立垂亞','0',NULL,NULL),(233,'EE','ESTONIA','爱沙尼亚','愛沙尼亞','372',NULL,NULL),(234,'FO','FAROE ISLANDS','法罗群岛','法羅群島','0',NULL,NULL),(238,'FK','FALKLAND ISLANDS (MALVINAS)','福克兰群岛(马尔维纳斯群岛)','福克蘭群島','0',NULL,NULL),(239,'GS','SOUTH GEORGIA AND THE SOUTH SANDWICH ISLANDS','南乔治亚和南桑德威奇群岛','南喬治亞與南三明治群島','0',NULL,NULL),(242,'FJ','FIJI','斐济群岛','斐濟','679',NULL,NULL),(246,'FI','FINLAND','芬兰','芬蘭','358',NULL,NULL),(248,'AX','ÅLAND ISLANDS','奥兰群岛(芬兰属)','奧蘭群島','0',NULL,NULL),(250,'FR','FRANCE','法国','法國','33',NULL,NULL),(254,'GF','FRENCH GUIANA','法属圭亚那','法屬圭亞那','594',NULL,NULL),(258,'PF','FRENCH POLYNESIA','法属波利尼西亚','法屬玻里尼西亞','689',NULL,NULL),(260,'TF','FRENCH SOUTHERN TERRITORIES','法属南极地区','法屬南部屬地','0',NULL,NULL),(262,'DJ','DJIBOUTI','吉布提','吉布地','253',NULL,NULL),(266,'GA','GABON','加蓬','加彭','241',NULL,NULL),(268,'GE','GEORGIA','乔治亚','喬治亞','995',NULL,NULL),(270,'GM','GAMBIA','冈比亚','甘比亞','220',NULL,NULL),(275,'PS','PALESTINIAN TERRITORY, OCCUPIED','巴勒斯坦当局','巴勒斯坦','0',NULL,NULL),(276,'DE','GERMANY','德国','德國','49',NULL,NULL),(288,'GH','GHANA','加纳','加纳','233',0,NULL),(292,'GI','GIBRALTAR','直布罗陀','直布羅陀','350',NULL,NULL),(296,'KI','KIRIBATI','基里巴斯','吉里巴斯','0',NULL,NULL),(300,'GR','GREECE','希腊','希臘','30',NULL,NULL),(304,'GL','GREENLAND','格陵兰','格陵蘭','0',NULL,NULL),(308,'GD','GRENADA','格林纳达','格瑞那達','1809',NULL,NULL),(312,'GP','GUADELOUPE',' 瓜德罗普岛','瓜德魯普島','0',NULL,NULL),(316,'GU','GUAM','关岛','關島','1671',NULL,NULL),(320,'GT','GUATEMALA','危地马拉','瓜地馬拉','502',NULL,NULL),(324,'GN','GUINEA','几内亚','幾內亞','224',NULL,NULL),(328,'GY','GUYANA','圭亚那','蓋亞那','592',NULL,NULL),(332,'HT','HAITI','海地','海地','509',NULL,NULL),(334,'HM','HEARD ISLAND AND MCDONALD ISLANDS','赫德和麦克唐纳群岛','赫德及麥當勞群島','0',NULL,NULL),(336,'VA','HOLY SEE (VATICAN CITY STATE)','梵蒂冈城','梵蒂岡','0',NULL,NULL),(340,'HN','HONDURAS','洪都拉斯','洪都拉斯','504',NULL,NULL),(348,'HU','HUNGARY','匈牙利','匈牙利','36',NULL,NULL),(352,'IS','ICELAND','冰岛','冰島','354',NULL,NULL),(356,'IN','INDIA','印度','印度','91',NULL,NULL),(360,'ID','INDONESIA','印度尼西亚','印尼','62',NULL,NULL),(364,'IR','IRAN, ISLAMIC REPUBLIC OF','伊朗','伊朗','98',NULL,NULL),(368,'IQ','IRAQ','伊拉克','伊拉克','964',NULL,NULL),(372,'IE','IRELAND','爱尔兰','愛爾蘭','353',NULL,NULL),(376,'IL','ISRAEL','以色列','以色列','972',NULL,NULL),(380,'IT','ITALY','意大利','義大利','39',NULL,NULL),(384,'CI','CÔTE D\'IVOIRE','科特迪瓦','象牙海岸','225',NULL,NULL),(388,'JM','JAMAICA','牙买加','牙買加','1876',NULL,NULL),(392,'JP','JAPAN','日本','日本','81',NULL,NULL),(398,'KZ','KAZAKHSTAN','哈萨克斯坦','哈薩克','327',NULL,NULL),(400,'JO','JORDAN','约旦','約旦','962',NULL,NULL),(404,'KE','KENYA','肯尼亚','肯亞','254',NULL,NULL),(408,'KP','KOREA, DEMOCRATIC PEOPLE\'S REPUBLIC OF','朝鲜','北韓','850',NULL,NULL),(410,'KR','KOREA, REPUBLIC OF','韩国','韓國','82',NULL,NULL),(414,'KW','KUWAIT','科威特','科威特','965',NULL,NULL),(417,'KG','KYRGYZSTAN','吉尔吉斯斯坦','吉爾吉斯','331',NULL,NULL),(418,'LA','LAO PEOPLE\'S DEMOCRATIC REPUBLIC','老挝','寮國','856',NULL,NULL),(422,'LB','LEBANON','黎巴嫩','黎巴嫩','961',NULL,NULL),(426,'LS','LESOTHO','莱索托','賴索托','266',NULL,NULL),(428,'LV','LATVIA','拉脱维亚','拉脫維亞','371',NULL,NULL),(430,'LR','LIBERIA','利比里亚','賴比瑞亞','231',NULL,NULL),(434,'LY','LIBYAN ARAB JAMAHIRIYA','利比亚','利比亞','218',NULL,NULL),(438,'LI','LIECHTENSTEIN','列支敦士登','列支敦斯登','423',NULL,NULL),(440,'LT','LITHUANIA','立陶宛','立陶宛','370',NULL,NULL),(442,'LU','LUXEMBOURG','卢森堡','盧森堡','352',NULL,NULL),(450,'MG','MADAGASCAR','马达加斯加','馬達加斯加','261',NULL,NULL),(454,'MW','MALAWI','马拉维','馬拉威','265',NULL,NULL),(458,'MY','MALAYSIA','马来西亚','馬來西亞','60',NULL,NULL),(462,'MV','MALDIVES','马尔代 夫','馬爾地夫','960',NULL,NULL),(466,'ML','MALI','马里','馬利','223',NULL,NULL),(470,'MT','MALTA','马耳他','馬耳他','356',NULL,NULL),(474,'MQ','MARTINIQUE','马 提尼克岛','法屬馬丁尼克','596',NULL,NULL),(478,'MR','MAURITANIA','毛里塔尼亚',' 茅利塔尼亞','0',NULL,NULL),(480,'MU','MAURITIUS','毛里求斯','模里西斯','230',NULL,NULL),(484,'MX','MEXICO','墨西哥','墨西哥','52',NULL,NULL),(492,'MC','MONACO','摩纳哥','摩納哥','377',NULL,NULL),(496,'MN','MONGOLIA','蒙古','蒙古','976',NULL,NULL),(498,'MD','MOLDOVA, REPUBLIC OF','摩尔多瓦','摩爾多瓦','373',NULL,NULL),(499,'ME','MONTENEGRO','门的内哥罗(黑山)','蒙特內哥羅','0',NULL,NULL),(500,'MS','MONTSERRAT','蒙特塞拉特','蒙塞拉特島','1664',NULL,NULL),(504,'MA','MOROCCO','摩 洛哥','摩洛哥','212',NULL,NULL),(508,'MZ','MOZAMBIQUE','莫桑比克','莫三比克','258',NULL,NULL),(512,'OM','OMAN','阿曼','阿曼','968',NULL,NULL),(516,'NA','NAMIBIA','纳米比亚','奈米比亞','264',NULL,NULL),(520,'NR','NAURU','瑙鲁','諾魯','674',NULL,NULL),(524,'NP','NEPAL','尼泊尔','尼泊爾','977',NULL,NULL),(528,'NL','NETHERLANDS','荷兰','荷蘭','31',NULL,NULL),(530,'AN','NETHERLANDS ANTILLES','荷属安的 列斯群岛','荷屬安地列斯','599',NULL,NULL),(533,'AW','ARUBA','阿鲁巴','阿魯巴','0',NULL,NULL),(540,'NC','NEW CALEDONIA','新喀里多尼亚','新喀里多尼亞島','0',NULL,NULL),(548,'VU','VANUATU','瓦努阿图','萬那杜','0',NULL,NULL),(554,'NZ','NEW ZEALAND','新西兰','紐西蘭','64',NULL,NULL),(558,'NI','NICARAGUA','尼加拉瓜','尼加拉 瓜','505',NULL,NULL),(562,'NE','NIGER','尼日尔','尼日','227',NULL,NULL),(566,'NG','NIGERIA','尼日利亚','奈及利亞','234',NULL,NULL),(570,'NU','NIUE','纽埃','紐埃','0',NULL,NULL),(574,'NF','NORFOLK ISLAND','诺福克岛','諾福克島','0',NULL,NULL),(578,'NO','NORWAY','挪威','挪威','47',NULL,NULL),(580,'MP','NORTHERN MARIANA ISLANDS','北马里亚纳群岛','北馬里亞納群島','0',NULL,NULL),(581,'UM','UNITED STATES MINOR OUTLYING ISLANDS','美属小奥特兰群岛','美國邊疆小島','0',NULL,NULL),(583,'FM','MICRONESIA, FEDERATED STATES OF','密克罗尼西亚','密克羅尼西亞聯邦','0',NULL,NULL),(584,'MH','MARSHALL ISLANDS','马绍尔群岛','馬紹爾群島','0',NULL,NULL),(585,'PW','PALAU','帕劳群岛','帛琉','0',NULL,NULL),(586,'PK','PAKISTAN','巴基斯坦','巴基斯坦','92',NULL,NULL),(591,'PA','PANAMA','巴拿马','巴拿馬','507',NULL,NULL),(598,'PG','PAPUA NEW GUINEA','巴布亚新几内亚','巴布亞新幾內亞','675',NULL,NULL),(600,'PY','PARAGUAY','巴拉圭','巴拉圭','595',NULL,NULL),(604,'PE','PERU','秘鲁','秘魯','51',NULL,NULL),(608,'PH','PHILIPPINES','菲律宾','菲律賓','63',NULL,NULL),(612,'PN','PITCAIRN','皮特克恩群岛','皮特康島','0',NULL,NULL),(616,'PL','POLAND','波兰','波蘭','48',NULL,NULL),(620,'PT','PORTUGAL','葡萄牙','葡萄牙','351',NULL,NULL),(624,'GW','GUINEA-BISSAU','几内亚比绍','幾內亞比索','0',NULL,NULL),(626,'TL','TIMOR-LESTE','东帝汶','東帝汶','0',NULL,NULL),(630,'PR','PUERTO RICO','波多黎各','波多黎各','1787',NULL,NULL),(634,'QA','QATAR','卡塔尔','卡達','974',NULL,NULL),(638,'RE','REUNION','留尼汪岛','留尼旺','262',NULL,NULL),(642,'RO','ROMANIA','罗马尼亚','羅馬尼亞','40',NULL,NULL),(643,'RU','RUSSIAN FEDERATION','俄罗 斯','俄羅斯','7',NULL,NULL),(646,'RW','RWANDA','卢旺达','盧安達','0',NULL,NULL),(652,'BL','SAINT BARTHÉLEMY','圣巴泰勒米','聖巴瑟米','0',NULL,NULL),(654,'SH','SAINT HELENA','圣赫勒拿岛','聖赫勒拿島','0',NULL,NULL),(659,'KN','SAINT KITTS AND NEVIS','圣基茨和尼维斯','聖克里斯多福及尼維斯','0',NULL,NULL),(660,'AI','ANGUILLA','安圭拉岛','英屬安圭拉','1264',NULL,NULL),(662,'LC','SAINT LUCIA','圣卢西亚','聖露西亞','1758',NULL,NULL),(663,'MF','SAINT MARTIN','圣马丁','法屬聖馬丁　','0',NULL,NULL),(666,'PM','SAINT PIERRE AND MIQUELON','圣皮埃尔岛和密克隆岛','聖皮耶與密克隆群島','0',NULL,NULL),(670,'VC','SAINT VINCENT AND THE GRENADINES','圣 文森特和格林纳丁斯','聖文森及格瑞那丁','1784',NULL,NULL),(674,'SM','SAN MARINO','圣马力诺','聖馬利諾','378',NULL,NULL),(678,'ST','SAO TOME AND PRINCIPE','圣多美和普林西比','聖多美普林西比','239',NULL,NULL),(682,'SA','SAUDI ARABIA','沙特阿拉伯','沙烏地阿拉伯','966',NULL,NULL),(686,'SN','SENEGAL','塞内加尔','塞內加爾','221',NULL,NULL),(688,'RS','SERBIA','塞尔维亚','塞爾維亞','0',NULL,NULL),(690,'SC','SEYCHELLES','塞舌尔','塞席爾','248',NULL,NULL),(694,'SL','SIERRA LEONE','塞拉 利昂','獅子山','232',NULL,NULL),(702,'SG','SINGAPORE','新加坡','新加坡','65',NULL,NULL),(703,'SK','SLOVAKIA','斯洛伐克','斯洛伐克','421',NULL,NULL),(704,'VN','VIET NAM','越南','越南','84',NULL,NULL),(705,'SI','SLOVENIA','斯洛文尼亚','斯洛維尼亞','386',NULL,NULL),(706,'SO','SOMALIA','索马里','索馬利亞','252',NULL,NULL),(710,'ZA','SOUTH AFRICA','南非','南非','27',NULL,NULL),(716,'ZW','ZIMBABWE','津 巴布韦','辛巴威','263',NULL,NULL),(724,'ES','SPAIN','西班牙','西班牙','34',NULL,NULL),(732,'EH','WESTERN SAHARA','西撒哈拉','西撒哈拉','0',NULL,NULL),(736,'SD','SUDAN','苏丹','蘇丹','249',NULL,NULL),(740,'SR','SURINAME','苏里南','蘇利南','597',NULL,NULL),(744,'SJ','SVALBARD AND JAN MAYEN','斯瓦尔巴群岛和扬马延','斯瓦巴及尖棉島','0',NULL,NULL),(748,'SZ','SWAZILAND','斯威士兰','史瓦濟蘭','268',NULL,NULL),(752,'SE','SWEDEN','瑞典','瑞典','46',NULL,NULL),(756,'CH','SWITZERLAND','瑞士','瑞士','41',NULL,NULL),(760,'SY','SYRIAN ARAB REPUBLIC','叙利亚','敘利亞','963',NULL,NULL),(762,'TJ','TAJIKISTAN','塔吉克斯坦','塔吉克','992',NULL,NULL),(764,'TH','THAILAND','泰国','泰國','66',NULL,NULL),(768,'TG','TOGO','多哥','多哥','228',NULL,NULL),(772,'TK','TOKELAU','托克劳','托克勞群島','0',NULL,NULL),(776,'TO','TONGA','汤加','東加','676',NULL,NULL),(780,'TT','TRINIDAD AND TOBAGO','特 立尼达和多巴哥','千里達及托巴哥','1809',NULL,NULL),(784,'AE','UNITED ARAB EMIRATES','阿拉伯联合酋长国','阿聯','971',NULL,NULL),(788,'TN','TUNISIA','突尼斯','突 尼西亞','216',NULL,NULL),(792,'TR','TURKEY','土耳其','土耳其','90',NULL,NULL),(795,'TM','TURKMENISTAN','土库曼斯坦','土庫曼','993',NULL,NULL),(796,'TC','TURKS AND CAICOS ISLANDS','特克斯群岛和凯科斯群岛','土克斯及開科斯群島','0',NULL,NULL),(798,'TV','TUVALU','图瓦卢','吐瓦鲁','0',NULL,NULL),(800,'UG','UGANDA','乌干达','烏干達','256',NULL,NULL),(804,'UA','UKRAINE','乌克兰','烏克蘭','380',NULL,NULL),(807,'MK','MACEDONIA, THE FORMER YUGOSLAV REPUBLIC OF','马其顿,前南斯拉夫共和国','馬其頓','0',NULL,NULL),(818,'EG','EGYPT','埃及','埃及','20',NULL,NULL),(826,'GB','UNITED KINGDOM','英国','英國','44',NULL,NULL),(831,'GG','GUERNSEY','格恩西','根息島','0',NULL,NULL),(832,'JE','JERSEY','泽西','澤西島','0',NULL,NULL),(833,'IM','ISLE OF MAN','马恩岛','曼島','0',NULL,NULL),(834,'TZ','TANZANIA, UNITED REPUBLIC OF','坦桑尼亚','坦尚尼亞','255',NULL,NULL),(840,'US','UNITED STATES','美 国','美國','1',NULL,NULL),(850,'VI','VIRGIN ISLANDS, U.S.','维尔京群岛','美屬維 爾京群島','0',NULL,NULL),(854,'BF','BURKINA FASO','布基纳法索','布吉納法索','226',NULL,NULL),(858,'UY','URUGUAY','乌拉圭','烏拉圭','598',NULL,NULL),(860,'UZ','UZBEKISTAN','乌兹别克斯坦','烏茲別克','233',NULL,NULL),(862,'VE','VENEZUELA, BOLIVARIAN REPUBLIC OF','委内瑞拉','委內瑞拉','58',NULL,NULL),(876,'WF','WALLIS AND FUTUNA','瓦利斯群岛和富图纳群岛','沃里斯與伏塔那島','0',NULL,NULL),(882,'WS','SAMOA','萨摩亚','薩摩亞','685',NULL,NULL),(887,'YE','YEMEN','也门','葉門','967',NULL,NULL),(894,'ZM','ZAMBIA','赞比亚','尚比亞','260',NULL,NULL);

SET FOREIGN_KEY_CHECKS = 1;

-- ================================================================
-- 验证插入结果
-- ================================================================
SELECT '=== trade_account_group ===' AS '';
SELECT id, group_code, group_name, currency_unit, order_mode, is_simulate, status FROM trade_account_group;

SELECT '=== trade_account_group_symbols count per group ===' AS '';
SELECT ag.group_name, COUNT(ags.id) AS symbol_count
FROM trade_account_group ag
LEFT JOIN trade_account_group_symbols ags ON ag.id = ags.account_group_id
GROUP BY ag.id, ag.group_name;

SELECT '=== market_datasource ===' AS '';
SELECT id, name, code, ds_type, status FROM market_datasource;

SELECT '=== market_symbol count ===' AS '';
SELECT data_source_code, COUNT(*) AS total FROM market_symbol GROUP BY data_source_code;

SELECT '=== crm_client_group ===' AS '';
SELECT id, group_name, code, account_group_id, kyc_auth, register_way, status FROM crm_client_group;

SELECT '=== payment_channel_config ===' AS '';
SELECT id, funds_type, channel_no, channel_name, payment_type, status FROM payment_channel_config;

SELECT '=== blade_country count ===' AS '';
SELECT COUNT(*) AS total FROM blade_country;
