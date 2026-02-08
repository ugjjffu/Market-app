local key = KEYS[1] -- 从KEYS数组获取key
local value = tonumber(Redis.call('GET', key)) -- 获取当前key的值，并转换为数字
if value == nil then
    value = 0 -- 如果key不存在，设置初始值为0
end

value = value + 1 -- 给当前值加一

if value >= 1000 then
    value = 0 -- 如果值达到或超过1000，重置为0
end

Redis.call('SET', key, value) -- 设置更新后的值
return value -- 返回新值