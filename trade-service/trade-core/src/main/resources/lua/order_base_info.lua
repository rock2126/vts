-------------------------- 创建订单基础信息查询 --------------------------

local results = {}

-- 交易账户
local accountKey = KEYS[1]
local accountValue = redis.call('GET', accountKey)
table.insert(results, accountValue)

-- 交易账户组
local accountGroupKey = KEYS[2]
local accountGroupValue = redis.call('GET', accountGroupKey)
table.insert(results, accountGroupValue)

-- 交易品种
local symbolKey = KEYS[3]
local symbolValue = redis.call('GET', symbolKey)
table.insert(results, symbolValue)

-- 交易品种配置
local symbolConfKey = KEYS[4]
local symbolConfHash = KEYS[5]
local symbolConfValue = redis.call('HGET', symbolConfKey, symbolConfHash)
table.insert(results, symbolConfValue)

-- 行情价格
local priceKey = KEYS[6]
local priceHash = KEYS[7]
local priceValue = redis.call('HGET', priceKey, priceHash)
table.insert(results, priceValue)

return results
