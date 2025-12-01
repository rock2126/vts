-------------------------- 停损限价单触发 --------------------------

-- 已触发 key
local addkey = KEYS[1]
-- 未触发 key
local removekey = KEYS[2]
-- 值
local value = ARGV[1]
-- 分数
local score = ARGV[2]

-- 使用ZSCORE命令获取值的分数
local currentValue = redis.call('ZSCORE', removekey, value)
if currentValue == false then
    -- 如果键不存在，返回0表示失败
    return 0
else
    -- 删除未触发，新增已触发，返回1表示成功
    return redis.call('ZREM', removekey, value) and redis.call('ZADD', addkey, score, value)
end
