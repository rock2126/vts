-- 连续报价配置修复：仅更新已验证冻结的5个品种，不更改平台精度或账户资金。
-- 阈值单位为点，金额 = 点数 * 10^(-symbol_decimal)。适用于所有使用该品种配置的行情源。
-- AUDJPY: 丢弃0.06 / 恢复点差上限0.03；EURUSD: 0.00050 / 0.00030。
-- GBPJPY: 0.11 / 0.04；NZDJPY: 0.09 / 0.03；SOL: 0.20 / 0.70。
-- 保留现有ordinary，filterNum显式沿用旧filter条数。
-- 恢复仍需同源至少5条不同时间报价、持续2秒；相邻间隔<=2秒、窗口<=10秒，
-- 买卖价各自波动范围<=丢弃阈值，距旧基准<=丢弃阈值10倍，且满足恢复点差上限。
-- 每条UPDATE校验原配置和精度，保护后续人工变更；重复执行不会二次覆盖。
-- 应用后需由核心服务原子刷新配置快照；仅失效market:symbol:config:manifest元数据即可触发自愈。
START TRANSACTION;
UPDATE bladex.trade_symbol_conf c JOIN bladex.trade_symbols s ON s.symbol_conf_id=c.id SET c.quotation_conf='{"ordinary":120,"filter":"5","discard":6000,"min":"0","max":"0","filterNum":5,"discardRecovery":{"enabled":true,"maxSpreadPoints":3000}}' WHERE s.symbol='AUDJPY' AND s.is_deleted=0 AND s.symbol_decimal=5 AND c.id=1848249787328020482 AND BINARY c.quotation_conf=BINARY '{"ordinary":120,"filter":"5","discard":600,"min":"0","max":"0"}';
UPDATE bladex.trade_symbol_conf c JOIN bladex.trade_symbols s ON s.symbol_conf_id=c.id SET c.quotation_conf='{"ordinary":10,"filter":"5","discard":50,"min":"4","max":"4","filterNum":5,"discardRecovery":{"enabled":true,"maxSpreadPoints":30}}' WHERE s.symbol='EURUSD' AND s.is_deleted=0 AND s.symbol_decimal=5 AND c.id=1826086614856679426 AND BINARY c.quotation_conf=BINARY '{"ordinary":10,"filter":"5","discard":5,"min":"4","max":"4"}';
UPDATE bladex.trade_symbol_conf c JOIN bladex.trade_symbols s ON s.symbol_conf_id=c.id SET c.quotation_conf='{"ordinary":220,"filter":"5","discard":11000,"min":"0","max":"0","filterNum":5,"discardRecovery":{"enabled":true,"maxSpreadPoints":4000}}' WHERE s.symbol='GBPJPY' AND s.is_deleted=0 AND s.symbol_decimal=5 AND c.id=1848246493629169666 AND BINARY c.quotation_conf=BINARY '{"ordinary":220,"filter":"5","discard":1100,"min":"0","max":"0"}';
UPDATE bladex.trade_symbol_conf c JOIN bladex.trade_symbols s ON s.symbol_conf_id=c.id SET c.quotation_conf='{"ordinary":180,"filter":"5","discard":9000,"min":"0","max":"0","filterNum":5,"discardRecovery":{"enabled":true,"maxSpreadPoints":3000}}' WHERE s.symbol='NZDJPY' AND s.is_deleted=0 AND s.symbol_decimal=5 AND c.id=1848251545341181954 AND BINARY c.quotation_conf=BINARY '{"ordinary":180,"filter":"5","discard":900,"min":"0","max":"0"}';
UPDATE bladex.trade_symbol_conf c JOIN bladex.trade_symbols s ON s.symbol_conf_id=c.id SET c.quotation_conf='{"ordinary":10,"filter":"8","discard":2000,"min":10,"max":10,"filterNum":8,"discardRecovery":{"enabled":true,"maxSpreadPoints":7000}}' WHERE s.symbol='SOL' AND s.is_deleted=0 AND s.symbol_decimal=4 AND c.id=1826147262265344001 AND BINARY c.quotation_conf=BINARY '{"ordinary":10,"filter":"8","discard":10,"min":10,"max":10}';
COMMIT;
