-------------------------- 删除持仓单 --------------------------

-- 订单 redis key
local redisOrderKey = KEYS[1]
-- 订单 hash key
local hashOrderkey = KEYS[2]

-- 账户 redis key
local redisAccountKey = KEYS[3]
-- 账户 hash key
local hashAccountkey = KEYS[4]

-- 修改盈亏值，返回1表示成功
redis.call('HDEL', redisOrderKey, hashOrderkey)
redis.call('HDEL', redisAccountKey, hashAccountkey)
return 1
