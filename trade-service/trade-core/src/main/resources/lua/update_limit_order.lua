-------------------------- 修改委托单 --------------------------

-- redis key
local redisKey = KEYS[1]
-- 值
local value = ARGV[1]
-- 分数
local score = ARGV[2]

-- 使用ZSCORE命令获取值的分数
local currentValue = redis.call('ZSCORE', redisKey, value)
if currentValue == false then
    -- 如果键不存在，返回0表示失败
    return 0
else
    -- 修改委托单，返回1表示成功
    return redis.call('ZADD', redisKey, score, value)
end
