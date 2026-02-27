local userSetKey = KEYS[1]
local countKey = KEYS[2]
local itemId = ARGV[1]
local operation = tonumber(ARGV[2])

if operation == 1 then
    -- Add
    local added = redis.call('SADD', userSetKey, itemId)
    if added == 1 then
        redis.call('ZINCRBY', countKey, 1, itemId)
    end
    return added
elseif operation == 0 then
    -- Remove
    local removed = redis.call('SREM', userSetKey, itemId)
    if removed == 1 then
        redis.call('ZINCRBY', countKey, -1, itemId)
    end
    return removed
end
return 0