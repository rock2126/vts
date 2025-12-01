-------------------------- 修改持仓单 --------------------------

-- 订单 redis key
local redisOrderKey = KEYS[1]
-- 订单 hash key
local hashOrderkey = KEYS[2]
-- 订单 值
local orderValue = ARGV[1]

-- 账户 redis key
local redisAccountKey = KEYS[3]
-- 账户 hash key
local hashAccountkey = KEYS[4]
-- 账户订单 值
local accountOrderValue = ARGV[1]

-- 新增持仓，返回1表示成功
return redis.call('HSET', redisOrderKey, hashOrderkey, orderValue) and redis.call('HSET', redisAccountKey, hashAccountkey, accountOrderValue)
