-------------------------- 删除持仓单 --------------------------

-- 订单 redis key
local redisOrderKey = KEYS[1]
-- 订单 hash key
local hashOrderkey = KEYS[2]

-- 账户 redis key
local redisAccountKey = KEYS[3]
-- 账户 hash key
local hashAccountkey = KEYS[4]

-- -- 保证金 redis key
-- local redisMarginKey = KEYS[5]
-- -- 保证金 value
-- local marginValue = ARGV[1]

-- 修改盈亏值，返回1表示成功
redis.call('HDEL', redisOrderKey, hashOrderkey)
redis.call('HDEL', redisAccountKey, hashAccountkey)
-- redis.call('ZREM', redisMarginKey, marginValue)
return 1
