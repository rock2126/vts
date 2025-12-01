-------------------------- 修改订单盈亏 --------------------------

-- redis key
local redisKey = KEYS[1]
-- hash key
local hashkey = KEYS[2]
-- 值
local value = ARGV[1]

-- 使用HEXISTS命令判断key是否存在
local exists = redis.call('HEXISTS', redisKey, hashkey)
if exists == false then
    -- 如果键不存在，返回0表示失败
    return 0
else
    -- 修改盈亏值，返回1表示成功
    return redis.call('HSET', redisKey, hashkey, value)
end
