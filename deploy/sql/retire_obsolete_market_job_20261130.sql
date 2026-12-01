-- 当前 core 已无此处理器；行情时间/假期开关由 trade-market 的
-- SyncInfoCron.syncPriceTimeOnOff 每 3 秒刷新，交易请求仍执行交易时间和假期校验。
-- 停用旧初始化脚本遗留的无效调度，保留任务及全部执行历史。
UPDATE `xxl-job-v2.4.1`.xxl_job_info i
JOIN `xxl-job-v2.4.1`.xxl_job_group g ON g.id = i.job_group
SET i.trigger_status = 0, i.trigger_last_time = 0, i.trigger_next_time = 0,
    i.update_time = NOW()
WHERE g.app_name = 'trade-core'
  AND i.executor_handler = 'syncSymbolMarketOnOff'
  AND i.trigger_status = 1;
