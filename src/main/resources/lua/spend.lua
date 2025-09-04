-- KEYS: [budgetKey, deltaKey, touchedKey]
-- ARGV: [bidCents, campaignId]

local budgetKey, deltaKey, touchedKey = KEYS[1], KEYS[2], KEYS[3]
local bid = tonumber(ARGV[1])
local id = ARGV[2]

local rem = redis.call('HGET', budgetKey, 'remaining')
if not rem then return {0, nil} end

local remNum = tonumber(rem)
if remNum < bid then return {0, rem} end

local newRem = remNum - bid
redis.call('HSET', budgetKey, 'remaining', tostring(newRem))
redis.call('INCRBY', deltaKey, bid)
redis.call('SADD', touchedKey, id)

if newRem <= 0 then return {2, '0'} end
return {1, tostring(newRem)}