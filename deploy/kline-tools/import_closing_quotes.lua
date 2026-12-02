-- 导入已核对的券商收盘 Tick。buy/sell 为账户组点差调整后的 Bid/Ask，均用十进制字符串。
-- redis-cli --eval import_closing_quotes.lua market:display:closing-quotes , '<JSON 数组>'
-- 每项包含 symbol、groupId（字符串）、sessionStart（日线开始毫秒）、id（报价毫秒）、buy、sell。
assert(#KEYS == 1 and KEYS[1] == 'market:display:closing-quotes' and #ARGV == 1, 'invalid destination or arguments')
local pending, seen = {}, {}
for _, row in ipairs(cjson.decode(ARGV[1])) do
    assert(type(row.symbol) == 'string' and #row.symbol > 0 and type(row.groupId) == 'string' and row.groupId:match('^%d+$'), 'invalid symbol or group')
    local field = row.symbol .. '-' .. row.groupId
    assert(not seen[field], 'duplicate group quote: ' .. field)
    seen[field] = true
    local bid, ask = tonumber(row.buy), tonumber(row.sell)
    assert(type(row.buy) == 'string' and type(row.sell) == 'string' and bid and ask and bid > 0 and ask >= bid and ask < math.huge, 'invalid prices: ' .. field)
    assert(type(row.sessionStart) == 'number' and type(row.id) == 'number' and row.sessionStart > 0 and row.id >= row.sessionStart
        and row.id < row.sessionStart + 25 * 3600000, 'quote outside trading day: ' .. field)
    local previous = redis.call('HGET', KEYS[1], field)
    local old = previous and cjson.decode(previous)
    if old and old.id == row.id then
        assert(old.sessionStart == row.sessionStart and tonumber(old.buy) == bid and tonumber(old.sell) == ask, 'conflicting quote: ' .. field)
    elseif not old or old.id < row.id then
        table.insert(pending, {field, cjson.encode({sessionStart=row.sessionStart, id=row.id, buy=row.buy, sell=row.sell})})
    end
end
for _, entry in ipairs(pending) do
    redis.call('HSET', KEYS[1], entry[1], entry[2])
end
return #pending
